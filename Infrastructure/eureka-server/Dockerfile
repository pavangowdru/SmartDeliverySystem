# Multi-stage build for Eureka Server
FROM openjdk:17-jdk-slim as build
WORKDIR /app
COPY Infrastructure/eureka-server/pom.xml ./pom.xml
COPY Infrastructure/eureka-server/src ./src
COPY pom.xml ./parent-pom.xml
RUN apt-get update && apt-get install -y maven
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]