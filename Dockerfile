# Multi-stage Dockerfile for the Backend (Spring Boot + Gradle)
# Stage 1: build the application with Gradle
# Use JDK 21 to satisfy Gradle toolchain (project requests Java 21)
FROM gradle:8.5-jdk21 AS builder

WORKDIR /home/gradle/project
# Copy all project files and use gradle to build the bootJar
COPY --chown=gradle:gradle . .
# Build without running tests for faster image builds (adjust if you want tests run)
RUN gradle bootJar --no-daemon -x test

# Stage 2: runtime image
FROM eclipse-temurin:21-jre

WORKDIR /app
# Copy the built jar from the builder stage
COPY --from=builder /home/gradle/project/build/libs/*.jar app.jar

# Expose the port the app runs on (default in this project: 8081)
EXPOSE 8081

# Minimal JVM tuning and profile (override JAVA_OPTS when running if needed)
ENV JAVA_OPTS="-Xms256m -Xmx512m"

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
