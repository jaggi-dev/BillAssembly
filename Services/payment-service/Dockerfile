
# 1 -> build the application from latest source code
FROM eclipse-temurin:25-jdk AS build
WORKDIR /app
# copy project
COPY . .

# Compile and create the executable JAR
# cache mount put previous .m2 so not again download dependency -> fast
RUN --mount=type=cache,target=/root/.m2 sh ./mvnw clean package -DskipTests

# 2 -> run app in container now
FROM eclipse-temurin:25-jre
WORKDIR /app

# from jar from build stage
COPY --from=build /app/target/payment-*.jar app.jar

EXPOSE 8082

# start jar
ENTRYPOINT ["java", "-jar", "app.jar"]
