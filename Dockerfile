# 1) Compila la API e incluye el frontend dentro del mismo .jar
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY techlab-ecommerce/pom.xml .
COPY techlab-ecommerce/src ./src
COPY techlab-frontend/index.html ./src/main/resources/static/
COPY techlab-frontend/css ./src/main/resources/static/css
COPY techlab-frontend/js ./src/main/resources/static/js
RUN mvn -q -DskipTests package

# 2) Imagen final: solo Java y el .jar
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/ecommerce-api-1.0.0.jar app.jar
ENV SPRING_PROFILES_ACTIVE=demo
# Limites para entrar en los 512 MB del plan gratuito y arrancar mas rapido
CMD ["java", "-Xmx256m", "-Xss512k", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-jar", "app.jar"]
