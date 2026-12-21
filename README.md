
# TransitPulse

TransitPulse is a Spring Boot 4 backend for public-transport search, GTFS static-data import, community incident reporting, report verification, route subscriptions, and notification outbox processing.

## Quick start

```bash
docker compose up -d postgres redis
./backend/mvnw -f backend/pom.xml spring-boot:run
```

Import a GTFS zip:

```bash
curl -F "file=@feed.zip" http://localhost:8080/api/admin/gtfs/import
```

## Main endpoints

- `GET /api/stops?q=`
- `GET /api/stops/nearby?lat=...&lon=...&limit=20`
- `GET /api/routes?q=`
- `GET /api/routes/{id}/stops`
- `GET /api/trips/{tripId}/stops/{stopId}/schedule`
- `GET /api/incidents`
- `POST /api/incidents`
- `POST /api/incidents/{id}/verify?accurate=true`
- `POST /api/subscriptions`
- `GET /api/subscriptions`

## Local demo data

The local database was seeded from public GTFS feeds in [`reclaimchennai/India_GTFS`](https://github.com/reclaimchennai/India_GTFS):

- Bengaluru bus + metro
- Kolkata all-modes feed
- Pune bus + metro

Imported row counts after seeding: 26,525 stops, 8,504 routes, 96,627 trips, 2,885,993 stop times, and 369,201 route-stop links.

The backend currently permits requests for development. Production deployments should add real authentication, authorization for the GTFS import endpoint, PostGIS geography columns/indexes, Flyway migrations, and an async notification worker.
<img width="1865" height="913" alt="Screenshot 2026-12-21 093008" src="https://github.com/user-attachments/assets/6e233d8f-d9ba-4991-9bda-23a1f846d7f6" />
<img width="1867" height="912" alt="Screenshot 2026-12-21 094026" src="https://github.com/user-attachments/assets/bb38da1c-1677-46c9-9f1b-d817244946f5" />
