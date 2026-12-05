FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY finance-service/pom.xml ./pom.xml
COPY finance-service/src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/target/finance-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
