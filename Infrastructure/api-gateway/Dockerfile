# Multi-stage build for API Gateway
FROM openjdk:17-jdk-slim as build
WORKDIR /app
COPY Infrastructure/api-gateway/pom.xml ./pom.xml
COPY Infrastructure/api-gateway/src ./src
COPY pom.xml ./parent-pom.xml
RUN apt-get update && apt-get install -y maven
RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]