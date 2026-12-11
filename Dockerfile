# Etapa 1: compilación con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /build

COPY pom.xml .
RUN mvn dependency:go-offline -B

COPY src ./src
RUN mvn package -DskipTests -B

# Etapa 2: imagen final liviana solo con JRE 21 (Alpine < 300 MB)
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

ENV APP_ENV=production

RUN addgroup -S plumbus && adduser -S -G plumbus plumbus

COPY --from=builder --chown=plumbus:plumbus /build/target/*.jar app.jar

USER plumbus

EXPOSE 3001

ENTRYPOINT ["java", "-jar", "app.jar"]
