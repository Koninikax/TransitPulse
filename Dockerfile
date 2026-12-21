# ---------- Frontend build ----------
FROM node:22-alpine AS frontend
WORKDIR /app/frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

# ---------- Backend build ----------
FROM maven:3.9-eclipse-temurin-21 AS backend
WORKDIR /app
COPY backend/pom.xml backend/
RUN mvn -q -f backend/pom.xml dependency:go-offline -DskipTests || true
COPY backend/src backend/src
COPY --from=frontend /app/frontend/dist/. backend/src/main/resources/static/
RUN mvn -q -f backend/pom.xml -DskipTests package

# ---------- Runtime ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=backend /app/backend/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "SERVER_PORT=${PORT:-8080} java -jar app.jar"]
