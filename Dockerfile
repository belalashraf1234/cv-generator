# Use OpenJDK 19 as the base image (was OpenJDK 17)
FROM openjdk:19

# Set the working directory inside the container
WORKDIR /app

# Copy the built JAR file from the target directory
COPY target/*.jar app.jar

# Command to run the Spring Boot application
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
