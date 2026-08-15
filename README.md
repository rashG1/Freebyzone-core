# Spring Boot Authentication Architecture

This document explains how to implement authentication in a **standard Spring Boot application** using:

* Spring Boot 3.x
* Spring Security 6.x
* PostgreSQL
* Spring Data JPA / Hibernate
* BCrypt
* JWT
* Docker
* Flyway for database migrations

The goal is to understand **why each layer exists and how the layers communicate**, rather than simply copying authentication code.

---

# 1. Project Structure

A clean Spring Boot application can use the following structure:

```text
org.freebyzone.fzc
│
├── advice
│
├── common
│
├── config
│
├── controller
│
├── dto
│
├── entity
│
├── exception
│
├── mapper
│
├── repository
│
├── security
│
├── service
│
├── util
│
└── validation
```

For authentication, the important packages are:

```text
controller
service
repository
entity
dto
mapper
security
exception
validation
```

---

# 2. Layered Architecture

The basic application architecture is:

```text
                CLIENT
                  │
                  │ HTTP Request
                  ▼
            Controller Layer
                  │
                  ▼
             Service Layer
                  │
                  ▼
           Repository Layer
                  │
                  ▼
              PostgreSQL
```

Each layer has a specific responsibility.

## Controller

Responsible for:

* HTTP requests
* HTTP responses
* URL mappings
* Request DTOs
* Calling services

Example:

```text
POST /api/auth/register
        │
        ▼
AuthController
```

The controller should **not contain business logic**.

---

## Service

Responsible for:

* Business logic
* Authentication logic
* Password hashing
* Calling repositories
* Coordinating different components

Example:

```text
AuthController
      │
      ▼
AuthService
```

---

## Repository

Responsible for database access.

Example:

```text
AuthService
     │
     ▼
UserRepository
     │
     ▼
PostgreSQL
```

Spring Data JPA generates much of the database access code automatically.

---

## Entity

Represents the database model.

Example:

```text
User.java
      ↓
users table
```

---

## DTO

Represents data exchanged through the API.

Do not expose entities directly through your REST API.

Instead:

```text
HTTP Request
     ↓
Request DTO
     ↓
Service
     ↓
Entity
     ↓
Repository
```

---

## Security

Contains cross-cutting authentication and authorization functionality.

For JWT authentication:

```text
security/
├── SecurityConfig.java
├── JwtService.java
└── JwtAuthenticationFilter.java
```

---

# 3. Authentication Architecture

The authentication system can be divided into three major flows.

## Registration

```text
CLIENT
  │
  │ POST /api/auth/register
  ▼
AuthController
  │
  ▼
AuthService
  │
  ├── Check email
  │
  ├── Hash password
  │
  ▼
User Entity
  │
  ▼
UserRepository
  │
  ▼
PostgreSQL
```

---

## Login

```text
CLIENT
  │
  │ POST /api/auth/login
  ▼
AuthController
  │
  ▼
AuthService
  │
  ▼
AuthenticationManager
  │
  ▼
UserDetailsService
  │
  ▼
UserRepository
  │
  ▼
PostgreSQL
  │
  ▼
PasswordEncoder
  │
  ▼
Authentication SUCCESS
  │
  ▼
JwtService
  │
  ▼
JWT Token
  │
  ▼
CLIENT
```

---

## Protected Request

After login, the client sends the JWT with every protected request.

```text
CLIENT
  │
  │ Authorization: Bearer <JWT>
  ▼
JwtAuthenticationFilter
  │
  ▼
Validate JWT
  │
  ▼
SecurityContext
  │
  ▼
Controller
  │
  ▼
Service
```

---

# 4. Recommended Project Structure

After implementing authentication, the structure can look like:

```text
org.freebyzone.fzc
│
├── advice
│   └── GlobalExceptionHandler.java
│
├── common
│
├── config
│
├── controller
│   ├── AuthController.java
│   └── UserController.java
│
├── dto
│   └── auth
│       ├── RegisterRequest.java
│       ├── LoginRequest.java
│       └── AuthResponse.java
│
├── entity
│   ├── User.java
│   └── Role.java
│
├── exception
│   ├── UserAlreadyExistsException.java
│   └── UserNotFoundException.java
│
├── mapper
│   └── UserMapper.java
│
├── repository
│   └── UserRepository.java
│
├── security
│   ├── SecurityConfig.java
│   ├── JwtService.java
│   └── JwtAuthenticationFilter.java
│
├── service
│   ├── AuthService.java
│   └── CustomUserDetailsService.java
│
├── util
│
└── validation
```

