FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY . .
ARG SERVICE
RUN mvn -B -pl ${SERVICE} -am package -DskipTests
RUN cp ${SERVICE}/target/${SERVICE}-1.0.0.jar /app/service.jar
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/service.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
