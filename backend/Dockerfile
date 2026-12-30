FROM maven:3.9.12-eclipse-temurin-25 AS build
ARG MODULE
WORKDIR /app
COPY pom.xml ./
COPY acc-bff-service ./acc-bff-service
COPY acc-auth-service ./acc-auth-service
COPY acc-data-adapter-service ./acc-data-adapter-service
COPY acc-dashboard-service ./acc-dashboard-service
COPY acc-deal-service ./acc-deal-service
COPY acc-organization-service ./acc-organization-service
RUN mvn -pl ${MODULE} -am package -DskipTests

FROM eclipse-temurin:25-jre
ARG MODULE
WORKDIR /app
COPY --from=build /app/${MODULE}/target/*.jar app.jar
ENTRYPOINT ["java","-jar","app.jar"]
