# --- ETAPA 1: CONSTRUCCIÓN (Build) ---
# Usamos una imagen de Maven para compilar el código
FROM maven:3.8.5-openjdk-17 AS build
WORKDIR /app

# Copiamos el archivo de configuración y descargamos dependencias
COPY KatMusic/pom.xml .
RUN mvn dependency:go-offline

# Copiamos el código fuente y compilamos
COPY KatMusic/src ./src
RUN mvn clean package -DskipTests

# --- ETAPA 2: EJECUCIÓN (Run) ---
# Usamos la imagen ligera que te recomendé antes
FROM eclipse-temurin:17-jdk-alpine
VOLUME /tmp

# COPIAMOS el jar DESDE la etapa 1 (build) a la etapa actual
# Fíjate en el "--from=build"
COPY --from=build /app/target/KatMusic-0.0.1-SNAPSHOT.jar app.jar

ENTRYPOINT ["java","-jar","/app.jar"]