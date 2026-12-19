# jar built by: ./mvnw clean package -DskipTests
# here it runs that jar when i ll call this docker file from docker compose file rootdir/infra/compose
FROM eclipse-temurin:25-jre

WORKDIR /app
COPY target/payment-*.jar app.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
