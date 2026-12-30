# Stage 1: build the jar. The JDK and Maven stay out of the final image.
FROM eclipse-temurin:21-jdk AS build
WORKDIR /app
COPY .mvn .mvn
COPY mvnw pom.xml ./
COPY src src
# The cache mount keeps Maven and the dependencies between builds.
# Tests need Docker (Testcontainers), so they run in CI and not here.
RUN --mount=type=cache,target=/root/.m2 ./mvnw --batch-mode package -DskipTests

# Stage 2: run it with only a Java runtime, as a user without privileges.
FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system app
COPY --from=build /app/target/restaurant-booking-api-*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
