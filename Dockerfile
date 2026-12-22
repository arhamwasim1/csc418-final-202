# Java 17 runtime only; the JAR is built by Maven before "docker build"
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/shopcalc.jar app.jar
# run as a non-root user
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
