# 🎉 Spring Boot JWT Authentication API Documentation

Welcome to the world of **Spring Boot** and **JWT Authentication**! This documentation will guide you through the exciting endpoints of our API, where you can test user roles, authenticate users, and register new accounts. Let’s dive in!

## 🧪 TestController

The `TestController` is your playground for testing different user roles and access levels. It’s only active when you're in the 'dev' profile—perfect for development fun!

### 🚀 Endpoints

1. **Get Public Content**
   - **URL:** `/api/test/all`
   - **Method:** GET
   - **Description:** Fetches public content accessible to everyone. No secret handshake needed!
   - **Response:** A friendly string saying "Public Content."

2. **Get User Content**
   - **URL:** `/api/test/user`
   - **Method:** GET
   - **Description:** Retrieves user content for those with USER, MODERATOR, or ADMIN roles. 
   - **Security:** Requires JWT authentication (bring your token!).
   - **Response:** A delightful string saying "User Content."

3. **Get Moderator Content**
   - **URL:** `/api/test/mod`
   - **Method:** GET
   - **Description:** Only for our MODERATOR friends! Get exclusive moderator content.
   - **Security:** JWT authentication required.
   - **Response:** A cool string saying "Moderator Board."

4. **Get Admin Content**
   - **URL:** `/api/test/admin`
   - **Method:** GET
   - **Description:** For the elite ADMINs only! Access your special admin content.
   - **Security:** JWT authentication needed.
   - **Response:** An important string saying "Admin Board."

## 🔐 AuthController

The `AuthController` is where the magic happens for user authentication and registration. Get ready to sign in or sign up!

### 🌟 Endpoints

1. **Authenticate User**
   - **URL:** `/api/auth/signin`
   - **Method:** POST
   - **Description:** Authenticate your user credentials and get your shiny JWT token!
   - **Request Body:** `LoginRequest` (username, password)
   - **Response:** `JwtResponse` (token, id, username, roles) – your golden ticket!

2. **Register User**
   - **URL:** `/api/auth/signup`
   - **Method:** POST
   - **Description:** Sign up for a new user account and join the fun!
   - **Request Body:** `SignupRequest` (username, email, password, role)
   - **Response:** `MessageResponse` indicating if you’re successfully registered or if there’s an issue.

## 🔒 Security Configuration

We’ve got your back with Spring Security and JWT! Here’s what’s under the hood:
- `JwtUtils`: Your trusty sidekick for generating and validating JWT tokens.
- `UserDetailsImpl`: The superhero that implements UserDetails for custom user authentication.
- `AuthenticationManager`: The gatekeeper managing the authentication process.
- `PasswordEncoder`: Making sure your passwords are safe and sound.

## 🎭 Role-Based Access Control

Our application supports role-based access control with these cool roles:
- USER
- MODERATOR
- ADMIN

Roles are assigned during registration and enforced using `@PreAuthorize` annotations on controller methods. So pick your role wisely!

## 🌍 Cross-Origin Resource Sharing (CORS)

CORS is enabled for all origins with a max age of 3600 seconds—because sharing is caring!

## 📜 Swagger Documentation

We’ve made it easy to explore our API with Swagger annotations:
- Operation summaries and descriptions
- Request/response schemas
- Security requirements

Access them at localhost:8080/swagger-ui
## 📣 Logging

We use SLF4J for logging important events like sign-ins and registrations. Keep an eye on the logs to see what’s happening behind the scenes!

---

And there you have it! Enjoy exploring our Spring Boot JWT Authentication API. Happy coding! 🎈


## 📁 Project Tree (Printed Here)

Below is the complete project tree so you can find files quickly. This includes source files and build outputs under target.

