FROM maven:3.9-eclipse-temurin-17
WORKDIR /app
COPY . .
RUN mvn clean package -DskipTests
EXPOSE 8083
CMD ["java", "-jar", "target/svc-users-0.0.1-SNAPSHOT.jar"]