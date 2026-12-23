# File structure

```text
Freebyzone-core/
├── .github/
│   └── workflows/
│       ├── api-gateway.yml
│       └── auth-service.yml
├── .mvn/
│   └── wrapper/
│       └── maven-wrapper.properties
├── deployment/
│   ├── docker/
│   │   ├── docker-compose.dev.yml
│   │   ├── docker-compose.test.yml
│   │   └── docker-compose.yml
│   ├── helm/
│   │   ├── api-gateway/
│   │   │   ├── templates/
│   │   │   │   ├── configmap.yaml
│   │   │   │   ├── deployment.yaml
│   │   │   │   ├── hpa.yaml
│   │   │   │   └── service.yaml
│   │   │   ├── Chart.yaml
│   │   │   └── values.yaml
│   │   └── auth-service/
│   │       ├── templates/
│   │       │   ├── configmap.yaml
│   │       │   ├── deployment.yaml
│   │       │   ├── hpa.yaml
│   │       │   └── service.yaml
│   │       ├── Chart.yaml
│   │       └── values.yaml
│   └── kubernetes/
│       ├── config/
│       ├── local/
│       │   ├── ingress.yaml
│       │   └── namespace.yaml
│       └── monitoring/
├── docs/
│   ├── api/
│   ├── architecture/
│   │   ├── microservices.md
│   │   ├── request-flow.md
│   │   └── system-architecture.md
│   ├── business-rules/
│   ├── database/
│   ├── deployment/
│   ├── security/
│   ├── file-structure.md
│   └── freebyzone-plan.html
├── frontend/
│   ├── public/
│   ├── src/
│   ├── package.json
│   └── README.md
├── infrastructure/
│   └── terraform/
│       ├── environments/
│       │   ├── development/
│       │   │   ├── main.tf
│       │   │   ├── outputs.tf
│       │   │   ├── terraform.tfvars.example
│       │   │   └── variables.tf
│       │   └── production/
│       │       ├── main.tf
│       │       ├── outputs.tf
│       │       ├── terraform.tfvars.example
│       │       └── variables.tf
│       └── modules/
│           ├── database/
│           ├── kubernetes/
│           ├── networking/
│           ├── security/
│           └── storage/
├── services/
│   ├── api-gateway/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/freebyzone/gateway/
│   │   │   │   │   ├── config/
│   │   │   │   │   │   ├── CorsConfig.java
│   │   │   │   │   │   ├── GatewayConfig.java
│   │   │   │   │   │   └── ServiceUrls.java
│   │   │   │   │   ├── exception/
│   │   │   │   │   │   └── GlobalErrorHandler.java
│   │   │   │   │   ├── filter/
│   │   │   │   │   │   ├── CorrelationIdFilter.java
│   │   │   │   │   │   └── RequestLoggingFilter.java
│   │   │   │   │   ├── security/
│   │   │   │   │   │   ├── JwtAuthenticationFilter.java
│   │   │   │   │   │   └── SecurityConfig.java
│   │   │   │   │   └── ApiGatewayApplication.java
│   │   │   │   └── resources/
│   │   │   │       └── application.yml
│   │   │   └── test/
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   └── auth-service/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/freebyzone/auth/
│       │   │   │   ├── config/
│       │   │   │   ├── controller/
│       │   │   │   ├── dto/
│       │   │   │   ├── entity/
│       │   │   │   ├── exception/
│       │   │   │   ├── repository/
│       │   │   │   ├── security/
│       │   │   │   ├── service/
│       │   │   │   └── AuthApplication.java
│       │   │   └── resources/
│       │   └── test/
│       ├── Dockerfile
│       ├── pom.xml
│       └── README.md
├── .dockerignore
├── .env.example
├── .gitattributes
├── .gitignore
├── CONTRIBUTING.md
├── LICENSE
├── mvnw
├── mvnw.cmd
└── README.md
```
