# Build stage
FROM maven:3.9.8-eclipse-temurin-17 AS build
WORKDIR /app

COPY ["Bidding System 2.0/backend/pom.xml", "backend/pom.xml"]
COPY ["Bidding System 2.0/backend/src", "backend/src"]

RUN mvn -f backend/pom.xml -DskipTests -B package

# Run stage
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

COPY --from=build /app/backend/target/clearbid.jar /app/app.jar

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java -jar /app/app.jar"]
