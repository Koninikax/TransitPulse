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
    public List<Stop> searchStops(String query) { return query == null || query.isBlank() ? stops.findAll(PageRequest.of(0,20)).getContent() : stops.findByNameContainingIgnoreCase(query, PageRequest.of(0,20)); }
    public List<Stop> nearby(double lat, double lon, int limit) { return stops.findNearby(lat, lon, PageRequest.of(0, Math.max(1, Math.min(limit,100)))); }
    public List<Route> searchRoutes(String query) { String q=query==null?"":query.toLowerCase(Locale.ROOT); return routes.findAll().stream().filter(r -> r.getShortName().toLowerCase(Locale.ROOT).contains(q) || r.getLongName().toLowerCase(Locale.ROOT).contains(q) || r.getAgencyName().toLowerCase(Locale.ROOT).contains(q)).limit(50).toList(); }
    public List<RouteStop> routeStops(UUID routeId) { return routeStops.findByRouteIdOrderBySequence(routeId); }
    public List<StopTime> schedule(UUID tripId, UUID stopId) { return stopTimes.findByTripIdAndStopIdOrderBySequence(tripId, stopId); }
    public List<Incident> incidents(UUID routeId, UUID stopId) { return incidents.findByRouteIdOrStopId(routeId, stopId, PageRequest.of(0,50)); }
    public Incident reportIncident(CreateIncidentRequest request, UUID reporterId) { Incident x=new Incident(); x.setTitle(request.title()); x.setDescription(request.description()); x.setType(Incident.Type.valueOf(request.type().toUpperCase(Locale.ROOT))); x.setRouteId(request.routeId()); x.setStopId(request.stopId()); x.setLatitude(request.latitude()); x.setLongitude(request.longitude()); x.setReporterId(reporterId); x.setExpiresAt(Instant.now().plus(6, ChronoUnit.HOURS)); Incident saved=incidents.save(x); queueNotifications(saved); return saved; }
    public void verify(UUID incidentId, UUID reporterId, boolean accurate) { if (verifications.existsByIncidentIdAndReporterId(incidentId, reporterId)) return; ReportVerification v=new ReportVerification(); v.setIncidentId(incidentId); v.setReporterId(reporterId); v.setAccurate(accurate); verifications.save(v); Incident incident=incidents.findById(incidentId).orElseThrow(); long yes=verifications.countByIncidentIdAndAccurateTrue(incidentId); long no=verifications.findByIncidentId(incidentId).stream().filter(x -> !x.isAccurate()).count(); if (yes >= 2) incident.setStatus(Incident.Status.CONFIRMED); if (no >= 2) incident.setStatus(Incident.Status.RESOLVED); incidents.save(incident); }
    public AlertSubscription subscribe(UUID subscriberId, UUID routeId, UUID stopId) { AlertSubscription s=new AlertSubscription(); s.setSubscriberId(subscriberId); s.setRouteId(routeId); s.setStopId(stopId); return subscriptions.save(s); }
    public List<AlertSubscription> subscriptions(UUID subscriberId) { return subscriptions.findBySubscriberId(subscriberId); }
    private void queueNotifications(Incident incident) { List<AlertSubscription> matches=new ArrayList<>(); if (incident.getRouteId()!=null) matches.addAll(subscriptions.findByRouteIdAndActiveTrue(incident.getRouteId())); if (incident.getStopId()!=null) matches.addAll(subscriptions.findByStopIdAndActiveTrue(incident.getStopId())); for (AlertSubscription s: matches) { NotificationOutbox n=new NotificationOutbox(); n.setIncidentId(incident.getId()); n.setSubscriberId(s.getSubscriberId()); n.setChannel("IN_APP"); n.setPayload("{\"title\":\""+incident.getTitle().replace("\"","'")+"\"}"); outbox.save(n); } }
    @Scheduled(fixedDelayString = "${transitpulse.expiration-interval-ms:300000}") public void expireStale() { incidents.findByStatusAndExpiresAtBefore(Incident.Status.REPORTED, Instant.now()).forEach(i -> { i.setStatus(Incident.Status.EXPIRED); incidents.save(i); }); }
}
