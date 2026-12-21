package com.transitpulse.service;

import com.transitpulse.domain.*;
import com.transitpulse.repository.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GtfsImportService {
    private final RouteRepository routes; private final StopRepository stops; private final RouteStopRepository routeStops;
    private final TripRepository trips; private final StopTimeRepository stopTimes; private final CalendarDateRepository calendarDates; private final GtfsParser parser;
    public GtfsImportService(RouteRepository r, StopRepository s, RouteStopRepository rs, TripRepository t, StopTimeRepository st, CalendarDateRepository c, GtfsParser p) { routes=r; stops=s; routeStops=rs; trips=t; stopTimes=st; calendarDates=c; parser=p; }
    @Transactional public int importZip(byte[] zipBytes) throws Exception {
        int count = 0;
        try (java.util.zip.ZipInputStream zip = new java.util.zip.ZipInputStream(new java.io.ByteArrayInputStream(zipBytes))) {
            java.util.zip.ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                String name = entry.getName().toLowerCase(Locale.ROOT);
                if (name.endsWith("stops.txt")) count += importStops(zip);
                else if (name.endsWith("routes.txt")) count += importRoutes(zip);
                else if (name.endsWith("trips.txt")) count += importTrips(zip);
                else if (name.endsWith("stop_times.txt")) count += importStopTimes(zip);
                else if (name.endsWith("calendar_dates.txt")) count += importCalendarDates(zip);
                zip.closeEntry();
            }
        }
        return count;
    }
    private int importStops(java.io.InputStream in) throws Exception { int n=0; for (GtfsParser.Row row: parser.read(in).values()) { String id=row.get("stop_id"); if (id.isBlank() || stops.findByStopId(id).isPresent()) continue; Stop s=new Stop(); s.setStopId(id); s.setName(row.get("stop_name").isBlank()?id:row.get("stop_name")); s.setDescription(row.get("stop_desc")); s.setZoneId(row.get("zone_id")); s.setLatitude(row.decimal("stop_lat")); s.setLongitude(row.decimal("stop_lon")); stops.save(s); n++; } return n; }
    private int importRoutes(java.io.InputStream in) throws Exception { int n=0; for (GtfsParser.Row row: parser.read(in).values()) { String agency=row.get("agency_id").isBlank()?"gtfs":row.get("agency_id"); String routeId=row.get("route_id"); if (routeId.isBlank()) continue; if (routes.findByAgencyIdAndRouteId(agency, routeId).isPresent()) continue; Route r=new Route(); r.setAgencyId(agency); r.setAgencyName(agency); r.setRouteId(routeId); r.setShortName(row.get("route_short_name").isBlank()?routeId:row.get("route_short_name")); r.setLongName(row.get("route_long_name").isBlank()?r.getShortName():row.get("route_long_name")); r.setRouteType(row.get("route_type")); try { r.setRouteColor(Integer.parseInt(row.get("route_color"),16)); } catch(Exception ignored){} try { r.setTextColor(Integer.parseInt(row.get("route_text_color"),16)); } catch(Exception ignored){} routes.save(r); n++; } return n; }
    private int importTrips(java.io.InputStream in) throws Exception { int n=0; Map<String,Route> cache=new HashMap<>(); for (GtfsParser.Row row: parser.read(in).values()) { String tripId=row.get("trip_id"); if (tripId.isBlank() || trips.findByTripId(tripId).isPresent()) continue; Route r=cache.computeIfAbsent(row.get("route_id"), id -> routes.findByAgencyIdAndRouteId("gtfs", id).orElse(null)); if (r==null) continue; Trip t=new Trip(); t.setRoute(r); t.setServiceId(row.get("service_id")); t.setTripId(tripId); t.setTripHeadsign(row.get("trip_headsign")); try { t.setDirectionId(Integer.valueOf(row.get("direction_id"))); } catch(Exception ignored){} try { t.setWheelchairAccessible(Integer.valueOf(row.get("wheelchair_accessible"))); } catch(Exception ignored){} t.setStartDate(row.date("start_date") != null ? row.date("start_date") : java.time.LocalDate.now()); t.setEndDate(row.date("end_date") != null ? row.date("end_date") : t.getStartDate()); t.setMonday("1".equals(row.get("monday"))); t.setTuesday("1".equals(row.get("tuesday"))); t.setWednesday("1".equals(row.get("wednesday"))); t.setThursday("1".equals(row.get("thursday"))); t.setFriday("1".equals(row.get("friday"))); t.setSaturday("1".equals(row.get("saturday"))); t.setSunday("1".equals(row.get("sunday"))); trips.save(t); n++; } return n; }
    private int importStopTimes(java.io.InputStream in) throws Exception { int n=0; for (GtfsParser.Row row: parser.read(in).values()) { String tripId=row.get("trip_id"); String stopId=row.get("stop_id"); if (tripId.isBlank() || stopId.isBlank()) continue; Trip t=trips.findByTripId(tripId).orElse(null); Stop s=stops.findByStopId(stopId).orElse(null); if (t==null || s==null) continue; StopTime st=new StopTime(); st.setTrip(t); st.setStop(s); st.setSequence(row.integer("stop_sequence",0)); st.setArrivalTime(row.time("arrival_time")); st.setDepartureTime(row.time("departure_time")); st.setPickupType(row.integer("pickup_type",0)); st.setDropOffType(row.integer("drop_off_type",0)); try { st.setShapeDistTraveled(Double.valueOf(row.get("shape_dist_traveled"))); } catch(Exception ignored){} stopTimes.save(st); n++; } return n; }
    private int importCalendarDates(java.io.InputStream in) throws Exception { int n=0; for (GtfsParser.Row row: parser.read(in).values()) { CalendarDate c=new CalendarDate(); c.setServiceId(row.get("service_id")); c.setDate(row.integer("date",0)); c.setExceptionType(row.get("exception_type")); calendarDates.save(c); n++; } return n; }
}
