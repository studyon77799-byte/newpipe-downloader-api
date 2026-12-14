
# Build stage
FROM gradle:8.14-jdk17 AS build

WORKDIR /app

COPY . .

RUN gradle clean bootJar --no-daemon

# Runtime stage
FROM eclipse-temurin:17-jre

RUN apt-get update && \
    apt-get install -y ffmpeg && \
    rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
