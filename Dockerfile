FROM eclipse-temurin:25-jdk-alpine AS builder
WORKDIR /workspace

COPY gradlew settings.gradle.kts ./
COPY gradle ./gradle
COPY app/build.gradle.kts ./app/

RUN chmod +x gradlew && ./gradlew dependencies --no-daemon

COPY app/src ./app/src
RUN ./gradlew shadowJar --no-daemon

FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

COPY --from=builder /workspace/app/build/libs/app-all.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-XX:+UseZGC", "-Xmx512m", "-jar", "app.jar"]
