FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/cloud-backend-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]