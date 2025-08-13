FROM eclipse-temurin:22-jdk

WORKDIR /app

COPY rockeseat_course/target/rockeseat_course-0.0.1-SNAPSHOT.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
