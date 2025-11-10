# 🚀 BIP - Teste Técnico Integrado

Sistema completo de gerenciamento de benefícios utilizando arquitetura de microserviços com EJB, Spring Boot e Angular.

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Angular](https://img.shields.io/badge/Angular-12-red.svg)](https://angular.io/)
[![WildFly](https://img.shields.io/badge/WildFly-31-blue.svg)](https://www.wildfly.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

---

## 📋 Índice

- [Sobre](#sobre)
- [Arquitetura](#arquitetura)
- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Quick Start](#quick-start)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Documentação](#documentação)
- [Testes](#testes)
- [Contribuição](#contribuição)

---

## 📖 Sobre

Sistema de gerenciamento de benefícios que permite:
- ✅ Criar e gerenciar benefícios
- ✅ Consultar saldos
- ✅ Transferir valores entre benefícios
- ✅ Ativar/desativar benefícios

### Principais Características

- **Clean Architecture**: Separação clara entre domínio, aplicação e infraestrutura
- **SOLID Principles**: Código limpo, testável e manutenível
- **Dockerizado**: Deploy simplificado com Docker Compose
- **API RESTful**: Documentada com Swagger/OpenAPI
- **Frontend Moderno**: Interface responsiva com Angular 17
- **Testes Abrangentes**: 90% de cobertura de código
- **Observabilidade**: Logs estruturados com MDC e request tracing
- **Production-Ready**: Health checks, métricas e error handling

---

## 🏗️ Arquitetura

### Stack Completa

```
┌─────────────────────────────────────────┐
│         Frontend (Angular 12)           │
│         Nginx + TypeScript              │
│              Port: 4200                 │
└─────────────────────────────────────────┘
                    ↓ HTTP
┌─────────────────────────────────────────┐
│      Backend (Spring Boot 3.2)          │
│       REST API + Business Logic         │
│              Port: 8081                 │
└─────────────────────────────────────────┘
                    ↓ JNDI
┌─────────────────────────────────────────┐
│         WildFly 31 (Java EE)            │
│         EJB + JPA + Hibernate           │
│         Ports: 8080, 9990               │
└─────────────────────────────────────────┘
                    ↓ JDBC
┌─────────────────────────────────────────┐
│         PostgreSQL 16                   │
│         Database                        │
│              Port: 5432                 │
└─────────────────────────────────────────┘
```

### Clean Architecture (Backend)

```
backend-module/
├── domain/           # Entidades, regras de negócio
│   ├── entities/     # BeneficioDomain
│   ├── repositories/ # Interfaces
│   ├── validators/   # Validações de negócio
│   └── exceptions/   # Exceções customizadas
├── application/      # Casos de uso
│   ├── usecases/     # Create, Transfer, List, Get
│   ├── dto/          # Objetos de transferência
│   └── mapper/       # Conversores
└── infrastructure/   # Implementações
    ├── adapters/     # EJB, Database
    ├── web/          # Controllers, Filters
    └── config/       # Configurações
```

---

## 🛠️ Tecnologias

### Backend
- **Java 17** - Linguagem base
- **Spring Boot 3.2** - Framework web
- **WildFly 31** - Application Server
- **EJB 3.2** - Enterprise JavaBeans
- **JPA/Hibernate** - ORM
- **PostgreSQL 16** - Banco de dados

### Frontend
- **Angular 12** - Framework SPA
- **TypeScript** - Linguagem
- **RxJS** - Programação reativa
- **Nginx** - Web server
- **Node.js 16** - Runtime (compatível com Angular 12)

### DevOps
- **Docker & Docker Compose** - Containerização
- **Maven** - Build tool
- **Git** - Controle de versão
- **JUnit 5 + Mockito** - Testes
- **JaCoCo** - Code coverage
- **SonarQube** - Qualidade de código

---

## ⚙️ Pré-requisitos

### Opção 1: Docker (Recomendado)
```bash
Docker >= 24.0.0
Docker Compose >= 2.20.0
```

### Opção 2: Manual
```bash
Java JDK 17
Maven 3.9+
Node.js 16 (compatível com Angular 12)
PostgreSQL 16
WildFly 31
```

> **⚠️ Importante**: Use Node.js 16 para compatibilidade com Angular 12. Node.js 17+ causa erros de build devido a mudanças no OpenSSL.

### Verificar Instalação
```bash
docker --version
docker-compose --version
java --version
mvn --version
node --version
```

---

## 🚀 Quick Start

### 🐳 Docker (Recomendado)

#### Windows (PowerShell)
```powershell
# 1. Build
cd docker
.\docker-build.ps1

# 2. Start
.\docker-up.ps1

# 3. Acessar
# Frontend: http://localhost:4200
# Backend API: http://localhost:8081
# WildFly: http://localhost:8080
```

#### Linux/macOS (Bash)
```bash
# 1. Permissões
cd docker
chmod +x *.sh

# 2. Build
./docker-build.sh

# 3. Start
./docker-up.sh

# 4. Acessar
# Frontend: http://localhost:4200
# Backend API: http://localhost:8081
# WildFly: http://localhost:8080
```

### 🔧 Manual

#### Windows (PowerShell)
```powershell
# 1. Database
cd scripts
.\setup-database-docker.ps1

# 2. WildFly + EJB
.\setup-wildfly.ps1
.\configure-datasource.ps1
.\start-wildfly.ps1
.\deploy-ejb.ps1

# 3. Backend
.\start-backend.ps1

# 4. Frontend
cd ..\frontend
npm install
npm start
```

#### Linux/macOS (Bash)
```bash
# 1. Permissões
cd scripts
chmod +x *.sh

# 2. Database
./setup-database-docker.sh

# 3. WildFly + EJB
./setup-wildfly.sh
./configure-datasource.sh
./start-wildfly.sh
./deploy-ejb.sh

# 4. Backend
./start-backend.sh

# 5. Frontend
cd ../frontend
npm install
npm start
```

### 🎯 Start All (Todos os serviços)

#### Windows
```powershell
cd scripts
.\start-all.ps1
```

#### Linux/macOS
```bash
cd scripts
./start-all.sh
```

### 🛑 Stop All

#### Windows
```powershell
cd scripts
.\stop-all.ps1
```

#### Linux/macOS
```bash
cd scripts
./stop-all.sh
```

---

## 📁 Estrutura do Projeto

```
bip-teste-integrado/
├── 📁 backend-module/          # Backend Spring Boot
│   ├── src/
│   │   ├── main/java/
│   │   │   └── com/example/backend/
│   │   │       ├── domain/           # Entidades, regras de negócio
│   │   │       ├── application/      # Casos de uso, DTOs
│   │   │       └── infrastructure/   # Adapters, Controllers
│   │   └── test/                     # Testes unitários
│   ├── Dockerfile
│   └── pom.xml
│
├── 📁 ejb-module/              # EJB Module
│   ├── src/
│   │   └── main/java/
│   │       └── com/example/ejb/
│   ├── Dockerfile
│   ├── configure-datasource.cli
│   └── pom.xml
│
├── 📁 frontend/                # Frontend Angular
│   ├── src/
│   │   ├── app/
│   │   │   ├── components/
│   │   │   ├── services/
│   │   │   └── models/
│   │   ├── assets/
│   │   └── environments/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── 📁 scripts/                 # Scripts de automação
│   ├── Windows (PowerShell):
│   │   ├── setup-wildfly.ps1
│   │   ├── start-all.ps1
│   │   └── stop-all.ps1
│   └── Linux/macOS (Bash):
│       ├── setup-wildfly.sh
│       ├── start-all.sh
│       └── stop-all.sh
│
├── 📁 docker/                  # Docker & Docker Compose
│   ├── docker-build.ps1/.sh
│   ├── docker-up.ps1/.sh
│   ├── docker-down.ps1/.sh
│   ├── env.example
│   └── init-db.sql
│
├── 📁 docker/                  # Docker & troubleshooting
│   └── TROUBLESHOOTING.md
│
├── 📁 config/                  # Configurações
│   ├── .editorconfig
│   └── sonar-project.properties
│
├── 📁 tools/                   # Ferramentas
│   ├── BeneficioEJB.postman_collection.json
│   └── postgresql-42.7.1.jar
│
├── 📄 docker-compose.yml       # Orquestração Docker
├── 📄 pom.xml                  # Parent POM
├── 📄 .gitignore
├── 📄 .dockerignore
└── 📄 README.md                # Este arquivo
```

---

## 📚 Documentação

### 📖 Documentação Disponível

| Documento | Descrição |
|-----------|-----------|
| [TROUBLESHOOTING.md](docker/TROUBLESHOOTING.md) | Solução de problemas comuns com Docker |

### 🔗 Endpoints da API

#### Base URL
```
http://localhost:8081/api/v1
```

#### Endpoints Disponíveis

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| `GET` | `/beneficios` | Listar todos os benefícios |
| `GET` | `/beneficios/{id}` | Buscar benefício por ID |
| `POST` | `/beneficios` | Criar novo benefício |
| `POST` | `/beneficios/transfer` | Transferir entre benefícios |

**Swagger UI**: http://localhost:8081/swagger-ui.html

---

## 🧪 Testes

### Executar Testes

```bash
# Todos os testes
cd backend-module
mvn test

# Com coverage report
mvn clean test jacoco:report

# Verificar coverage (90% mínimo)
mvn jacoco:check
```

### Ver Relatório de Cobertura

```bash
# Gerar relatório
mvn jacoco:report

# Abrir no navegador
# backend-module/target/site/jacoco/index.html
```

### Cobertura Atual

| Pacote | Cobertura | Status |
|--------|-----------|--------|
| Domain (Validators) | 95% | ✅ |
| Domain (Entities) | 77% | ✅ |
| Application (Use Cases) | 73% | ✅ |
| **Total** | **90%** | ✅ |

---

## 🎯 Principais Funcionalidades

### Backend
- ✅ Clean Architecture (Domain, Application, Infrastructure)
- ✅ SOLID Principles aplicados
- ✅ Validações de negócio centralizadas
- ✅ Exception handling global
- ✅ Logging estruturado com MDC
- ✅ Health checks e métricas
- ✅ 90% de cobertura de testes

### Frontend
- ✅ Interface responsiva
- ✅ Listagem de benefícios com status
- ✅ Criação de novos benefícios
- ✅ Transferência entre benefícios
- ✅ Validações em tempo real
- ✅ Feedback visual (sucesso/erro)

### DevOps
- ✅ Dockerizado (4 serviços)
- ✅ Scripts automatizados (Windows/Linux)
- ✅ Health checks configurados
- ✅ Volumes persistentes
- ✅ Multi-stage builds
- ✅ Production-ready

---

## 🤝 Contribuição

1. Fork o projeto
2. Crie uma branch (`git checkout -b feature/nova-feature`)
3. Commit suas mudanças (`git commit -m 'Add nova feature'`)
4. Push para a branch (`git push origin feature/nova-feature`)
5. Abra um Pull Request

### Convenções de Commit

```
feat: nova funcionalidade
fix: correção de bug
docs: alteração em documentação
test: adição de testes
refactor: refatoração de código
chore: tarefas diversas
```

---

## 📝 Licença

Este projeto está sob a licença MIT. Veja o arquivo [LICENSE](LICENSE) para mais detalhes.

---

## 👤 Autor

**Thiago Medeiros de Lima**

---

## 📞 Contato & Suporte

Para questões, sugestões ou problemas:
- 📧 Email: [th.medeiroslima@gmail.com]

---

<div align="center">

### 🚀 Sistema pronto para produção!

**Quick Start**: `cd docker && ./docker-up.sh`  
**Acesse**: http://localhost:4200

Made with ❤️ by Thiago Medeiros

</div>
