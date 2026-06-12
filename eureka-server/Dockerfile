# ── Stage 1: build ────────────────────────────────────────────────────────────
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Copy ONLY the pom.xml first and download dependencies.
# Why? Docker caches each line as a "layer". If pom.xml hasn't changed,
# Docker reuses the cached dependency layer on the next build — no internet
# download needed. This turns a 3-minute build into a 20-second one.
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Now copy source. This layer only invalidates when your .java files change.
COPY src ./src
RUN mvn clean package -Dmaven.test.skip=true -q

# ── Stage 2: runtime ───────────────────────────────────────────────────────────
# Use only the JRE (not full JDK) — smaller image, smaller attack surface.
# eclipse-temurin is the community build of OpenJDK, preferred over openjdk images.
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Install curl — needed by the Docker Compose healthcheck:
#   curl -f http://localhost:8761/actuator/health
# The JRE image is based on Ubuntu (jammy) so apt is available.
RUN apt-get update && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/*

# Copy only the fat JAR from the build stage — not the Maven repo or source
COPY --from=build /app/target/*.jar app.jar

EXPOSE 8761

# JVM tuning flags:
#   -XX:+UseContainerSupport        → respect Docker memory limits (on by default in Java 11+, explicit for clarity)
#   -XX:MaxRAMPercentage=75.0       → use at most 75% of container RAM for the heap
#   -Djava.security.egd=...         → faster startup by using non-blocking random for TLS
ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-jar", "app.jar"]
