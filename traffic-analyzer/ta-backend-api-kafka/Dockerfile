FROM eclipse-temurin:25-jdk AS build

WORKDIR /workspace

COPY gradlew gradlew
COPY gradle gradle
COPY build-plugin build-plugin
COPY traffic-analyzer traffic-analyzer

WORKDIR /workspace/traffic-analyzer

RUN chmod +x /workspace/gradlew \
    && /workspace/gradlew :ta-backend-api-kafka:bootJar --no-daemon \
    && find /workspace/traffic-analyzer/ta-backend-api-kafka/build/libs \
        -name '*.jar' ! -name '*-plain.jar' -exec cp {} /workspace/app.jar \;

FROM eclipse-temurin:25-jre

WORKDIR /app

COPY --from=build /workspace/app.jar /app/app.jar

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
