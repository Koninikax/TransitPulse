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
    @GetMapping("/stops") public List<StopResponse> stops(@RequestParam(required=false) String q) { return service.searchStops(q).stream().map(StopResponse::of).toList(); }
    @GetMapping("/stops/nearby") public List<StopResponse> nearby(@RequestParam double lat, @RequestParam double lon, @RequestParam(defaultValue="20") int limit) { return service.nearby(lat,lon,limit).stream().map(StopResponse::of).toList(); }
    @GetMapping("/routes") public List<RouteResponse> routes(@RequestParam(required=false) String q) { return service.searchRoutes(q).stream().map(RouteResponse::of).toList(); }
    @GetMapping("/routes/{id}/stops") public List<RouteStop> routeStops(@PathVariable UUID id) { return service.routeStops(id); }
    @GetMapping("/trips/{tripId}/stops/{stopId}/schedule") public List<ScheduleResponse> schedule(@PathVariable UUID tripId, @PathVariable UUID stopId) { return service.schedule(tripId,stopId).stream().map(ScheduleResponse::of).toList(); }
    @GetMapping("/incidents") public List<IncidentResponse> incidents(@RequestParam(required=false) UUID routeId, @RequestParam(required=false) UUID stopId) { return service.incidents(routeId,stopId).stream().map(i -> IncidentResponse.of(i,0,0)).toList(); }
    @PostMapping("/incidents") public IncidentResponse report(@Valid @RequestBody CreateIncidentRequest request, @RequestHeader(value="X-User-Id", required=false) UUID userId) { Incident i=service.reportIncident(request,userId==null?UUID.randomUUID():userId); return IncidentResponse.of(i,0,0); }
    @PostMapping("/incidents/{id}/verify") public void verify(@PathVariable UUID id, @RequestParam boolean accurate, @RequestHeader(value="X-User-Id", required=false) UUID userId) { service.verify(id,userId==null?UUID.randomUUID():userId,accurate); }
    @PostMapping("/subscriptions") public AlertSubscription subscribe(@RequestBody SubscriptionRequest request, @RequestHeader(value="X-User-Id", required=false) UUID userId) { return service.subscribe(userId==null?UUID.randomUUID():userId,request.routeId(),request.stopId()); }
    @GetMapping("/subscriptions") public List<AlertSubscription> subscriptions(@RequestHeader(value="X-User-Id", required=false) UUID userId) { return service.subscriptions(userId==null?UUID.randomUUID():userId); }
    @PostMapping("/admin/gtfs/import") public Map<String,Integer> importGtfs(@RequestParam("file") MultipartFile file) throws Exception { return Map.of("imported", importer.importZip(file.getBytes(), file.getOriginalFilename())); }
}
