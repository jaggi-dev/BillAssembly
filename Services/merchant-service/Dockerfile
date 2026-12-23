FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
COPY . .

RUN --mount=type=cache,target=/root/.m2 sh ./mvnw clean package -DskipTests

FROM eclipse-temurin:25-jre
WORKDIR /app

COPY --from=build /app/target/merchant-*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
