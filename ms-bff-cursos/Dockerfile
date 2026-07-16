# Imagen base con Java 21 (JDK ligera)
FROM eclipse-temurin:21-jre-alpine

# Directorio de trabajo dentro del contenedor
WORKDIR /app

# Punto de montaje para el Wallet de Oracle
VOLUME /app/wallet

# Copiar el archivo JAR compilado por el Pipeline
COPY target/*.jar app.jar

# Expone el puerto del BFF (Productor)
EXPOSE 8080

# Comando de ejecución
ENTRYPOINT ["java", "-jar", "app.jar"]
