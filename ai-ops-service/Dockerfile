FROM eclipse-temurin:21-jdk-alpine as builder
WORKDIR /app
COPY . .
RUN apk add --no-cache maven && \
    mvn clean package -DskipTests -f /app/pom.xml

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/ai-ops-service/target/ai-ops-service-*.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]
