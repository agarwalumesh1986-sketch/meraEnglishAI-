# Build the Maven project packed as one source ZIP for easy GitHub upload.
FROM python:3.12-alpine AS unpack
WORKDIR /source
COPY backend-source.zip /tmp/backend-source.zip
RUN python -c "import zipfile; zipfile.ZipFile('/tmp/backend-source.zip').extractall('/source')"

FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY --from=unpack /source/pom.xml ./pom.xml
COPY --from=unpack /source/src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/english-coach-api-0.1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-XX:MaxRAMPercentage=75.0","-jar","app.jar"]
