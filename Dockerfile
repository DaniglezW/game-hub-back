FROM maven:3.9.4-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jdk-alpine

COPY --from=build /app/target/game-hub-back-0.0.1-SNAPSHOT.jar /app/app.jar

ENV PORT=8082
EXPOSE 8082

ENTRYPOINT ["java", "-jar", "/app/app.jar"]