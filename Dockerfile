FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/customerhub-portal-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java","-jar","/app/app.jar"]
