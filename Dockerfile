FROM eclipse-temurin:26-jdk-jammy AS build
WORKDIR /app

# Cachear dependencias mientras no cambie pom.xml.
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw
RUN ./mvnw -B -ntp dependency:go-offline

COPY src/ src/
RUN ./mvnw -B -ntp package -DskipTests \
    && cp target/web-0.0.1-SNAPSHOT.jar /app/app.jar

FROM eclipse-temurin:26-jre-jammy
WORKDIR /app

RUN groupadd --system app && useradd --system --gid app --home-dir /app app \
    && chown app:app /app

COPY --from=build --chown=app:app /app/app.jar ./app.jar

# Render proporciona PORT; Spring ya lo lee desde application.properties.
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=65.0 -XX:+ExitOnOutOfMemoryError -Djava.awt.headless=true" \
    SERVER_ADDRESS=0.0.0.0 \
    SERVER_FORWARD_HEADERS_STRATEGY=framework \
    COOKIE_SECURE=true

USER app
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
