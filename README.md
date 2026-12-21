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

The backend currently permits requests for development. Production deployments should add real authentication, authorization for the GTFS import endpoint, PostGIS geography columns/indexes, Flyway migrations, and an async notification worker.
