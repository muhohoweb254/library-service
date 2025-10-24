FROM gradle:8.2-jdk17 AS build
WORKDIR /app

# Copy only dependency-related files first for better caching
COPY build.gradle.kts settings.gradle.kts gradle.properties* /app/
COPY gradle /app/gradle

# Download dependencies in a separate layer (this will be cached)
RUN gradle dependencies --no-daemon --refresh-dependencies

# Copy source code
COPY src /app/src

# Build with parallel execution and caching enabled
RUN gradle build --no-daemon -x test --build-cache --parallel

FROM openjdk:17-jdk-slim
WORKDIR /app

# Copy the built jar
COPY --from=build /app/build/libs/library-0.0.1-SNAPSHOT.jar /app/library.jar

# Create non-root user for security
RUN useradd -r -u 1001 appuser && chown appuser /app/library.jar
USER appuser

EXPOSE 8080

ENV SPRING_PROFILES_ACTIVE=prod

# Use exec form and add JVM optimizations
CMD ["java", \
     "-XX:+UseContainerSupport", \
     "-XX:MaxRAMPercentage=75.0", \
     "-jar", \
     "library.jar"]