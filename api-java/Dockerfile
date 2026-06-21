FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

WORKDIR /app

COPY pom.xml .
RUN mvn dependency:go-offline

COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=builder /app/target/api-java-1.0-SNAPSHOT.jar ./api.jar

ENV JAVA_OPTS="-Xms256m -Xmx256m -XX:+UseG1GC"

EXPOSE 8080

HEALTHCHECK --interval=10s --timeout=3s --start-period=20s --retries=5 \
  CMD wget -qO- http://localhost:8080/health || exit 1

CMD ["sh", "-c", "java ${JAVA_OPTS} -jar api.jar"]
