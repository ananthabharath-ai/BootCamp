# ==============================
# Stage 1: Build
# ==============================
FROM maven:3.9.3-eclipse-temurin-17 AS builder
WORKDIR /app

# Copy pom.xml and download dependencies
COPY pom.xml .
RUN mvn dependency:go-offline

# Copy source code
COPY src src

# Build the jar
RUN mvn clean package -DskipTests

# ==============================
# Stage 2: Runtime
# ==============================
FROM eclipse-temurin:17-jdk
WORKDIR /app

# Copy the jar from builder stage
COPY --from=builder /app/target/*.jar app.jar

# Expose Spring Boot port
EXPOSE 8085

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]