---

# 5. User Entity

The database needs a user entity.

`entity/User.java`

```java
package org.freebyzone.fzc.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    public User() {
    }

    public User(String name, String email, String password, Role role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    // getters and setters
}
```

Role:

`entity/Role.java`

```java
package org.freebyzone.fzc.entity;

public enum Role {
    USER,
    ADMIN
}
```

The resulting database conceptually looks like:

```text
users
------------------------------------------------------
id | name | email | password | role
------------------------------------------------------
1  | John | john@gmail.com | $2a$10$... | USER
```

---

# 6. Password Security

Never store passwords directly.

Never store:

```text
hello123
```

Instead, store a BCrypt hash:

```text
$2a$10$7V...
```

Spring Security provides:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

When registering:

```java
String hashedPassword =
        passwordEncoder.encode(request.password());
```

The database stores the hash, not the original password.

---

# 7. User Repository

`repository/UserRepository.java`

```java
package org.freebyzone.fzc.repository;

import org.freebyzone.fzc.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
```

Spring Data JPA can derive queries from method names.

For example:

```java
findByEmail(String email)
```

is conceptually equivalent to:

```sql
SELECT *
FROM users
WHERE email = ?;
```

You don't have to manually write that query for simple operations.

---

# 8. DTOs

Do not use the `User` entity directly as your API request.

Avoid:

```java
@PostMapping
public User register(@RequestBody User user)
```

Instead, use DTOs.

---

## RegisterRequest

`dto/auth/RegisterRequest.java`

```java
package org.freebyzone.fzc.dto.auth;

public record RegisterRequest(
        String name,
        String email,
        String password
) {
}
```

---

## LoginRequest

`dto/auth/LoginRequest.java`

```java
package org.freebyzone.fzc.dto.auth;

public record LoginRequest(
        String email,
        String password
) {
}
```

---

## AuthResponse

`dto/auth/AuthResponse.java`

```java
package org.freebyzone.fzc.dto.auth;

public record AuthResponse(
        String accessToken
) {
}
```

---

# 9. DTO Validation

Requests should be validated before entering the service layer.

Example:

```java
public record RegisterRequest(

        @NotBlank
        String name,

        @NotBlank
        @Email
        String email,

        @NotBlank
        @Size(min = 8)
        String password

) {
}
```

Then:

```java
@PostMapping("/register")
public ResponseEntity<Void> register(
        @Valid @RequestBody RegisterRequest request
) {
    authService.register(request);

    return ResponseEntity.ok().build();
}
```

The flow becomes:

```text
HTTP Request
     │
     ▼
Validation
     │
     ├── Invalid → Error response
     │
     ▼
Controller
     │
     ▼
Service
```

---

# 10. Authentication Service

The service contains the authentication business logic.

`service/AuthService.java`

```java
package org.freebyzone.fzc.service;

import org.freebyzone.fzc.dto.auth.AuthResponse;
import org.freebyzone.fzc.dto.auth.LoginRequest;
import org.freebyzone.fzc.dto.auth.RegisterRequest;
import org.freebyzone.fzc.entity.Role;
import org.freebyzone.fzc.entity.User;
import org.freebyzone.fzc.repository.UserRepository;
import org.freebyzone.fzc.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public void register(RegisterRequest request) {

        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User(
                request.name(),
                request.email(),
                passwordEncoder.encode(request.password()),
                Role.USER
        );

        userRepository.save(user);
    }

    public AuthResponse login(LoginRequest request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );

        User user = userRepository
                .findByEmail(request.email())
                .orElseThrow();

        String token = jwtService.generateToken(user);

        return new AuthResponse(token);
    }
}
```

The service handles:

```text
Register
    ↓
Check email
    ↓
Hash password
    ↓
Create User
    ↓
Save User
```

and:

```text
Login
    ↓
Authenticate credentials
    ↓
Find user
    ↓
Generate JWT
    ↓
Return token
```

---

# 11. Authentication Controller

`controller/AuthController.java`

```java
package org.freebyzone.fzc.controller;

import org.freebyzone.fzc.dto.auth.AuthResponse;
import org.freebyzone.fzc.dto.auth.LoginRequest;
import org.freebyzone.fzc.dto.auth.RegisterRequest;
import org.freebyzone.fzc.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        authService.register(request);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(
                authService.login(request)
        );
    }
}
```

