FROM gradle:8.6-jdk21 AS builder
WORKDIR /app

COPY . .

RUN gradle :file-storage:bootJar --no-daemon

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
RUN mkdir -p /var/data
RUN chown -R appuser:appgroup /var/data

VOLUME /var/data

USER appuser
COPY --from=builder /app/file-storage/build/libs/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

