FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

COPY .mvn ./.mvn
COPY mvnw pom.xml ./
COPY src ./src

RUN chmod +x mvnw

RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN apk add --no-cache wget

COPY --from=builder /app/target/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]