Endpoints:

```text
POST /api/auth/register
POST /api/auth/login
```

---

# 12. Registration Request

Example:

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
    "name": "John",
    "email": "john@gmail.com",
    "password": "hello123"
}
```

Flow:

```text
RegisterRequest
       ↓
AuthController
       ↓
AuthService
       ↓
PasswordEncoder
       ↓
User
       ↓
UserRepository
       ↓
PostgreSQL
```

---

# 13. Login Request

Example:

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
    "email": "john@gmail.com",
    "password": "hello123"
}
```

Successful response:

```json
{
    "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

# 14. UserDetailsService

Spring Security needs a way to find users.

Create:

`service/CustomUserDetailsService.java`

```java
package org.freebyzone.fzc.service;

import org.freebyzone.fzc.entity.User;
import org.freebyzone.fzc.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(
            UserRepository userRepository
    ) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(user.getRole().name())
                .build();
    }
}
```

This creates the bridge:

```text
Spring Security
      ↓
UserDetailsService
      ↓
UserRepository
      ↓
User Entity
      ↓
PostgreSQL
```

---

# 15. AuthenticationManager

Spring Security uses `AuthenticationManager` to authenticate username/password credentials.

Configure it:

```java
@Bean
public AuthenticationManager authenticationManager(
        AuthenticationConfiguration configuration
) throws Exception {

    return configuration.getAuthenticationManager();
}
```

Then the service can perform:

```java
authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
                email,
                password
        )
);
```

Conceptually:

```text
Email
 ↓
UserDetailsService
 ↓
Find User
 ↓
Get BCrypt Password
 ↓
PasswordEncoder
 ↓
Compare passwords
 ↓
Authenticated
```

You should never manually do:

```java
password.equals(user.getPassword())
```

The database contains a hash, not the original password.

---

# 16. JWT

After successful authentication, the server generates a JWT.

```text
Authentication SUCCESS
        ↓
    JwtService
        ↓
       JWT
```

A JWT contains:

```text
Header
Payload
Signature
```

Example payload:

```json
{
    "sub": "john@gmail.com",
    "role": "USER",
    "iat": 1755180000,
    "exp": 1755183600
}
```

The JWT should be signed so the server can verify that it has not been modified.

---

# 17. JwtService

`security/JwtService.java`

Conceptually:

```java
@Service
public class JwtService {

    public String generateToken(User user) {

        // Create JWT
        // Add user's email as subject
        // Add expiration
        // Sign JWT

        return "...";
    }
}
```

A real implementation should use a proper JWT library such as JJWT.

---

# 18. JWT Authentication Filter

The JWT filter runs before protected controllers.

Suppose the client sends:

```http
GET /api/users/me
Authorization: Bearer eyJhbGciOi...
```

The filter performs approximately:

```text
Request
   ↓
Extract Authorization header
   ↓
Extract JWT
   ↓
Validate JWT
   ↓
Extract email
   ↓
Load user
   ↓
Create Authentication
   ↓
SecurityContext
   ↓
Controller
```

So:

```text
GET /api/users/me
        ↓
JwtAuthenticationFilter
        ↓
SecurityContext
        ↓
UserController
```

---

# 19. SecurityConfig

Modern Spring Security uses `SecurityFilterChain`.

Do not follow old tutorials using:

```java
WebSecurityConfigurerAdapter
```

That approach is deprecated/removed in modern Spring Security.

A modern configuration looks approximately like:

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(
                    SessionCreationPolicy.STATELESS
                )
            )

            .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                    "/api/auth/**"
                ).permitAll()

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
```

---

# 20. Why `permitAll()`?

Authentication endpoints must be accessible without authentication.

```java
.requestMatchers("/api/auth/**").permitAll()
```

This allows:

```text
/api/auth/register
/api/auth/login
```

Then:

```java
.anyRequest().authenticated()
```

means other endpoints require authentication:

```text
/api/users
/api/orders
/api/products
```

---

# 21. Why `STATELESS`?

JWT authentication normally does not use server-side login sessions.

Traditional session authentication:

```text
Login
 ↓
Server creates session
 ↓
Server remembers session
 ↓
Client sends session ID
```

JWT authentication:

```text
Login
 ↓
Server creates JWT
 ↓
Client stores JWT
 ↓
Client sends JWT with requests
```

Therefore:

```java
SessionCreationPolicy.STATELESS
```

