# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

# Copiar pom files (para cache de dependências)
COPY pom.xml .
COPY ejb-module/pom.xml ejb-module/
COPY backend-module/pom.xml backend-module/

# Download dependencies (layer cacheável)
RUN mvn dependency:go-offline -B -pl backend-module -am || true

# Copiar código fonte
COPY ejb-module/src ejb-module/src
COPY backend-module/src backend-module/src

# Stage 2: Test (deve passar antes de continuar)
FROM build AS test

WORKDIR /app

# Executar testes do backend-module
# Se algum teste falhar, o build para aqui
RUN mvn test -pl backend-module -am

# Stage 3: Package (só executa se os testes passarem)
FROM build AS package

WORKDIR /app

# Build do projeto (os testes já rodaram no stage anterior)
RUN mvn clean package -DskipTests -pl backend-module -am

# Stage 4: Runtime
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

# Criar usuário não-root
RUN addgroup -g 1001 spring && adduser -D -u 1001 -G spring spring

# Copiar JAR do package (só existe se os testes passaram)
COPY --from=package --chown=spring:spring /app/backend-module/target/backend-module.jar app.jar

USER spring

# Expor porta
EXPOSE 8081

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
    CMD wget --no-verbose --tries=1 --spider http://localhost:8081/actuator/health || exit 1

# Variáveis de ambiente padrão
ENV JAVA_OPTS="-Xmx512m -Xms256m" \
    SPRING_PROFILES_ACTIVE=docker

# Comando de inicialização
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]

