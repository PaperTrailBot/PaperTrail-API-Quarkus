FROM maven:3.9.11-eclipse-temurin-25 AS build
WORKDIR /jvm-build

# Copy POM and source files
COPY pom.xml .
COPY src ./src

RUN mvn -B -e -DskipTests clean package

# Stage 2: Create the final Docker image using IBM Semeru Runtime
FROM ibm-semeru-runtimes:open-25-jre-noble AS runtime
WORKDIR /app

# Copy the build files from the target folder in the build stage
COPY --from=build /jvm-build/target/quarkus-app /app/quarkus-app
USER 10001

ENTRYPOINT ["java", "-jar", "/app/quarkus-app/quarkus-run.jar"]