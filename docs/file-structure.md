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
│   │   │       └── java/com/freebyzone/gateway/
│   │   │           ├── support/
│   │   │           │   └── TestTokens.java
│   │   │           └── GatewayTest.java
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   ├── auth-service/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/freebyzone/auth/
│   │   │   │   │   ├── config/
│   │   │   │   │   │   ├── AuthProperties.java
│   │   │   │   │   │   ├── CorrelationIdFilter.java
│   │   │   │   │   │   ├── EventSettings.java
│   │   │   │   │   │   └── MessagingConfig.java
│   │   │   │   │   ├── controller/
│   │   │   │   │   │   ├── AuthController.java
│   │   │   │   │   │   ├── UserAdminController.java
│   │   │   │   │   │   └── UserController.java
│   │   │   │   │   ├── dto/
│   │   │   │   │   │   ├── AdminUser.java
│   │   │   │   │   │   ├── AdminUserPage.java
│   │   │   │   │   │   ├── AuthRequests.java
│   │   │   │   │   │   ├── SendCodeResponse.java
│   │   │   │   │   │   ├── ShopEvent.java
│   │   │   │   │   │   ├── TokenResponse.java
│   │   │   │   │   │   ├── UserDeleted.java
│   │   │   │   │   │   └── UserResponse.java
│   │   │   │   │   ├── entity/
│   │   │   │   │   │   ├── LoginSession.java
│   │   │   │   │   │   ├── PhoneCode.java
│   │   │   │   │   │   ├── Role.java
│   │   │   │   │   │   ├── User.java
│   │   │   │   │   │   └── UserStatus.java
│   │   │   │   │   ├── exception/
│   │   │   │   │   │   ├── AuthException.java
│   │   │   │   │   │   └── GlobalErrorHandler.java
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   ├── AdminLog.java
│   │   │   │   │   │   ├── LoginSessionRepository.java
│   │   │   │   │   │   ├── Outbox.java
│   │   │   │   │   │   ├── PhoneCodeRepository.java
│   │   │   │   │   │   └── UserRepository.java
│   │   │   │   │   ├── security/
│   │   │   │   │   │   ├── AccessTokenService.java
│   │   │   │   │   │   ├── JwtConfig.java
│   │   │   │   │   │   ├── LimitedPasswordEncoder.java
│   │   │   │   │   │   └── SecurityConfig.java
│   │   │   │   │   ├── service/
│   │   │   │   │   │   ├── AuthService.java
│   │   │   │   │   │   ├── FirstAdminSetup.java
│   │   │   │   │   │   ├── LogSmsSender.java
│   │   │   │   │   │   ├── OutboxSender.java
│   │   │   │   │   │   ├── PhoneCodeService.java
│   │   │   │   │   │   ├── ScreenSmsSender.java
│   │   │   │   │   │   ├── SessionService.java
│   │   │   │   │   │   ├── ShopEventListener.java
│   │   │   │   │   │   ├── SmsSender.java
│   │   │   │   │   │   ├── UserAdminService.java
│   │   │   │   │   │   └── UserService.java
│   │   │   │   │   └── AuthApplication.java
│   │   │   │   └── resources/
│   │   │   │       ├── db/migration/
│   │   │   │       │   ├── V1__create_auth_tables.sql
│   │   │   │       │   └── V2__add_user_admin_and_events.sql
│   │   │   │       └── application.yml
│   │   │   └── test/
│   │   │       └── java/com/freebyzone/auth/
│   │   │           ├── support/
│   │   │           │   ├── IntegrationTest.java
│   │   │           │   └── TestKeys.java
│   │   │           ├── LoginTest.java
│   │   │           ├── ShopOwnerTest.java
│   │   │           └── UserAdminTest.java
│   │   ├── Dockerfile
│   │   ├── pom.xml
│   │   └── README.md
│   └── core-service/
│       ├── src/
│       │   ├── main/
│       │   │   ├── java/com/freebyzone/core/
│       │   │   │   ├── admin/
│       │   │   │   │   ├── AdminLog.java
│       │   │   │   │   ├── Decision.java
│       │   │   │   │   ├── DecisionRequest.java
│       │   │   │   │   ├── Summary.java
│       │   │   │   │   └── SummaryController.java
│       │   │   │   ├── claim/
│       │   │   │   │   ├── ClaimAnswer.java
│       │   │   │   │   ├── ClaimCodes.java
│       │   │   │   │   ├── ClaimController.java
│       │   │   │   │   ├── ClaimEvents.java
│       │   │   │   │   ├── ClaimJob.java
│       │   │   │   │   ├── ClaimMemory.java
│       │   │   │   │   ├── ClaimQueues.java
│       │   │   │   │   ├── ClaimRequest.java
│       │   │   │   │   ├── ClaimService.java
│       │   │   │   │   ├── ClaimSettings.java
│       │   │   │   │   ├── ClaimStatus.java
│       │   │   │   │   ├── ClaimStore.java
│       │   │   │   │   ├── ClaimView.java
│       │   │   │   │   ├── ClaimWorker.java
│       │   │   │   │   ├── DirectSlots.java
│       │   │   │   │   ├── OpenOffer.java
│       │   │   │   │   ├── OpenOffers.java
│       │   │   │   │   └── Refusal.java
│       │   │   │   ├── common/
│       │   │   │   │   ├── ApiException.java
│       │   │   │   │   ├── ConfirmedSender.java
│       │   │   │   │   ├── CorrelationIdFilter.java
│       │   │   │   │   ├── CurrentUser.java
│       │   │   │   │   ├── DbTime.java
│       │   │   │   │   ├── GlobalErrorHandler.java
│       │   │   │   │   ├── ListPage.java
│       │   │   │   │   ├── ListSettings.java
│       │   │   │   │   ├── PageCache.java
│       │   │   │   │   └── RateLimiter.java
│       │   │   │   ├── config/
│       │   │   │   │   ├── MessagingConfig.java
│       │   │   │   │   ├── PageCacheConfig.java
│       │   │   │   │   ├── PageSettings.java
│       │   │   │   │   ├── RedisConfig.java
│       │   │   │   │   ├── SchedulingConfig.java
│       │   │   │   │   ├── SecurityConfig.java
│       │   │   │   │   ├── TokenConfig.java
│       │   │   │   │   └── TokenSettings.java
│       │   │   │   ├── draw/
│       │   │   │   │   ├── DrawJob.java
│       │   │   │   │   ├── DrawService.java
│       │   │   │   │   ├── DrawSettings.java
│       │   │   │   │   └── DrawStore.java
│       │   │   │   ├── event/
│       │   │   │   │   ├── EventQueues.java
│       │   │   │   │   ├── EventSettings.java
│       │   │   │   │   ├── Outbox.java
│       │   │   │   │   ├── OutboxSender.java
│       │   │   │   │   ├── ShopEvents.java
│       │   │   │   │   └── WaitingEvent.java
│       │   │   │   ├── image/
│       │   │   │   │   ├── ImageCleaner.java
│       │   │   │   │   ├── ImageController.java
│       │   │   │   │   ├── ImageSettings.java
│       │   │   │   │   └── ImageStore.java
│       │   │   │   ├── offer/
│       │   │   │   │   ├── ClaimMode.java
│       │   │   │   │   ├── MyOffer.java
│       │   │   │   │   ├── NewOffer.java
│       │   │   │   │   ├── Offer.java
│       │   │   │   │   ├── OfferCategory.java
│       │   │   │   │   ├── OfferChanged.java
│       │   │   │   │   ├── OfferController.java
│       │   │   │   │   ├── OfferDetails.java
│       │   │   │   │   ├── OfferFilter.java
│       │   │   │   │   ├── OfferKind.java
│       │   │   │   │   ├── OfferPlace.java
│       │   │   │   │   ├── OfferPlaces.java
│       │   │   │   │   ├── OfferQueries.java
│       │   │   │   │   ├── OfferRemoved.java
│       │   │   │   │   ├── OfferRepository.java
│       │   │   │   │   ├── OfferRules.java
│       │   │   │   │   ├── OfferService.java
│       │   │   │   │   ├── OfferSettings.java
│       │   │   │   │   ├── OfferState.java
│       │   │   │   │   └── OfferView.java
│       │   │   │   ├── plan/
│       │   │   │   │   ├── Plan.java
│       │   │   │   │   ├── PlanController.java
│       │   │   │   │   └── PlanSettings.java
│       │   │   │   ├── redemption/
│       │   │   │   │   ├── CodeRequest.java
│       │   │   │   │   ├── DayVisits.java
│       │   │   │   │   ├── RedemptionController.java
│       │   │   │   │   ├── RedemptionService.java
│       │   │   │   │   ├── RedemptionSettings.java
│       │   │   │   │   ├── RedemptionStore.java
│       │   │   │   │   └── ScannedClaim.java
│       │   │   │   ├── room/
│       │   │   │   │   ├── BannerRequest.java
│       │   │   │   │   ├── PlanRequest.java
│       │   │   │   │   ├── Room.java
│       │   │   │   │   ├── RoomAdminController.java
│       │   │   │   │   ├── RoomCard.java
│       │   │   │   │   ├── RoomColor.java
│       │   │   │   │   ├── RoomController.java
│       │   │   │   │   ├── RoomDetails.java
│       │   │   │   │   ├── RoomOfShop.java
│       │   │   │   │   ├── RoomPage.java
│       │   │   │   │   ├── RoomRemoved.java
│       │   │   │   │   ├── RoomRepository.java
│       │   │   │   │   ├── RoomRequest.java
│       │   │   │   │   ├── RoomService.java
│       │   │   │   │   ├── RoomSettings.java
│       │   │   │   │   ├── RoomStatus.java
│       │   │   │   │   └── RoomView.java
│       │   │   │   ├── shop/
│       │   │   │   │   ├── PublicShop.java
│       │   │   │   │   ├── Shop.java
│       │   │   │   │   ├── ShopAdminController.java
│       │   │   │   │   ├── ShopApproved.java
│       │   │   │   │   ├── ShopController.java
│       │   │   │   │   ├── ShopDetails.java
│       │   │   │   │   ├── ShopRemoved.java
│       │   │   │   │   ├── ShopRepository.java
│       │   │   │   │   ├── ShopService.java
│       │   │   │   │   ├── ShopStatus.java
│       │   │   │   │   └── ShopView.java
│       │   │   │   ├── user/
│       │   │   │   │   ├── UserDeleted.java
│       │   │   │   │   └── UserEvents.java
│       │   │   │   └── CoreApplication.java
│       │   │   └── resources/
│       │   │       ├── db/migration/
│       │   │       │   ├── V1__create_shops.sql
│       │   │       │   ├── V2__create_rooms_and_images.sql
│       │   │       │   ├── V3__create_offers_and_claims.sql
│       │   │       │   └── V4__create_outbox.sql
│       │   │       ├── application.yml
│       │   │       └── plans.yml
│       │   └── test/
│       │       └── java/com/freebyzone/core/
│       │           ├── admin/
│       │           │   └── SummaryTest.java
│       │           ├── claim/
│       │           │   ├── ClaimTest.java
│       │           │   └── RushTest.java
│       │           ├── common/
│       │           │   └── PageCacheTest.java
│       │           ├── draw/
│       │           │   └── DrawTest.java
│       │           ├── event/
│       │           │   └── EventTest.java
│       │           ├── image/
│       │           │   └── ImageCleanerTest.java
│       │           ├── offer/
│       │           │   └── OfferTest.java
│       │           ├── redemption/
│       │           │   └── RedemptionTest.java
│       │           ├── room/
│       │           │   └── RoomTest.java
│       │           ├── shop/
│       │           │   └── ShopTest.java
│       │           └── support/
│       │               ├── IntegrationTest.java
│       │               └── TestTokens.java
│       └── pom.xml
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
