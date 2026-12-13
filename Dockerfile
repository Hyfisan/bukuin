# Build stage
FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /app

COPY pom.xml ./
COPY src ./src

RUN mvn -B package -DskipTests && mv target/*.jar /app/app.jar

# Runtime stage
FROM eclipse-temurin:27-jre
WORKDIR /app

COPY --from=build /app/app.jar /app/app.jar

ENV JAVA_OPTS="-XX:MaxRAMPercentage=70.0"
EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
