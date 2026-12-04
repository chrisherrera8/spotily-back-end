FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B -Dmaven.test.skip=true package

FROM eclipse-temurin:25-jre
COPY --from=build /app/target/lyricsScraper-1.0-SNAPSHOT.jar /app.jar
USER 10001:10001
CMD ["java", "-jar", "/app.jar"]
