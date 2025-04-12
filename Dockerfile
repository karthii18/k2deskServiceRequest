FROM amazoncorretto:17-alpine

WORKDIR /app

# Copy the JAR file
COPY target/*.jar app.jar

# Expose the application port
EXPOSE 8761

# Set the startup command
ENTRYPOINT ["java", "-jar", "/app/app.jar"]