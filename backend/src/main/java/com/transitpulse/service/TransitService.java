package com.transitpulse.service;

import com.transitpulse.domain.*;
import com.transitpulse.repository.*;
import com.transitpulse.web.dto.CreateIncidentRequest;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class TransitService {
    private final StopRepository stops; private final RouteRepository routes; private final RouteStopRepository routeStops; private final TripRepository trips; private final StopTimeRepository stopTimes; private final IncidentRepository incidents; private final ReportVerificationRepository verifications; private final AlertSubscriptionRepository subscriptions; private final NotificationOutboxRepository outbox;
    public TransitService(StopRepository s, RouteRepository r, RouteStopRepository rs, TripRepository t, StopTimeRepository st, IncidentRepository i, ReportVerificationRepository v, AlertSubscriptionRepository a, NotificationOutboxRepository o) { stops=s; routes=r; routeStops=rs; trips=t; stopTimes=st; incidents=i; verifications=v; subscriptions=a; outbox=o; }
    private static double[] bbox(double lat, double lon, double radiusM) {
        double latDelta = radiusM / 111320.0;
        double lonDelta = radiusM / (111320.0 * Math.max(0.01, Math.abs(Math.cos(Math.toRadians(lat)))));
        return new double[]{lat - latDelta, lat + latDelta, lon - lonDelta, lon + lonDelta};
    }
    public List<Stop> searchStops(String query, Double lat, Double lon, Double radiusKm) {
        if (lat != null && lon != null && radiusKm != null) {
            double radiusM = radiusKm * 1000; double[] b = bbox(lat, lon, radiusM);
            return stops.searchNear(query == null ? "" : query, lat, lon, b[0], b[1], b[2], b[3], radiusM, PageRequest.of(0, 30));
        }
        return query == null || query.isBlank() ? stops.findAll(PageRequest.of(0,20)).getContent() : stops.findByNameContainingIgnoreCase(query, PageRequest.of(0,20));
    }
    public List<Stop> nearby(double lat, double lon, int limit) { return stops.findNearby(lat, lon, PageRequest.of(0, Math.max(1, Math.min(limit,100)))); }
    public List<Route> searchRoutes(String query, String agencyId, Double lat, Double lon, Double radiusKm) {
        String q=query==null?"":query.toLowerCase(Locale.ROOT); String a=agencyId==null?"":agencyId;
        Set<UUID> nearIds = null;
        if (lat != null && lon != null && radiusKm != null) {
            double radiusM = radiusKm * 1000; double[] b = bbox(lat, lon, radiusM);
            nearIds = new HashSet<>(routes.findIdsNear(lat, lon, b[0], b[1], b[2], b[3], radiusM));
        }
        final Set<UUID> ids = nearIds;
        return routes.findAll().stream().filter(r -> (ids == null || ids.contains(r.getId())) && (a.isEmpty() || r.getAgencyId().equals(a)) && (r.getShortName().toLowerCase(Locale.ROOT).contains(q) || r.getLongName().toLowerCase(Locale.ROOT).contains(q) || r.getAgencyName().toLowerCase(Locale.ROOT).contains(q))).limit(50).toList();
    }
    public List<String[]> agencies(Double lat, Double lon, Double radiusKm) {
        List<Object[]> rows;
        if (lat != null && lon != null && radiusKm != null) {
            double radiusM = radiusKm * 1000; double[] b = bbox(lat, lon, radiusM);
            rows = routes.findAgenciesNear(lat, lon, b[0], b[1], b[2], b[3], radiusM);
        } else rows = routes.findAgencies();
        return rows.stream().map(row -> new String[]{(String) row[0], (String) row[1]}).toList();
    }
    public List<RouteStop> routeStops(UUID routeId) { return routeStops.findByRouteIdOrderBySequence(routeId); }
    public List<Trip> tripsForRoute(UUID routeId) { return trips.findByRouteId(routeId, PageRequest.of(0,100)); }
    public List<StopTime> tripSchedule(UUID tripId) { return stopTimes.findByTripIdOrderBySequence(tripId); }
    public List<Route> routesForStop(UUID stopId) { Map<UUID, Route> result = new LinkedHashMap<>(); for (RouteStop rs : routeStops.findByStopIdOrderBySequence(stopId)) result.putIfAbsent(rs.getRoute().getId(), rs.getRoute()); return List.copyOf(result.values()); }
    public List<StopTime> schedule(UUID tripId, UUID stopId) { return stopTimes.findByTripIdAndStopIdOrderBySequence(tripId, stopId); }
    public List<Incident> incidents(UUID routeId, UUID stopId) { return routeId == null && stopId == null ? incidents.findAll(PageRequest.of(0,50)).getContent() : incidents.findByRouteIdOrStopId(routeId, stopId, PageRequest.of(0,50)); }
    public long[] verificationCounts(UUID incidentId) { long yes = verifications.countByIncidentIdAndAccurateTrue(incidentId); return new long[]{yes, verifications.countByIncidentId(incidentId) - yes}; }
    public Stop stop(UUID id) { return stops.findById(id).orElseThrow(); }
    public Route route(UUID id) { return routes.findById(id).orElseThrow(); }
    public String routeLabel(UUID id) { return routes.findById(id).map(r -> r.getAgencyName() + " " + r.getShortName()).orElse(null); }
    public String stopLabel(UUID id) { return stops.findById(id).map(Stop::getName).orElse(null); }
    public Incident reportIncident(CreateIncidentRequest request, UUID reporterId) { Incident x=new Incident(); x.setTitle(request.title()); x.setDescription(request.description()); x.setType(Incident.Type.valueOf(request.type().toUpperCase(Locale.ROOT))); x.setRouteId(request.routeId()); x.setStopId(request.stopId()); x.setLatitude(request.latitude()); x.setLongitude(request.longitude()); x.setReporterId(reporterId); x.setExpiresAt(Instant.now().plus(6, ChronoUnit.HOURS)); Incident saved=incidents.save(x); queueNotifications(saved); return saved; }
    public void verify(UUID incidentId, UUID reporterId, boolean accurate) { if (verifications.existsByIncidentIdAndReporterId(incidentId, reporterId)) return; ReportVerification v=new ReportVerification(); v.setIncidentId(incidentId); v.setReporterId(reporterId); v.setAccurate(accurate); verifications.save(v); Incident incident=incidents.findById(incidentId).orElseThrow(); long yes=verifications.countByIncidentIdAndAccurateTrue(incidentId); long no=verifications.findByIncidentId(incidentId).stream().filter(x -> !x.isAccurate()).count(); if (yes >= 2) incident.setStatus(Incident.Status.CONFIRMED); if (no >= 2) incident.setStatus(Incident.Status.RESOLVED); incidents.save(incident); }
    public AlertSubscription subscribe(UUID subscriberId, UUID routeId, UUID stopId) { AlertSubscription s=new AlertSubscription(); s.setSubscriberId(subscriberId); s.setRouteId(routeId); s.setStopId(stopId); return subscriptions.save(s); }
    public List<AlertSubscription> subscriptions(UUID subscriberId) { return subscriptions.findBySubscriberId(subscriberId); }
    public void deleteSubscription(UUID id, UUID subscriberId) { AlertSubscription s = subscriptions.findById(id).orElseThrow(); if (!s.getSubscriberId().equals(subscriberId)) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN); subscriptions.delete(s); }
    private void queueNotifications(Incident incident) { List<AlertSubscription> matches=new ArrayList<>(); if (incident.getRouteId()!=null) matches.addAll(subscriptions.findByRouteIdAndActiveTrue(incident.getRouteId())); if (incident.getStopId()!=null) matches.addAll(subscriptions.findByStopIdAndActiveTrue(incident.getStopId())); for (AlertSubscription s: matches) { NotificationOutbox n=new NotificationOutbox(); n.setIncidentId(incident.getId()); n.setSubscriberId(s.getSubscriberId()); n.setChannel("IN_APP"); n.setPayload("{\"title\":\""+incident.getTitle().replace("\"","'")+"\"}"); outbox.save(n); } }
    @Scheduled(fixedDelayString = "${transitpulse.expiration-interval-ms:300000}") public void expireStale() { incidents.findByStatusAndExpiresAtBefore(Incident.Status.REPORTED, Instant.now()).forEach(i -> { i.setStatus(Incident.Status.EXPIRED); incidents.save(i); }); }
}
