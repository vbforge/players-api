# ---- build stage ----
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml ./
RUN mvn -B -q dependency:go-offline
COPY src ./src
RUN mvn -B -q -DskipTests package

# ---- runtime stage ----
FROM eclipse-temurin:21-jre-alpine
LABEL authors="vbforge"
RUN addgroup -S app && adduser -S app -G app
WORKDIR /app
COPY --from=build /workspace/target/players-api-0.0.1-SNAPSHOT.jar /app/players-api.jar
USER app
EXPOSE 8084
ENTRYPOINT ["java", "-jar", "/app/players-api.jar"]
