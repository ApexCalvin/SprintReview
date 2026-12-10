# Build container: compiles and packages the Spring Boot app with Maven and Java 21.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
RUN mvn -q -DskipTests dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

# Runtime container: contains only Java 21 and the packaged app, not Maven/source code.
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/journal-api-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
