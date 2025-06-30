FROM mcr.microsoft.com/openjdk/jdk:21-mariner

WORKDIR /app
# 쿠버네티스 적용 시 삭제 ------
COPY src/main/resources/application.yaml /app/application.yaml
# ------------------------
COPY build/libs/backend-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.location=classpath:/application.yaml,/app/application.yaml"]
