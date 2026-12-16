# syntax=docker/dockerfile:1
FROM eclipse-temurin:25-jdk AS build
WORKDIR /workspace
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN ./mvnw -B -q dependency:go-offline
COPY src/ src/
RUN ./mvnw -B -q -DskipTests package

FROM eclipse-temurin:25-jre
WORKDIR /app
RUN groupadd --system --gid 1001 pos && useradd --system --uid 1001 --gid pos pos
COPY --from=build /workspace/target/*.jar app.jar
USER pos
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
