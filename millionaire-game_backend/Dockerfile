FROM eclipse-temurin:17-jdk AS build
WORKDIR /app
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
COPY src/ src/
RUN bash mvnw --batch-mode --no-transfer-progress -DskipTests package \
    && cp target/millionaire-game_backend-*.jar /app/server.jar

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/server.jar /app/server.jar
ENV SERVER_PORT=8083 SERVER_ADDRESS=:: SPRING_JPA_SHOW_SQL=false
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "/app/server.jar"]
