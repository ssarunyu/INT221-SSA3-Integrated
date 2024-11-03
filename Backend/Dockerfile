# Use an official Maven image to build the app
FROM maven:3.8.4-openjdk-17 as builder
# Set working directory in the container
WORKDIR /app
# Copy only the pom.xml to cache dependencies
COPY pom.xml .
# Download dependencies; this will be cached if the pom.xml has not changed
RUN mvn dependency:go-offline -B
# Copy the source code into the container
COPY src ./src
# Package the application
RUN mvn clean package -DskipTests

# Use a smaller base image for the final stage
FROM openjdk:17-jdk-slim
# Set working directory in the container
WORKDIR /app
# Copy the JAR file from the builder stage
COPY --from=builder /app/target/*.jar app.jar
# Run the JAR file
CMD ["java", "-jar", "app.jar"]
