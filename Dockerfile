FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -e clean package -DskipTests || (sleep 5 && mvn -B -e clean package -DskipTests)

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/api-segura-java-1.0.0.jar app.jar

RUN adduser -D -s /bin/sh appuser && chown -R appuser:appuser /app
USER appuser

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
