FROM maven:3.9.9-eclipse-temurin-21-alpine AS build
WORKDIR /workspace
COPY academic-service/pom.xml ./pom.xml
COPY academic-service/src ./src
RUN mvn -B -ntp -DskipTests package

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /workspace/target/academic-service-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8081
USER 10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
