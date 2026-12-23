FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /build
COPY mvnw ./
COPY .mvn .mvn
COPY services/api-gateway/pom.xml services/api-gateway/
COPY services/api-gateway/src/main services/api-gateway/src/main
RUN --mount=type=cache,target=/root/.m2 \
    sh mvnw -B -ntp -f services/api-gateway/pom.xml -DskipTests package \
    && mv services/api-gateway/target/*.jar app.jar \
    && java -Djarmode=tools -jar app.jar extract --layers --destination layers

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /build/layers/dependencies/ ./
COPY --from=build /build/layers/spring-boot-loader/ ./
COPY --from=build /build/layers/snapshot-dependencies/ ./
COPY --from=build /build/layers/application/ ./
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60 -XX:+ExitOnOutOfMemoryError"
USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
