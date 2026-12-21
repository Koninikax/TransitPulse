package com.transitpulse.service;

import com.transitpulse.domain.*;
import com.transitpulse.repository.*;
import java.io.ByteArrayInputStream;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import jakarta.persistence.EntityManager;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GtfsImportService {
    private static final int BATCH_SIZE = 1000;
    private static final Set<String> SMALL_FILES = Set.of(
        "agency.txt", "stops.txt", "routes.txt", "calendar.txt", "calendar_dates.txt", "trips.txt"
    );

    private final RouteRepository routes;
    private final StopRepository stops;
    private final RouteStopRepository routeStops;
    private final TripRepository trips;
    private final StopTimeRepository stopTimes;
    private final CalendarDateRepository calendarDates;
    private final GtfsParser parser;
    private final JdbcTemplate jdbc;
    private final EntityManager entityManager;

    public GtfsImportService(RouteRepository routes, StopRepository stops, RouteStopRepository routeStops,
                             TripRepository trips, StopTimeRepository stopTimes, CalendarDateRepository calendarDates,
                             GtfsParser parser, JdbcTemplate jdbc, EntityManager entityManager) {
        this.routes = routes;
        this.stops = stops;
        this.routeStops = routeStops;
        this.trips = trips;
        this.stopTimes = stopTimes;
        this.calendarDates = calendarDates;
        this.parser = parser;
        this.jdbc = jdbc;
        this.entityManager = entityManager;
    }

    @Transactional
    public int importZip(byte[] zipBytes, String sourceName) throws Exception {
        String source = sourceKey(sourceName, zipBytes);
        Map<String, List<GtfsParser.Row>> files = new HashMap<>();
        byte[] stopTimesZipEntry = null;

        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(zipBytes))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;
                String baseName = baseName(entry.getName());
                if ("stop_times.txt".equals(baseName)) {
                    stopTimesZipEntry = zip.readAllBytes();
                } else if (SMALL_FILES.contains(baseName)) {
                    files.put(baseName, parser.read(new ByteArrayInputStream(zip.readAllBytes())));
                }
            }
        }

        int count = 0;
        Map<String, String> agencyNames = agencyNames(files.get("agency.txt"));
        Map<String, Stop> stopMap = importStops(files.get("stops.txt"), source);
        count += stopMap.size();
        Map<String, Route> routeMap = importRoutes(files.get("routes.txt"), agencyNames);
        count += routeMap.size();
        Map<String, GtfsParser.Row> calendar = calendarMap(files.get("calendar.txt"));
        Map<String, Trip> tripMap = importTrips(files.get("trips.txt"), routeMap, calendar, source);
        count += tripMap.size();
        count += importCalendarDates(files.get("calendar_dates.txt"));
        entityManager.flush();
        StopTimeImportResult stopTimeResult = importStopTimes(stopTimesZipEntry, tripMap, stopMap);
        count += stopTimeResult.stopTimes() + stopTimeResult.routeStops();
        return count;
    }

    private Map<String, String> agencyNames(List<GtfsParser.Row> rows) {
        Map<String, String> result = new HashMap<>();
        if (rows == null) return result;
        for (GtfsParser.Row row : rows) {
            String id = row.get("agency_id");
            String name = row.get("agency_name");
            if (!id.isBlank() && !name.isBlank()) result.put(id, name);
        }
        return result;
    }

    private Map<String, Stop> importStops(List<GtfsParser.Row> rows, String source) {
        Map<String, Stop> byExternalId = new HashMap<>();
        if (rows == null) return byExternalId;
        String prefix = source + ":";
        for (Stop existing : stops.findByStopIdStartingWith(prefix)) {
            byExternalId.put(existing.getStopId().substring(prefix.length()), existing);
        }
        List<Stop> batch = new ArrayList<>();
        for (GtfsParser.Row row : rows) {
            String externalId = row.get("stop_id");
            if (externalId.isBlank() || byExternalId.containsKey(externalId)) continue;
            Stop stop = new Stop();
            stop.setStopId(prefix + externalId);
            stop.setName(row.get("stop_name").isBlank() ? externalId : row.get("stop_name"));
            stop.setDescription(row.get("stop_desc"));
            stop.setZoneId(row.get("zone_id"));
            stop.setLatitude(row.decimal("stop_lat"));
            stop.setLongitude(row.decimal("stop_lon"));
            batch.add(stop);
            if (batch.size() >= BATCH_SIZE) {
                stops.saveAll(batch);
                batch.forEach(s -> byExternalId.put(s.getStopId().substring(prefix.length()), s));
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            stops.saveAll(batch);
            batch.forEach(s -> byExternalId.put(s.getStopId().substring(prefix.length()), s));
        }
        return byExternalId;
    }

    private Map<String, Route> importRoutes(List<GtfsParser.Row> rows, Map<String, String> agencyNames) {
        Map<String, Route> byExternalRouteId = new HashMap<>();
        if (rows == null) return byExternalRouteId;
        Map<String, Route> existing = new HashMap<>();
        for (Route route : routes.findAll()) existing.put(route.getAgencyId() + "|" + route.getRouteId(), route);
        List<Route> batch = new ArrayList<>();
        for (GtfsParser.Row row : rows) {
            String routeId = row.get("route_id");
            String agencyId = row.get("agency_id").isBlank() ? "gtfs" : row.get("agency_id");
            if (routeId.isBlank()) continue;
            String key = agencyId + "|" + routeId;
            Route route = existing.get(key);
            if (route == null) {
                route = new Route();
                route.setAgencyId(agencyId);
                route.setRouteId(routeId);
                batch.add(route);
            }
            route.setAgencyName(agencyNames.getOrDefault(agencyId, agencyId));
            route.setShortName(row.get("route_short_name").isBlank() ? routeId : row.get("route_short_name"));
            route.setLongName(row.get("route_long_name").isBlank() ? route.getShortName() : row.get("route_long_name"));
            route.setRouteType(row.get("route_type"));
            try { route.setRouteColor(Integer.parseInt(row.get("route_color"), 16)); } catch (Exception ignored) {}
            try { route.setTextColor(Integer.parseInt(row.get("route_text_color"), 16)); } catch (Exception ignored) {}
            existing.put(key, route);
            byExternalRouteId.put(routeId, route);
        }
        if (!batch.isEmpty()) routes.saveAll(batch);
        return byExternalRouteId;
    }

    private Map<String, GtfsParser.Row> calendarMap(List<GtfsParser.Row> rows) {
        Map<String, GtfsParser.Row> result = new HashMap<>();
        if (rows == null) return result;
        for (GtfsParser.Row row : rows) result.put(row.get("service_id"), row);
        return result;
    }

    private Map<String, Trip> importTrips(List<GtfsParser.Row> rows, Map<String, Route> routeMap,
                                          Map<String, GtfsParser.Row> calendar, String source) {
        Map<String, Trip> byExternalId = new HashMap<>();
        if (rows == null) return byExternalId;
        String prefix = source + ":";
        for (Trip existing : trips.findByTripIdStartingWith(prefix)) {
            byExternalId.put(existing.getTripId().substring(prefix.length()), existing);
        }
        List<Trip> batch = new ArrayList<>();
        for (GtfsParser.Row row : rows) {
            String externalId = row.get("trip_id");
            Route route = routeMap.get(row.get("route_id"));
            if (externalId.isBlank() || route == null) continue;
            Trip trip = byExternalId.get(externalId);
            if (trip == null) {
                trip = new Trip();
                trip.setTripId(prefix + externalId);
                batch.add(trip);
            }
            applyTrip(trip, row, calendar.get(row.get("service_id")), route);
            byExternalId.put(externalId, trip);
            if (batch.size() >= BATCH_SIZE) {
                trips.saveAll(batch);
                batch.clear();
            }
        }
        if (!batch.isEmpty()) trips.saveAll(batch);
        return byExternalId;
    }

    private void applyTrip(Trip trip, GtfsParser.Row row, GtfsParser.Row calendarRow, Route route) {
        trip.setRoute(route);
        trip.setServiceId(row.get("service_id"));
        trip.setTripHeadsign(row.get("trip_headsign"));
        try { trip.setDirectionId(Integer.valueOf(row.get("direction_id"))); } catch (Exception ignored) {}
        try { trip.setWheelchairAccessible(Integer.valueOf(row.get("wheelchair_accessible"))); } catch (Exception ignored) {}
        if (calendarRow != null) {
            LocalDate start = calendarRow.gtfsDate("start_date");
            LocalDate end = calendarRow.gtfsDate("end_date");
            trip.setStartDate(start != null ? start : LocalDate.now());
            trip.setEndDate(end != null ? end : trip.getStartDate());
            trip.setMonday("1".equals(calendarRow.get("monday")));
            trip.setTuesday("1".equals(calendarRow.get("tuesday")));
            trip.setWednesday("1".equals(calendarRow.get("wednesday")));
            trip.setThursday("1".equals(calendarRow.get("thursday")));
            trip.setFriday("1".equals(calendarRow.get("friday")));
            trip.setSaturday("1".equals(calendarRow.get("saturday")));
            trip.setSunday("1".equals(calendarRow.get("sunday")));
        } else {
            trip.setStartDate(LocalDate.now());
            trip.setEndDate(LocalDate.now());
            trip.setMonday(true); trip.setTuesday(true); trip.setWednesday(true); trip.setThursday(true);
            trip.setFriday(true); trip.setSaturday(true); trip.setSunday(true);
        }
    }

    private int importCalendarDates(List<GtfsParser.Row> rows) {
        if (rows == null) return 0;
        int count = 0;
        List<CalendarDate> batch = new ArrayList<>();
        for (GtfsParser.Row row : rows) {
            int date = row.integer("date", 0);
            String exceptionType = row.get("exception_type");
            if (row.get("service_id").isBlank() || date == 0 || calendarDates.existsByServiceIdAndDateAndExceptionType(row.get("service_id"), date, exceptionType)) continue;
            CalendarDate calendarDate = new CalendarDate();
            calendarDate.setServiceId(row.get("service_id"));
            calendarDate.setDate(date);
            calendarDate.setExceptionType(exceptionType);
            batch.add(calendarDate);
            if (batch.size() >= BATCH_SIZE) {
                calendarDates.saveAll(batch);
                count += batch.size();
                batch.clear();
            }
        }
        if (!batch.isEmpty()) {
            calendarDates.saveAll(batch);
            count += batch.size();
        }
        return count;
    }

    private StopTimeImportResult importStopTimes(byte[] csvBytes, Map<String, Trip> tripMap, Map<String, Stop> stopMap) throws Exception {
        if (csvBytes == null) return new StopTimeImportResult(0, 0);
        Map<String, RouteStopCandidate> routeStopCandidates = new LinkedHashMap<>();
        Set<String> existingRouteStopKeys = existingRouteStopKeys();
        int[] stopTimeCount = {0};
        List<Object[]> stopTimeBatch = new ArrayList<>();

        parser.forEachRow(new ByteArrayInputStream(csvBytes), row -> {
            Trip trip = tripMap.get(row.get("trip_id"));
            Stop stop = stopMap.get(row.get("stop_id"));
            if (trip == null || stop == null || trip.getRoute() == null) return;

            int sequence = row.integer("stop_sequence", 0);
            String arrival = blankToNull(row.time("arrival_time"));
            String departure = blankToNull(row.time("departure_time"));
            Double shapeDistance = shapeDistance(row.get("shape_dist_traveled"));
            stopTimeBatch.add(new Object[] {
                UUID.randomUUID(), trip.getId(), stop.getId(), sequence, trip.getStartDate(),
                arrival, departure, row.integer("pickup_type", 0), row.integer("drop_off_type", 0), shapeDistance
            });
            stopTimeCount[0]++;

            String candidateKey = trip.getRoute().getId() + "|" + stop.getId();
            RouteStopCandidate candidate = routeStopCandidates.get(candidateKey);
            if (candidate == null || sequence < candidate.sequence()) {
                routeStopCandidates.put(candidateKey, new RouteStopCandidate(trip.getRoute(), stop, sequence));
            }

            if (stopTimeBatch.size() >= BATCH_SIZE) {
                jdbc.batchUpdate("INSERT INTO stop_times (id, trip_id, stop_id, \"sequence\", service_date, arrival_time, departure_time, pickup_type, drop_off_type, shape_dist_traveled) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", stopTimeBatch);
                stopTimeBatch.clear();
            }
        });
        if (!stopTimeBatch.isEmpty()) {
            jdbc.batchUpdate("INSERT INTO stop_times (id, trip_id, stop_id, \"sequence\", service_date, arrival_time, departure_time, pickup_type, drop_off_type, shape_dist_traveled) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)", stopTimeBatch);
        }

        List<Object[]> routeStopBatch = new ArrayList<>();
        int routeStopCount = 0;
        for (RouteStopCandidate candidate : routeStopCandidates.values()) {
            String key = candidate.route().getId() + "|" + candidate.stop().getId();
            if (existingRouteStopKeys.contains(key)) continue;
            routeStopBatch.add(new Object[] { UUID.randomUUID(), candidate.route().getId(), candidate.stop().getId(), candidate.sequence(), null });
            routeStopCount++;
            if (routeStopBatch.size() >= BATCH_SIZE) {
                jdbc.batchUpdate("INSERT INTO route_stops (id, route_id, stop_id, \"sequence\", distance_meters) VALUES (?, ?, ?, ?, ?)", routeStopBatch);
                routeStopBatch.clear();
            }
        }
        if (!routeStopBatch.isEmpty()) {
            jdbc.batchUpdate("INSERT INTO route_stops (id, route_id, stop_id, \"sequence\", distance_meters) VALUES (?, ?, ?, ?, ?)", routeStopBatch);
        }
        return new StopTimeImportResult(stopTimeCount[0], routeStopCount);
    }

    private record StopTimeImportResult(int stopTimes, int routeStops) {}

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }

    private Double shapeDistance(String value) {
        try { return value == null || value.isBlank() ? null : Double.valueOf(value); }
        catch (NumberFormatException e) { return null; }
    }

    private Set<String> existingRouteStopKeys() {
        Set<String> keys = new HashSet<>();
        for (RouteStop routeStop : routeStops.findAll()) {
            keys.add(routeStop.getRoute().getId() + "|" + routeStop.getStop().getId());
        }
        return keys;
    }

    private String sourceKey(String sourceName, byte[] zipBytes) throws Exception {
        String base = sourceName == null ? "gtfs" : sourceName;
        int slash = Math.max(base.lastIndexOf('/'), base.lastIndexOf('\\'));
        base = slash >= 0 ? base.substring(slash + 1) : base;
        int dot = base.lastIndexOf('.');
        if (dot > 0) base = base.substring(0, dot);
        base = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        if (base.isBlank()) base = "gtfs";
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(zipBytes);
        StringBuilder hex = new StringBuilder();
        for (int i = 0; i < 4; i++) hex.append(String.format("%02x", hash[i]));
        return base + "-" + hex;
    }

    private String baseName(String path) {
        int slash = path.lastIndexOf('/');
        return (slash >= 0 ? path.substring(slash + 1) : path).toLowerCase(Locale.ROOT);
    }

    private record RouteStopCandidate(Route route, Stop stop, int sequence) {}
}
