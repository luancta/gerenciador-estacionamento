FROM eclipse-temurin:21-jre
ENV TZ=America/Sao_Paulo
WORKDIR /app

COPY build/libs/*.jar app.jar

EXPOSE 3003
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
