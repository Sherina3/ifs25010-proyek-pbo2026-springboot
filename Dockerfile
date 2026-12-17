# ---------- Tahap 1: build (mode produksi Vaadin) ----------
FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml ./
COPY src ./src
RUN mvn -B -Pproduction -DskipTests -Djacoco.skip=true package

# ---------- Tahap 2: runtime ----------
FROM eclipse-temurin:25-jre
WORKDIR /app
RUN useradd --system --create-home app \
 && mkdir -p /app/uploads \
 && chown -R app:app /app
COPY --from=build --chown=app:app /app/target/ifs25010-proyek-pbo2026-springboot-0.0.1-SNAPSHOT.jar /app/app.jar
USER app

# Port wajib sama dengan yang diminta platform deploy (Delcom: 5701)
ENV APP_PORT=5701 \
    UPLOAD_DIR=/app/uploads
EXPOSE 5701
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
