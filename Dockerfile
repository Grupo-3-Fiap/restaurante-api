# ==============================================================================
# Etapa 1 (build): compila o projeto e empacota o JAR executável com Maven + JDK 21
# ==============================================================================
FROM maven:3.9-eclipse-temurin-21 AS build

WORKDIR /app

# Copia apenas o pom.xml primeiro para reaproveitar o cache de dependências do Docker
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia o código-fonte e gera o artefato executável
COPY src ./src
RUN mvn clean package -DskipTests -B

# ==============================================================================
# Etapa 2 (runtime): imagem enxuta somente com JRE 21 e usuário não-root
# ==============================================================================
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

COPY --from=build --chown=appuser:appgroup /app/target/*.jar app.jar

USER appuser

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
