package com.transitpulse.web;

import com.transitpulse.domain.*;
import com.transitpulse.service.*;
import com.transitpulse.web.dto.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class TransitController {
    private final TransitService service; private final GtfsImportService importer;
    public TransitController(TransitService s, GtfsImportService i) { service=s; importer=i; }
    @GetMapping("/stops") public List<StopResponse> stops(@RequestParam(required=false) String q, @RequestParam(required=false) Double lat, @RequestParam(required=false) Double lon, @RequestParam(required=false) Double radiusKm) { return service.searchStops(q, lat, lon, radiusKm).stream().map(StopResponse::of).toList(); }
    @GetMapping("/stops/nearby") public List<StopResponse> nearby(@RequestParam double lat, @RequestParam double lon, @RequestParam(defaultValue="20") int limit) { return service.nearby(lat,lon,limit).stream().map(StopResponse::of).toList(); }
    @GetMapping("/stops/{id}/routes") public List<RouteResponse> stopRoutes(@PathVariable UUID id) { return service.routesForStop(id).stream().map(RouteResponse::of).toList(); }
    @GetMapping("/routes") public List<RouteResponse> routes(@RequestParam(required=false) String q, @RequestParam(required=false) String agency, @RequestParam(required=false) Double lat, @RequestParam(required=false) Double lon, @RequestParam(required=false) Double radiusKm) { return service.searchRoutes(q, agency, lat, lon, radiusKm).stream().map(RouteResponse::of).toList(); }
    @GetMapping("/routes/{id}") public RouteResponse route(@PathVariable UUID id) { return RouteResponse.of(service.route(id)); }
    @GetMapping("/stops/{id}") public StopResponse stop(@PathVariable UUID id) { return StopResponse.of(service.stop(id)); }
    @GetMapping("/agencies") public List<AgencyResponse> agencies(@RequestParam(required=false) Double lat, @RequestParam(required=false) Double lon, @RequestParam(required=false) Double radiusKm) { return service.agencies(lat, lon, radiusKm).stream().map(row -> new AgencyResponse(row[0], row[1])).toList(); }
    @GetMapping("/routes/{id}/stops") public List<RouteStopResponse> routeStops(@PathVariable UUID id) { return service.routeStops(id).stream().map(RouteStopResponse::of).toList(); }
    @GetMapping("/routes/{id}/trips") public List<TripResponse> routeTrips(@PathVariable UUID id) { return service.tripsForRoute(id).stream().map(TripResponse::of).toList(); }
    @GetMapping("/trips/{tripId}/schedule") public List<TripScheduleResponse> tripSchedule(@PathVariable UUID tripId) { return service.tripSchedule(tripId).stream().map(TripScheduleResponse::of).toList(); }
    @GetMapping("/trips/{tripId}/stops/{stopId}/schedule") public List<ScheduleResponse> schedule(@PathVariable UUID tripId, @PathVariable UUID stopId) { return service.schedule(tripId,stopId).stream().map(ScheduleResponse::of).toList(); }
    @GetMapping("/incidents") public List<IncidentResponse> incidents(@RequestParam(required=false) UUID routeId, @RequestParam(required=false) UUID stopId) { return service.incidents(routeId,stopId).stream().map(i -> { long[] c = service.verificationCounts(i.getId()); return IncidentResponse.of(i, c[0], c[1], i.getRouteId()==null?null:service.routeLabel(i.getRouteId()), i.getStopId()==null?null:service.stopLabel(i.getStopId())); }).toList(); }
    @PostMapping("/incidents") public IncidentResponse report(@Valid @RequestBody CreateIncidentRequest request, @RequestHeader(value="X-User-Id", required=false) UUID userId) { Incident i=service.reportIncident(request,userId==null?UUID.randomUUID():userId); return IncidentResponse.of(i,0,0, request.routeId()==null?null:service.routeLabel(request.routeId()), request.stopId()==null?null:service.stopLabel(request.stopId())); }
    @PostMapping("/incidents/{id}/verify") public void verify(@PathVariable UUID id, @RequestParam boolean accurate, @RequestHeader(value="X-User-Id", required=false) UUID userId) { service.verify(id,userId==null?UUID.randomUUID():userId,accurate); }
    @PostMapping("/subscriptions") public SubscriptionResponse subscribe(@RequestBody SubscriptionRequest request, @RequestHeader(value="X-User-Id", required=false) UUID userId) { AlertSubscription s = service.subscribe(userId==null?UUID.randomUUID():userId,request.routeId(),request.stopId()); return SubscriptionResponse.of(s, request.routeId()==null?null:service.routeLabel(request.routeId()), request.stopId()==null?null:service.stopLabel(request.stopId())); }
    @GetMapping("/subscriptions") public List<SubscriptionResponse> subscriptions(@RequestHeader(value="X-User-Id", required=false) UUID userId) { return service.subscriptions(userId==null?UUID.randomUUID():userId).stream().map(s -> SubscriptionResponse.of(s, s.getRouteId()==null?null:service.routeLabel(s.getRouteId()), s.getStopId()==null?null:service.stopLabel(s.getStopId()))).toList(); }
    @DeleteMapping("/subscriptions/{id}") public void unsubscribe(@PathVariable UUID id, @RequestHeader(value="X-User-Id", required=false) UUID userId) { service.deleteSubscription(id, userId==null?UUID.randomUUID():userId); }
    @PostMapping("/admin/gtfs/import") public Map<String,Integer> importGtfs(@RequestParam("file") MultipartFile file) throws Exception { return Map.of("imported", importer.importZip(file.getBytes(), file.getOriginalFilename())); }
}
