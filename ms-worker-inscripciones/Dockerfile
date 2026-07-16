# Imagen base con Java 21 (JDK ligera)
FROM eclipse-temurin:21-jre-alpine

# Directorio de trabajo dentro del contenedor
WORKDIR /app

# Punto de montaje para el Wallet de Oracle y para el EFS
VOLUME /app/wallet
VOLUME /app/efs

# Copiar el archivo JAR compilado por el Pipeline
COPY target/*.jar app.jar

# Expone el puerto del Worker (Consumidor)
EXPOSE 8081

# Comando de ejecución
ENTRYPOINT ["java", "-jar", "app.jar"]
