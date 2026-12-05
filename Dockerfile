# syntax=docker/dockerfile:1

# ---------- Estágio de build ----------
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# Configura mirror do Google para evitar erro 429 do Maven Central
RUN mkdir -p /root/.m2 && \
    cat > /root/.m2/settings.xml <<'SETTINGS'
<settings>
  <mirrors>
    <mirror>
      <id>google-maven-central</id>
      <name>Google Maven Central Mirror</name>
      <url>https://maven-central.storage-download.googleapis.com/maven2/</url>
      <mirrorOf>central</mirrorOf>
    </mirror>
  </mirrors>
</settings>
SETTINGS

COPY pom.xml .
COPY src ./src

# Usa cache persistente do Maven entre builds
RUN --mount=type=cache,target=/root/.m2 mvn clean package -DskipTests

# ---------- Estágio final ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
