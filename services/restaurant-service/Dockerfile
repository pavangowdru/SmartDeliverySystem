# Multi-stage build for Restaurant Service
FROM openjdk:17-jdk-slim as build
WORKDIR /app
COPY services/restaurant-service/pom.xml ./pom.xml
COPY services/restaurant-service/src ./src
COPY pom.xml ./parent-pom.xml
RUN apt-get update && apt-get install -y maven
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]