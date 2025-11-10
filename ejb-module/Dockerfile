# Stage 1: Build
FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY ejb-module ./ejb-module
COPY backend-module/pom.xml ./backend-module/

# Download dependencies
RUN mvn dependency:go-offline -B -pl ejb-module -am || true

# Stage 2: Test (deve passar antes de continuar)
FROM build AS test

WORKDIR /app

# Executar testes do ejb-module
# Se algum teste falhar, o build para aqui
RUN mvn test -pl ejb-module -am

# Stage 3: Package (só executa se os testes passarem)
FROM build AS package

WORKDIR /app

# Build do projeto (os testes já rodaram no stage anterior)
RUN mvn clean package -pl ejb-module -am -DskipTests

# Stage 4: WildFly Runtime
FROM quay.io/wildfly/wildfly:31.0.0.Final-jdk17

# Criar usuário para autenticação de aplicação (não management)
RUN /opt/jboss/wildfly/bin/add-user.sh -a -u admin -p admin123 --silent

# Criar estrutura de módulo para o driver PostgreSQL
RUN mkdir -p /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main

# Copiar driver PostgreSQL para o módulo
COPY --chown=jboss:jboss ejb-module/postgresql-42.7.1.jar /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/

# Criar module.xml para o driver PostgreSQL
RUN echo '<?xml version="1.0" encoding="UTF-8"?>' > /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '<module xmlns="urn:jboss:module:1.9" name="org.postgresql">' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '    <resources>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '        <resource-root path="postgresql-42.7.1.jar"/>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '    </resources>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '    <dependencies>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '        <module name="java.sql"/>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '        <module name="javax.api"/>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '        <module name="javax.transaction.api"/>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '    </dependencies>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    echo '</module>' >> /opt/jboss/wildfly/modules/system/layers/base/org/postgresql/main/module.xml && \
    chown -R jboss:jboss /opt/jboss/wildfly/modules/system/layers/base/org/postgresql

# Copiar script de configuração do datasource
COPY --chown=jboss:jboss ejb-module/configure-datasource.cli /opt/jboss/

# Executar script de configuração do datasource
RUN /opt/jboss/wildfly/bin/jboss-cli.sh --file=/opt/jboss/configure-datasource.cli

# Copiar artefato EJB do package (só existe se os testes passaram)
COPY --from=package --chown=jboss:jboss /app/ejb-module/target/ejb-module.jar /opt/jboss/wildfly/standalone/deployments/

# Criar diretórios necessários com permissões corretas
RUN mkdir -p /opt/jboss/wildfly/standalone/data/content && \
    chown -R jboss:jboss /opt/jboss/wildfly/standalone/data

# Expor portas
EXPOSE 8080 9990

# Comando para iniciar WildFly com binding em todas interfaces
CMD ["/opt/jboss/wildfly/bin/standalone.sh", "-b", "0.0.0.0", "-bmanagement", "0.0.0.0"]

