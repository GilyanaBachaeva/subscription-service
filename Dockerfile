# Этап сборки
FROM eclipse-temurin:17 AS builder
WORKDIR /app
COPY . .
RUN ./gradlew clean bootJar

# Этап запуска
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=builder /app/build/libs/*.jar app.jar
EXPOSE 8085
ENTRYPOINT ["java", "-jar", "app.jar"]