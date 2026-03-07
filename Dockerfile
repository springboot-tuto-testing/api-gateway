FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /app
COPY api-gateway/ api-gateway/
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
RUN apk add --no-cache maven && \
    mvn -pl api-gateway package -DskipTests -q -am

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /app/api-gateway/target/*.jar app.jar
ENV JAVA_OPTS="-Xmx192m -Xms96m"
EXPOSE 3000
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
