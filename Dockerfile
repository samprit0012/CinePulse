FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY web ./web
RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/cinepulse-ott-1.0.0.jar /app/cinepulse.jar
EXPOSE 10000
ENTRYPOINT ["java", "-jar", "/app/cinepulse.jar"]
