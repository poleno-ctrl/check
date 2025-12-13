FROM gradle:8.6-jdk21 AS builder
WORKDIR /app
COPY . .
RUN gradle :api-gateway:clean :api-gateway:bootJar


FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/api-gateway/build/libs/api-gateway-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
