# Step 1: Use an official Java 17 environment as the foundation
FROM eclipse-temurin:17-jdk-jammy

# Step 2: Create a working directory inside the container
WORKDIR /app

# Step 3: Copy the JAR file we just built into the container
COPY target/fruit-0.0.1-SNAPSHOT.jar app.jar

# Step 4: Expose port 8080 so the outside world can talk to it
EXPOSE 8080

# Step 5: Tell Docker what command to run when the container starts
ENTRYPOINT ["java", "-jar", "app.jar"]