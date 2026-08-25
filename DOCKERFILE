# Etapa de compilación (usando Java 26)
FROM eclipse-temurin:26-jdk-jammy AS build
WORKDIR /app
COPY . .

# Dar permisos de ejecución al mvnw
RUN chmod +x mvnw

# Compilar el proyecto
RUN ./mvnw clean package -DskipTests

# Etapa de ejecución (usando Java 26)
FROM eclipse-temurin:26-jre-jammy
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]