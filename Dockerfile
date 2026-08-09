# 1. Base image with Alpine for a small footprint
FROM eclipse-temurin:17-jdk-alpine

# 2. Set the working directory
WORKDIR /app

# 3. Copy the Maven wrapper and project object model
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .

# 4. Resolve dependencies offline (improves cache and build times)
RUN ./mvnw dependency:go-offline -B

# 5. Copy the source code
COPY src ./src

# 6. Build the application, skipping tests to speed up the build
RUN ./mvnw clean package -DskipTests

# 7. Expose the port the app runs on
EXPOSE 8080

# 8. Run the generated jar file
CMD ["java", "-jar", "target/portfolio-0.0.1-SNAPSHOT.jar"]
