# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /workspace

# Install Maven
RUN apk add --no-cache maven

# Copy service source and build
COPY . .
RUN mvn package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /workspace/target/*.jar app.jar
ENV JAVA_OPTS="-Xmx192m -Xms96m"
EXPOSE 3000
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
