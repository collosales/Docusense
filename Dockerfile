FROM eclipse-temurin:21-jdk-jammy AS build

WORKDIR /app

# Copy Gradle build files
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .
COPY src src

# Generate SSL certificate during build (no need to install anything locally)
RUN keytool -genkeypair -alias docusense -keyalg RSA -keysize 2048 \
    -storetype PKCS12 -keystore keystore.p12 -validity 3650 \
    -storepass password -keypass password \
    -dname "CN=localhost, OU=IT, O=DocuSense, L=City, S=State, C=Country"

# Make gradlew executable and build the application
RUN chmod +x gradlew
RUN ./gradlew build --no-daemon

# Deployment stage
FROM eclipse-temurin:21-jre-jammy

WORKDIR /app

# Copy the built artifact and keystore from the build stage
COPY --from=build /app/build/libs/*.jar app.jar
COPY --from=build /app/keystore.p12 keystore.p12


# Expose port
EXPOSE 8080

# Install curl for healthcheck
RUN apt-get update && apt-get install -y curl && rm -rf /var/lib/apt/lists/*

# Create healthcheck
HEALTHCHECK --interval=30s --timeout=30s --start-period=60s --retries=3 \
  CMD curl -k -f https://localhost:8443/actuator/health || exit 1

# Set entrypoint
ENTRYPOINT ["java", "-jar", "app.jar"]