FROM mcr.microsoft.com/openjdk/jdk:21-mariner

WORKDIR /springdir

COPY src/main/resources/application.yaml /springdir/application.yaml

COPY build/libs/backend-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar", "--spring.config.location=classpath:/application.yaml,/springdir/application.yaml"]