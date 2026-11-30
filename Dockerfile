# Stage 1: Build with Maven
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /usr/app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Stage 2: Run the application
FROM amazoncorretto:17.0.7-alpine
WORKDIR /usr/app
EXPOSE 8080
ENV SPRING_PROFILES_ACTIVE=docker

COPY --from=build /usr/app/target/ecommerce-*.jar ./ecommerce.jar

# Create the uploads directory
RUN mkdir -p /usr/app/uploads

# Run the jar file
CMD ["java", "-jar", "./ecommerce.jar"]
