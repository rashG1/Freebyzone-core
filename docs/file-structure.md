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
│   ├── web/
│   │   ├── src/
│   │   │   ├── app/
│   │   │   │   ├── (site)/
│   │   │   │   │   ├── claims/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── join/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── login/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── no-access/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── offers/
│   │   │   │   │   │   └── [id]/
│   │   │   │   │   │       └── page.tsx
│   │   │   │   │   ├── shops/
│   │   │   │   │   │   └── [id]/
│   │   │   │   │   │       └── page.tsx
│   │   │   │   │   ├── layout.tsx
│   │   │   │   │   └── page.tsx
│   │   │   │   ├── admin/
│   │   │   │   │   ├── accounts/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── owners/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── layout.tsx
│   │   │   │   │   └── page.tsx
│   │   │   │   ├── api/
│   │   │   │   │   ├── auth/
│   │   │   │   │   │   ├── login/
│   │   │   │   │   │   │   └── route.ts
│   │   │   │   │   │   ├── logout/
│   │   │   │   │   │   │   └── route.ts
│   │   │   │   │   │   ├── register/
│   │   │   │   │   │   │   ├── code/
│   │   │   │   │   │   │   │   └── route.ts
│   │   │   │   │   │   │   └── route.ts
│   │   │   │   │   │   └── session/
│   │   │   │   │   │       └── route.ts
│   │   │   │   │   └── gateway/
│   │   │   │   │       └── [...path]/
│   │   │   │   │           └── route.ts
│   │   │   │   ├── shop/
│   │   │   │   │   ├── offers/
│   │   │   │   │   │   └── new/
│   │   │   │   │   │       └── page.tsx
│   │   │   │   │   ├── scan/
│   │   │   │   │   │   └── page.tsx
│   │   │   │   │   ├── layout.tsx
│   │   │   │   │   └── page.tsx
│   │   │   │   ├── error.tsx
│   │   │   │   ├── globals.css
│   │   │   │   ├── icon.svg
│   │   │   │   ├── layout.tsx
│   │   │   │   └── not-found.tsx
│   │   │   ├── components/
│   │   │   │   ├── dashboard/
│   │   │   │   │   ├── dashboard-frame.tsx
│   │   │   │   │   ├── dashboard-nav.tsx
│   │   │   │   │   ├── offer-form.tsx
│   │   │   │   │   ├── qr-camera.tsx
│   │   │   │   │   ├── review-board.tsx
│   │   │   │   │   ├── sample-note.tsx
│   │   │   │   │   ├── scanner.tsx
│   │   │   │   │   ├── shop-owner-form.tsx
│   │   │   │   │   ├── today-board.tsx
│   │   │   │   │   └── visits-chart.tsx
│   │   │   │   ├── auth-page.tsx
│   │   │   │   ├── claim-button.tsx
│   │   │   │   ├── field.tsx
│   │   │   │   ├── form-message.tsx
│   │   │   │   ├── join-form.tsx
│   │   │   │   ├── login-form.tsx
│   │   │   │   ├── logout-button.tsx
│   │   │   │   ├── offer-art.tsx
│   │   │   │   ├── offer-card.tsx
│   │   │   │   ├── password-field.tsx
│   │   │   │   ├── session-provider.tsx
│   │   │   │   ├── site-footer.tsx
│   │   │   │   ├── site-frame.tsx
│   │   │   │   └── site-header.tsx
│   │   │   ├── lib/
│   │   │   │   ├── sample/
│   │   │   │   │   ├── admin.ts
│   │   │   │   │   ├── claims.ts
│   │   │   │   │   └── shop.ts
│   │   │   │   ├── session/
│   │   │   │   │   ├── cookies.ts
│   │   │   │   │   ├── refresh.test.ts
│   │   │   │   │   ├── refresh.ts
│   │   │   │   │   ├── server.ts
│   │   │   │   │   ├── status.ts
│   │   │   │   │   ├── tokens.ts
│   │   │   │   │   └── user.ts
│   │   │   │   ├── api-client.ts
│   │   │   │   ├── auth-api.ts
│   │   │   │   ├── auth-schemas.ts
│   │   │   │   ├── csp.ts
│   │   │   │   ├── dashboard.test.ts
│   │   │   │   ├── dates.ts
│   │   │   │   ├── env.ts
│   │   │   │   ├── gateway-paths.ts
│   │   │   │   ├── gateway.ts
│   │   │   │   ├── offer-form.ts
│   │   │   │   ├── offers.ts
│   │   │   │   ├── phone.ts
│   │   │   │   ├── request-guard.ts
│   │   │   │   ├── roles.test.ts
│   │   │   │   ├── roles.ts
│   │   │   │   ├── safe-path.ts
│   │   │   │   ├── security.test.ts
│   │   │   │   ├── test-message.test.ts
│   │   │   │   └── test-message.ts
│   │   │   └── proxy.ts
│   │   ├── .env.example
│   │   ├── .gitignore
│   │   ├── eslint.config.mjs
│   │   ├── next.config.ts
│   │   ├── package-lock.json
│   │   ├── package.json
│   │   ├── postcss.config.mjs
│   │   ├── tsconfig.json
│   │   └── vitest.config.mts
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
│   │   │   │   │   │   ├── SecurityConfig.java
│   │   │   │   │   │   └── TokenRelay.java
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
│       │   │   │   │   ├── AuthProperties.java
│       │   │   │   │   └── CorrelationIdFilter.java
│       │   │   │   ├── controller/
│       │   │   │   │   ├── AuthController.java
│       │   │   │   │   └── UserController.java
│       │   │   │   ├── dto/
│       │   │   │   │   ├── AuthRequests.java
│       │   │   │   │   ├── SendCodeResponse.java
│       │   │   │   │   ├── TokenResponse.java
│       │   │   │   │   └── UserResponse.java
│       │   │   │   ├── entity/
│       │   │   │   │   ├── LoginSession.java
│       │   │   │   │   ├── PhoneCode.java
│       │   │   │   │   ├── Role.java
│       │   │   │   │   ├── User.java
│       │   │   │   │   └── UserStatus.java
│       │   │   │   ├── exception/
│       │   │   │   │   ├── AuthException.java
│       │   │   │   │   └── GlobalErrorHandler.java
│       │   │   │   ├── repository/
│       │   │   │   │   ├── LoginSessionRepository.java
│       │   │   │   │   ├── PhoneCodeRepository.java
│       │   │   │   │   └── UserRepository.java
│       │   │   │   ├── security/
│       │   │   │   │   ├── AccessTokenService.java
│       │   │   │   │   ├── JwtConfig.java
│       │   │   │   │   ├── LimitedPasswordEncoder.java
│       │   │   │   │   └── SecurityConfig.java
│       │   │   │   ├── service/
│       │   │   │   │   ├── AuthService.java
│       │   │   │   │   ├── FirstAdminSetup.java
│       │   │   │   │   ├── LogSmsSender.java
│       │   │   │   │   ├── PhoneCodeService.java
│       │   │   │   │   ├── ScreenSmsSender.java
│       │   │   │   │   ├── SessionService.java
│       │   │   │   │   ├── SmsSender.java
│       │   │   │   │   └── UserService.java
│       │   │   │   └── AuthApplication.java
│       │   │   └── resources/
│       │   │       ├── db/migration/
│       │   │       │   └── V1__create_auth_tables.sql
│       │   │       └── application.yml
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