tells Spring Security not to maintain traditional HTTP sessions for authentication.

---

# 22. PostgreSQL with Docker

Dockerized PostgreSQL is a good choice for development.

Example `docker-compose.yml`:

```yaml
services:

  postgres:
    image: postgres:16
    container_name: fzc-postgres

    environment:
      POSTGRES_DB: fzc
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres

    ports:
      - "5432:5432"

    volumes:
      - postgres_data:/var/lib/postgresql/data

volumes:
  postgres_data:
```

Start PostgreSQL:

```bash
docker compose up -d
```

Stop it:

```bash
docker compose down
```

---

# 23. Spring Boot PostgreSQL Configuration

Example:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fzc
spring.datasource.username=postgres
spring.datasource.password=postgres

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

For local development:

```properties
spring.jpa.hibernate.ddl-auto=update
```

can be convenient.

For production, database schema changes should be managed using migrations.

Recommended:

```text
Flyway
```

or:

```text
Liquibase
```

---

# 24. JPA, Hibernate and Flyway

These technologies have different responsibilities.

```text
Spring Data JPA
      ↓
Repository abstraction

JPA
      ↓
Specification/API for ORM

Hibernate
      ↓
Actual ORM implementation

PostgreSQL
      ↓
Actual database

Flyway
      ↓
Database schema migrations
```

Flyway is **not an ORM**.

Hibernate is the ORM.

---

# 25. Exception Handling

Don't use:

```java
throw new RuntimeException("Email already exists");
```

throughout the application.

Instead, create specific exceptions:

```java
public class UserAlreadyExistsException
        extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }
}
```

Then handle exceptions globally:

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<String> handleUserAlreadyExists(
            UserAlreadyExistsException exception
    ) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(exception.getMessage());
    }
}
```

The flow becomes:

```text
Service
   ↓
throw UserAlreadyExistsException
   ↓
GlobalExceptionHandler
   ↓
HTTP 409 Conflict
```

---

# 26. Entity vs DTO

This is an important architectural rule.

## Avoid

```text
HTTP
 ↓
User Entity
 ↓
Database
```

## Prefer

```text
HTTP
 ↓
Request DTO
 ↓
Service
 ↓
User Entity
 ↓
Repository
 ↓
Database
```

For responses:

```text
Database
 ↓
User Entity
 ↓
Mapper
 ↓
Response DTO
 ↓
HTTP
```

This prevents your database model from becoming your public API contract.

---

# 27. Mapper

For example:

```text
RegisterRequest
       ↓
UserMapper
       ↓
User
```

and:

```text
User
 ↓
UserMapper
 ↓
UserResponse
```

For small projects, manual mapping is perfectly fine.

For larger projects, you can consider MapStruct.

---

# 28. Important Spring Annotations

| Annotation               | Responsibility                       |
| ------------------------ | ------------------------------------ |
| `@SpringBootApplication` | Starts/configures Spring Boot        |
| `@RestController`        | Defines REST controller              |
| `@RequestMapping`        | Defines base URL                     |
| `@GetMapping`            | Handles GET requests                 |
| `@PostMapping`           | Handles POST requests                |
| `@RequestBody`           | Converts JSON to Java object         |
| `@Service`               | Marks service component              |
| `@Repository`            | Marks repository component           |
| `@Entity`                | Maps class to database entity        |
| `@Table`                 | Configures database table            |
| `@Id`                    | Defines primary key                  |
| `@GeneratedValue`        | Generates primary key                |
| `@Column`                | Configures database column           |
| `@Enumerated`            | Maps Java enum                       |
| `@Configuration`         | Defines configuration class          |
| `@Bean`                  | Registers an object as a Spring bean |
| `@EnableWebSecurity`     | Enables/configures Spring Security   |
| `@Valid`                 | Triggers validation                  |
| `@ExceptionHandler`      | Handles exceptions                   |
| `@RestControllerAdvice`  | Global REST exception handling       |

---

# 29. Spring Beans

One of the most important Spring concepts is the **Spring IoC container**.

For example:

```java
@Service
public class AuthService {
}
```

Spring sees:

```java
@Service
```

and creates an `AuthService` bean.

Similarly:

```java
@Repository
public interface UserRepository
        extends JpaRepository<User, Long> {
}
```

Spring creates the repository implementation.

And:

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
}
```

Spring creates and manages the `PasswordEncoder` bean.

Then constructor injection connects them:

