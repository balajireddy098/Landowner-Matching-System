FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /build

COPY backend/ .

RUN mvn -B -DskipTests package

FROM eclipse-temurin:21-jre

WORKDIR /app/backend

COPY --from=build /build/target/*.jar app.jar

COPY frontend/ /app/frontend/

EXPOSE 8080

CMD ["java", "-Xmx256m", "-jar", "app.jar"]