```
springjwtauth
- README.md
- authentication-engine
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - PublicEndpointRegistry.java
              - cache
                - RedisConfig.java
              - dto
                - request
                  - SignupRequest.java
                - response
                  - JwtResponse.java
              - model
                - UserDetailsImpl.java
              - security
                - RateLimitFilter.java
                - config
                  - WebSecurityConfig.java
                - jwt
                  - AuthEntryPointJwt.java
                  - AuthTokenFilter.java
                  - JwtUtils.java
                - service
                  - RateLimitService.java
              - service
                - AuthenticationService.java
                - AuthenticationServiceImpl.java
                - UserDetailsServiceImpl.java
  - target
    - authentication-engine-1.0-SNAPSHOT.jar
    - maven-archiver
      - pom.properties
    - maven-status
      - maven-compiler-plugin
        - compile
          - default-compile
            - createdFiles.lst
            - inputFiles.lst
        - testCompile
          - default-testCompile
            - createdFiles.lst
            - inputFiles.lst
- dev
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - DataLoader.java
              - DevEngine
                - DevDIBootstrap.java
              - documentation
                - OpenApiConfig.java
              - security
                - WebSecurityConfigDevImpl.java
              - service
                - RateLimitServiceDevImpl.java
- domain-model
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - dto
                - UserDto.java
              - entities
                - ERole.java
                - Role.java
                - User.java
              - mapper
                - UserModelMapperConfig.java
              - repositories
                - RoleRepository.java
                - UserRepository.java
  - target
    - classes
      - com
        - c0lap5o
          - JWTAuthenticationBackend
            - dto
              - UserDto$UserDtoBuilder.class
              - UserDto.class
            - entities
              - ERole.class
              - Role$RoleBuilder.class
              - Role.class
              - User$UserBuilder.class
              - User.class
            - mapper
              - UserModelMapperConfig$1.class
              - UserModelMapperConfig.class
            - repositories
              - RoleRepository.class
              - UserRepository.class
- mapper-config
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - utils
                - mapper
                  - AbstractModelMapperCustomMappingConfig.java
                  - ModelMapperCustomMappingConfig.java
  - target
    - classes
      - com
        - c0lap5o
          - JWTAuthenticationBackend
            - utils
              - mapper
                - AbstractModelMapperCustomMappingConfig.class
                - ModelMapperCustomMappingConfig.class
- prod
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - ProdDIBootstrap.java
              - RateLimitServiceInMemmoryImpl.java
              - RateLimitServiceRedisImpl.java
              - RedisConfigProdImpl.java
              - WebSecurityConfigPrdImpl.java
  - target
    - maven-status
      - maven-compiler-plugin
        - compile
          - default-compile
            - createdFiles.lst
            - inputFiles.lst
- rest-api
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - authentication
                - controller
                  - AuthController.java
                  - TestController.java
                - dto
                  - request
                    - LoginRequest.java
                  - response
                    - MessageResponse.java
              - exception
                - AccountEmailAlreadyRegistered.java
                - UsernameTakenException.java
- JWTAuthenticationBackend
  - mvnw
  - mvnw.cmd
  - pom.xml
  - src
    - main
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - DI
                - ProdNoRedisConfigConfiguration.java
                - TestDependencyConfiguration.java
              - JWTAuthenticationBackend.java
              - ProfileBootstrapOrchestrator.java
              - security
                - Platform.java
                - service
                  - RateLimitServiceRedisNoConfigImpl.java
      - resources
        - application-default.secrets
        - application-dev.yml
        - application-prod.yml
        - application-template.secrets
        - application-test.yml
        - application.yml
        - test-data.sql
    - test
      - java
        - com
          - c0lap5o
            - JWTAuthenticationBackend
              - JWTAuthenticationBackendTest.java
              - integration
                - AuthControllerIntegrationTest.java
              - security
                - jwt
                  - AuthEntryPointJwtUnitTest.java
                  - AuthTokenFilterUnitTest.java
                  - JwtUtilsUnitTest.java
              - unit
                - controller
                  - AuthenticationControllerUnitTest.java
      - resources
        - application-test.yml
        - test-data.sql
  - target
    - classes
      - application-default.secrets
      - application-dev.yml
      - application-prod.yml
      - application-template.secrets
      - application-test.yml
      - application.yml
      - test-data.sql
    - maven-status
      - maven-compiler-plugin
        - compile
          - default-compile
            - createdFiles.lst
            - inputFiles.lst
        - testCompile
          - default-testCompile
            - createdFiles.lst
            - inputFiles.lst
    - surefire-reports
      - TEST-com.c0lap5o.JWTAuthenticationBackend.JahCloudApplicationTests.xml
      - TEST-com.c0lap5o.JWTAuthenticationBackend.unit.controller.AuthenticationControllerUnitTest.xml
      - com.c0lap5o.JWTAuthenticationBackend.JahCloudApplicationTests.txt
      - com.c0lap5o.JWTAuthenticationBackend.unit.controller.AuthenticationControllerUnitTest.txt
    - test-classes
      - application-test.yml
      - com
        - c0lap5o
          - JWTAuthenticationBackend
            - JWTAuthenticationBackendTest.class
            - integration
              - AuthControllerIntegrationTest.class
            - security
              - jwt
                - AuthEntryPointJwtUnitTest$1.class
                - AuthEntryPointJwtUnitTest.class
                - AuthTokenFilterUnitTest.class
                - JwtUtilsUnitTest.class
            - unit
              - controller
                - AuthenticationControllerUnitTest.class
      - test-data.sql
```