```text
AuthController
      │
      │ needs AuthService
      ▼
Spring IoC Container
      │
      ▼
AuthService bean
      │
      ├── UserRepository
      ├── PasswordEncoder
      ├── AuthenticationManager
      └── JwtService
```

This is why you normally don't manually write:

```java
new AuthService(...)
```

Spring manages those dependencies.

---

# 30. Complete Authentication Flow

## Registration

```text
POST /api/auth/register
          │
          ▼
   AuthController
          │
          ▼
      RegisterRequest
          │
          ▼
      AuthService
          │
          ├── Check email
          │
          ├── BCrypt password
          │
          ▼
       User Entity
          │
          ▼
    UserRepository
          │
          ▼
      PostgreSQL
```

---

## Login

```text
POST /api/auth/login
          │
          ▼
   AuthController
          │
          ▼
      LoginRequest
          │
          ▼
      AuthService
          │
          ▼
 AuthenticationManager
          │
          ▼
 UserDetailsService
          │
          ▼
 UserRepository
          │
          ▼
      PostgreSQL
          │
          ▼
    PasswordEncoder
          │
          ▼
     Authentication
          │
          ▼
      JwtService
          │
          ▼
         JWT
```

---

## Protected Endpoint

```text
GET /api/users/me
Authorization: Bearer JWT
          │
          ▼
JwtAuthenticationFilter
          │
          ▼
      Validate JWT
          │
          ▼
    SecurityContext
          │
          ▼
    UserController
          │
          ▼
     UserService
          │
          ▼
    UserRepository
          │
          ▼
     PostgreSQL
```

---

# 31. Recommended Implementation Order

Do not implement everything simultaneously.

Build authentication incrementally:

```text
STEP 1
Docker PostgreSQL
        ↓
STEP 2
User Entity + Role
        ↓
STEP 3
UserRepository
        ↓
STEP 4
RegisterRequest
LoginRequest
AuthResponse
        ↓
STEP 5
PasswordEncoder
        ↓
STEP 6
AuthService
        ↓
STEP 7
AuthController
        ↓
STEP 8
CustomUserDetailsService
        ↓
STEP 9
AuthenticationManager
        ↓
STEP 10
JwtService
        ↓
STEP 11
JwtAuthenticationFilter
        ↓
STEP 12
SecurityConfig
        ↓
STEP 13
Protected endpoint
        ↓
STEP 14
Global exception handling
        ↓
STEP 15
Refresh tokens
Roles/permissions
Logout
```

---

# 32. Recommended Learning Strategy

Do **not** start by copying the JWT filter.

First make sure you understand:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Entity
    ↓
PostgreSQL
```

Then understand:

```text
PasswordEncoder
    ↓
AuthenticationManager
    ↓
UserDetailsService
```

Finally add:

```text
JWT
    ↓
JWT Filter
    ↓
SecurityContext
```

This order makes Spring Security much easier to understand.

---

# 33. Final Architecture

The complete architecture should eventually look like:

```text
                         CLIENT
                           │
                           ▼
                    ┌──────────────┐
                    │  Controller  │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │   Service    │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │  Repository  │
                    └──────┬───────┘
                           │
                           ▼
                    ┌──────────────┐
                    │  PostgreSQL  │
                    └──────────────┘


              Spring Security
                    │
                    ▼
          ┌─────────────────────┐
          │ JWT Authentication  │
          │       Filter         │
          └──────────┬──────────┘
                     │
                     ▼
              SecurityContext
                     │
                     ▼
                Controller
```

The key idea is:

> **Controller handles HTTP, Service handles business logic, Repository handles persistence, Entity represents database data, DTO represents API data, and Security handles authentication/authorization.**

---

# 34. Next Implementation Target

For the first working version, implement only:

```text
Docker PostgreSQL
        ↓
User Entity
        ↓
UserRepository
        ↓
RegisterRequest
LoginRequest
AuthResponse
        ↓
PasswordEncoder
        ↓
AuthService
        ↓
AuthController
```

Test:

```text
POST /api/auth/register
```

and:

```text
POST /api/auth/login
```

Only after those work correctly should JWT and the security filter be added.

This gives you a clean progression from:

```text
HTTP
 ↓
Spring MVC
 ↓
Spring Service
 ↓
Spring Data JPA
 ↓
Hibernate
 ↓
PostgreSQL
```

and then adds:

```text
Spring Security
 ↓
Authentication
 ↓
JWT
 ↓
Authorization
```
