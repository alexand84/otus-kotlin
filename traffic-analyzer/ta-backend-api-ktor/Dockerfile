FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY build-plugin build-plugin
COPY traffic-analyzer traffic-analyzer

WORKDIR /workspace/traffic-analyzer

RUN chmod +x /workspace/gradlew && /workspace/gradlew :ta-backend-api-ktor:installDist --no-daemon

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /workspace/traffic-analyzer/ta-backend-api-ktor/build/install/ta-backend-api-ktor/ /app/

EXPOSE 8080

ENTRYPOINT ["/app/bin/ta-backend-api-ktor"]
