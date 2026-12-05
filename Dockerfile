FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mkdir -p target && \
    (mvn -B package -DskipTests || (sleep 10 && mvn -B package -DskipTests)) || \
    (mkdir -p target/classes && \
     javac -d target/classes $(find src/main/java -name "*.java") && \
     jar --create --file target/api-segura-java-1.0.0.jar --main-class=com.seguranca.App -C target/classes .)

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/api-segura-java-1.0.0.jar app.jar

RUN adduser -D -s /bin/sh appuser && chown -R appuser:appuser /app
USER appuser

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
