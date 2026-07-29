# ==========================================
# Stage 1: Build Stage
# ==========================================
FROM eclipse-temurin:25-jdk AS builder
WORKDIR /app

# Install Maven
RUN apt-get update && apt-get install -y maven && rm -rf /var/lib/apt/lists/*

# Copy pom.xml and cache dependencies (speed up subsequent builds)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build package
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Runtime Stage
# ==========================================
FROM eclipse-temurin:25-jre
WORKDIR /app

# Create a non-root group and user for security compliance
RUN groupadd -r spring && useradd -r -g spring spring
USER spring:spring

# Copy built jar file from the builder stage
COPY --from=builder /app/target/*.jar app.jar

# Application port
EXPOSE 8080

# Execute Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
