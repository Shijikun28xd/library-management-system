# Project Structure — Library Management System
# Estructura del Proyecto — Sistema de Gestión de Biblioteca

**Version:** 1.0  
**Document type:** Technical Reference  
**Languages:** English / Spanish

---

# English

## 1. Overview

The Library Management System follows a client-server architecture composed of two main applications:

- **Frontend:** Angular application responsible for the user interface, navigation, form validation, and communication with the backend.
- **Backend:** Spring Boot REST API responsible for business logic, authentication, authorization, data validation, and database operations.

The backend communicates with a PostgreSQL database through Spring Data JPA and Hibernate.

This document describes the source-code organization and the responsibilities of the main packages and files.

## 2. Repository Organization

The repository is organized into separate frontend, backend, and documentation sections.

A recommended repository structure is:

```text
library-management-system/
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── angular.json
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── ...
│
├── docs/
│   ├── architecture.md
│   ├── database.md
│   ├── security.md
│   ├── api.md
│   ├── installation.md
│   ├── testing.md
│   ├── deployment.md
│   ├── user-guide.md
│   └── project-structure.md
│
└── README.md
```

The frontend and backend source archives are maintained separately in the development workflow. The structure above describes the recommended organization of the GitHub repository.

## 3. Frontend Structure

The frontend is developed with Angular and TypeScript.

The main application source code is located in `src/app/`.

### 3.1 Frontend Directory Tree

```text
src/
│
├── app/
│   │
│   ├── books/
│   │   ├── books.ts
│   │   ├── books.html
│   │   ├── books.css
│   │   └── books.spec.ts
│   │
│   ├── guards/
│   │   ├── auth.guard.ts
│   │   └── guest.guard.ts
│   │
│   ├── interceptors/
│   │   ├── auth-interceptor.ts
│   │   └── auth-interceptor.spec.ts
│   │
│   ├── layout/
│   │   ├── layout.ts
│   │   ├── layout.html
│   │   ├── layout.css
│   │   └── layout.spec.ts
│   │
│   ├── loans/
│   │   ├── loans.ts
│   │   ├── loans.html
│   │   ├── loans.css
│   │   └── loans.spec.ts
│   │
│   ├── login/
│   │   ├── login.ts
│   │   ├── login.html
│   │   ├── login.css
│   │   └── login.spec.ts
│   │
│   ├── main/
│   │   ├── main.ts
│   │   ├── main.html
│   │   ├── main.css
│   │   └── main.spec.ts
│   │
│   ├── models/
│   │   ├── book.ts
│   │   ├── create-book-request.ts
│   │   ├── loan.ts
│   │   └── user.ts
│   │
│   ├── services/
│   │   ├── auth.ts
│   │   ├── book-service.ts
│   │   ├── loan-service.ts
│   │   └── user-service.ts
│   │
│   ├── sidebar/
│   │   ├── sidebar.ts
│   │   ├── sidebar.html
│   │   ├── sidebar.css
│   │   └── sidebar.spec.ts
│   │
│   ├── users/
│   │   ├── users.ts
│   │   ├── users.html
│   │   ├── users.css
│   │   └── users.spec.ts
│   │
│   ├── app.config.ts
│   ├── app.routes.ts
│   ├── app.ts
│   ├── app.html
│   └── app.css
│
├── assets/
│   └── images/
│
├── index.html
├── main.ts
└── styles.css
```

### 3.2 Application Modules

The frontend is divided into feature-oriented modules.

| Directory | Responsibility |
|---|---|
| `books/` | Book consultation, creation, modification, and deletion interface. |
| `loans/` | Loan registration, consultation, and return operations. |
| `users/` | User consultation, account management, and profile operations. |
| `login/` | Login and public registration interface. |
| `main/` | Main application dashboard. |
| `sidebar/` | Main navigation and authenticated user information. |
| `layout/` | Shared authenticated application layout. |

Each feature directory contains its component logic, HTML template, CSS styles, and a specification file.

### 3.3 Models

The `models/` directory contains TypeScript interfaces and types used to represent application data.

Examples include:

- `book.ts`: Book data structure.
- `loan.ts`: Loan data structure.
- `user.ts`: User data structure.
- `create-book-request.ts`: Data structure for book creation requests.

Models help maintain consistent data structures between components and services.

### 3.4 Services

The `services/` directory centralizes communication with the backend API and session-related functionality.

| File | Responsibility |
|---|---|
| `auth.ts` | Authentication operations. |
| `book-service.ts` | Book API requests. |
| `loan-service.ts` | Loan API requests. |
| `user-service.ts` | User API requests. |

Services separate HTTP communication from component presentation and interaction logic.

### 3.5 Route Guards

The `guards/` directory contains navigation protection.

- `auth.guard.ts`: Restricts access to authenticated application routes.
- `guest.guard.ts`: Controls access to guest-only routes such as login.

These guards improve navigation control. They do not replace backend authorization.

### 3.6 HTTP Interceptor

The `interceptors/` directory contains the authentication HTTP interceptor.

`auth-interceptor.ts` is responsible for attaching the authentication token to outgoing requests and handling unauthorized responses.

When an authenticated request receives an HTTP 401 response, the interceptor clears the local session and redirects the user to the login page.

### 3.7 Application Configuration and Routing

- `app.config.ts`: Configures application providers, routing, and the HTTP client with the authentication interceptor.
- `app.routes.ts`: Defines the application's navigation routes.
- `main.ts`: Bootstraps the Angular application.
- `styles.css`: Contains global application styles.

### 3.8 Assets

The `assets/images/` directory contains image resources used by the interface, including the login illustration, logo, empty-state illustrations, and access-restriction illustration.

## 4. Backend Structure

The backend is developed using Java and Spring Boot.

The main application package is:

```text
librarymanagementsystem/
```

### 4.1 Backend Package Tree

```text
librarymanagementsystem/
│
├── config/
│   ├── CorsConfig.java
│   ├── DataInitializer.java
│   ├── OpenApiConfig.java
│   └── SecurityConfig.java
│
├── controller/
│   ├── AuthController.java
│   ├── BookController.java
│   ├── LoanController.java
│   └── UserController.java
│
├── dto/
│   ├── BookResponse.java
│   ├── CreateAdministrativeUserRequest.java
│   ├── CreateBookRequest.java
│   ├── CreateLoanRequest.java
│   ├── CreateUserRequest.java
│   ├── LoanResponse.java
│   ├── LoanSearchRequest.java
│   ├── LoginRequest.java
│   ├── UpdateAdministrativeUserRequest.java
│   ├── UpdateUserRequest.java
│   └── UserResponse.java
│
├── entity/
│   ├── Book.java
│   ├── Loan.java
│   ├── User.java
│   └── enums/
│       ├── Language.java
│       └── Role.java
│
├── exception/
│   ├── BookNotFoundException.java
│   ├── EmailAlreadyExistsException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidBookCopiesException.java
│   ├── InvalidLoanUserException.java
│   ├── InvalidUserUpdateException.java
│   ├── LoanAccessDeniedException.java
│   ├── LoanAlreadyActiveException.java
│   ├── LoanAlreadyReturnedException.java
│   ├── LoanNotFoundException.java
│   ├── NoCopiesAvailableException.java
│   └── UserNotFoundException.java
│
├── repository/
│   ├── BookRepository.java
│   ├── LoanRepository.java
│   └── UserRepository.java
│
├── security/
│   ├── CustomUserDetails.java
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtKeyGenerator.java
│   └── JwtService.java
│
├── service/
│   ├── AuthService.java
│   ├── BookService.java
│   ├── LoanService.java
│   └── UserService.java
│
├── specification/
│   ├── BookSpecification.java
│   └── LoanSpecification.java
│
└── LibraryManagementSystemApplication.java
```

### 4.2 Configuration Package

The `config/` package contains application configuration classes.

| File | Responsibility |
|---|---|
| `CorsConfig.java` | Configures cross-origin resource sharing. |
| `DataInitializer.java` | Initializes the master administrator account. |
| `OpenApiConfig.java` | Configures API documentation. |
| `SecurityConfig.java` | Defines Spring Security configuration and access rules. |

### 4.3 Controller Package

The `controller/` package exposes REST endpoints.

| Controller | Responsibility |
|---|---|
| `AuthController.java` | Authentication endpoints. |
| `BookController.java` | Book management endpoints. |
| `LoanController.java` | Loan management endpoints. |
| `UserController.java` | User management endpoints. |

Controllers receive HTTP requests, delegate operations to services, and return responses.

### 4.4 DTO Package

The `dto/` package contains Data Transfer Objects used for API requests and responses.

DTOs define the information exchanged between the frontend and backend without requiring the API to expose JPA entities directly.

Examples:

- `LoginRequest`
- `CreateBookRequest`
- `BookResponse`
- `CreateLoanRequest`
- `LoanResponse`
- `CreateUserRequest`
- `UserResponse`

Separate DTOs are also used for administrative user creation and updates.

### 4.5 Entity Package

The `entity/` package contains the main JPA entities:

- `Book`
- `Loan`
- `User`

The `enums/` subpackage contains enumerated values used by the domain model, including user roles and book languages.

These entities represent the application's persistent domain data.

### 4.6 Repository Package

The `repository/` package provides database access through Spring Data JPA.

| Repository | Responsibility |
|---|---|
| `BookRepository.java` | Book persistence and queries. |
| `LoanRepository.java` | Loan persistence and queries. |
| `UserRepository.java` | User persistence and queries. |

Repositories abstract database operations from the business layer.

### 4.7 Service Package

The `service/` package contains business logic.

| Service | Responsibility |
|---|---|
| `AuthService.java` | Authentication and login processing. |
| `BookService.java` | Book management rules and operations. |
| `LoanService.java` | Loan registration, consultation, return, and access rules. |
| `UserService.java` | User registration, profile updates, and administrative account management. |

Services coordinate repositories, validations, and business rules.

### 4.8 Security Package

The `security/` package contains authentication-related components.

| File | Responsibility |
|---|---|
| `CustomUserDetails.java` | Adapts application user information to Spring Security. |
| `CustomUserDetailsService.java` | Loads user details for authentication. |
| `JwtAuthenticationFilter.java` | Processes JWT authentication on incoming requests. |
| `JwtKeyGenerator.java` | Provides JWT key-generation utility functionality. |
| `JwtService.java` | Handles JWT creation and validation. |

### 4.9 Specification Package

The `specification/` package contains dynamic query specifications.

- `BookSpecification.java`: Builds book search criteria.
- `LoanSpecification.java`: Builds loan search criteria.

This approach allows the backend to apply optional filters without placing all query logic inside controllers.

### 4.10 Exception Package

The `exception/` package contains custom exceptions and centralized error handling.

`GlobalExceptionHandler.java` provides a centralized mechanism for translating application exceptions into HTTP error responses.

Specific exceptions represent situations such as missing books, unavailable copies, invalid loan operations, duplicate email addresses, and unauthorized loan access.

## 5. Main Application Entry Point

The backend starts from:

`LibraryManagementSystemApplication.java`

This class contains the Spring Boot application entry point and starts the application context.

## 6. Architectural Responsibilities

The project follows a separation of responsibilities.

| Layer | Main responsibility |
|---|---|
| Angular components | User interface and user interaction. |
| Angular services | HTTP communication with the backend. |
| Controllers | REST API entry points. |
| Services | Business rules and application operations. |
| Repositories | Database access. |
| Entities | Persistent domain model. |
| DTOs | API request and response structures. |
| Security components | Authentication and request protection. |
| Configuration | Application-wide configuration. |

This separation improves maintainability, testability, and code organization.

## 7. Development Guidelines

When extending the application:

1. Place new frontend functionality in the appropriate feature directory.
2. Keep HTTP communication inside Angular services.
3. Define or update TypeScript models when the data structure changes.
4. Add backend endpoints to the appropriate controller.
5. Implement business rules in the corresponding service.
6. Use repositories for database access.
7. Use DTOs to define API contracts.
8. Apply authorization checks on the backend.
9. Update API and technical documentation when endpoints or behavior change.
10. Review database implications before modifying entities or relationships.

The frontend interface must not be considered the only security boundary. Backend authorization remains essential.

## 8. Maintenance

The directory structure may evolve as the application grows.

When adding, moving, or renaming packages and modules, update this document and any affected technical documentation to keep the repository structure understandable.

---

# Español

## 1. Descripción general

El Sistema de Gestión de Biblioteca sigue una arquitectura cliente-servidor compuesta por dos aplicaciones principales:

- **Frontend:** Aplicación Angular responsable de la interfaz de usuario, navegación, validación de formularios y comunicación con el backend.
- **Backend:** API REST desarrollada con Spring Boot, responsable de la lógica de negocio, autenticación, autorización, validación de datos y operaciones con la base de datos.

El backend se comunica con una base de datos PostgreSQL mediante Spring Data JPA e Hibernate.

Este documento describe la organización del código fuente y las responsabilidades de los principales paquetes y archivos.

## 2. Organización del repositorio

El repositorio se organiza en secciones independientes para frontend, backend y documentación.

Una estructura recomendada para el repositorio es:

```text
library-management-system/
│
├── frontend/
│   ├── src/
│   ├── package.json
│   └── angular.json
│
├── backend/
│   ├── src/
│   ├── pom.xml
│   └── ...
│
├── docs/
│   ├── architecture.md
│   ├── database.md
│   ├── security.md
│   ├── api.md
│   ├── installation.md
│   ├── testing.md
│   ├── deployment.md
│   ├── user-guide.md
│   └── project-structure.md
│
└── README.md
```

Los archivos fuente del frontend y backend se mantienen separados durante el flujo de desarrollo. La estructura anterior describe la organización recomendada para el repositorio de GitHub.

## 3. Estructura del frontend

El frontend está desarrollado con Angular y TypeScript.

El código fuente principal de la aplicación se encuentra en `src/app/`.

### 3.1 Árbol de directorios del frontend

```text
src/
│
├── app/
│   │
│   ├── books/
│   │   ├── books.ts
│   │   ├── books.html
│   │   ├── books.css
│   │   └── books.spec.ts
│   │
│   ├── guards/
│   │   ├── auth.guard.ts
│   │   └── guest.guard.ts
│   │
│   ├── interceptors/
│   │   ├── auth-interceptor.ts
│   │   └── auth-interceptor.spec.ts
│   │
│   ├── layout/
│   │   ├── layout.ts
│   │   ├── layout.html
│   │   ├── layout.css
│   │   └── layout.spec.ts
│   │
│   ├── loans/
│   │   ├── loans.ts
│   │   ├── loans.html
│   │   ├── loans.css
│   │   └── loans.spec.ts
│   │
│   ├── login/
│   │   ├── login.ts
│   │   ├── login.html
│   │   ├── login.css
│   │   └── login.spec.ts
│   │
│   ├── main/
│   │   ├── main.ts
│   │   ├── main.html
│   │   ├── main.css
│   │   └── main.spec.ts
│   │
│   ├── models/
│   │   ├── book.ts
│   │   ├── create-book-request.ts
│   │   ├── loan.ts
│   │   └── user.ts
│   │
│   ├── services/
│   │   ├── auth.ts
│   │   ├── book-service.ts
│   │   ├── loan-service.ts
│   │   └── user-service.ts
│   │
│   ├── sidebar/
│   │   ├── sidebar.ts
│   │   ├── sidebar.html
│   │   ├── sidebar.css
│   │   └── sidebar.spec.ts
│   │
│   ├── users/
│   │   ├── users.ts
│   │   ├── users.html
│   │   ├── users.css
│   │   └── users.spec.ts
│   │
│   ├── app.config.ts
│   ├── app.routes.ts
│   ├── app.ts
│   ├── app.html
│   └── app.css
│
├── assets/
│   └── images/
│
├── index.html
├── main.ts
└── styles.css
```

### 3.2 Módulos de la aplicación

El frontend está dividido en módulos organizados por funcionalidades.

| Directorio | Responsabilidad |
|---|---|
| `books/` | Interfaz para consultar, crear, modificar y eliminar libros. |
| `loans/` | Registro, consulta y devolución de préstamos. |
| `users/` | Consulta de usuarios, gestión de cuentas y operaciones de perfil. |
| `login/` | Interfaz de inicio de sesión y registro público. |
| `main/` | Panel principal de la aplicación. |
| `sidebar/` | Navegación principal e información del usuario autenticado. |
| `layout/` | Estructura compartida de la aplicación autenticada. |

Cada directorio funcional contiene la lógica del componente, su plantilla HTML, los estilos CSS y un archivo de especificación.

### 3.3 Modelos

El directorio `models/` contiene interfaces y tipos de TypeScript utilizados para representar los datos de la aplicación.

Ejemplos:

- `book.ts`: estructura de los datos de un libro.
- `loan.ts`: estructura de los datos de un préstamo.
- `user.ts`: estructura de los datos de un usuario.
- `create-book-request.ts`: estructura de los datos enviados al crear un libro.

Los modelos ayudan a mantener estructuras de datos consistentes entre componentes y servicios.

### 3.4 Servicios

El directorio `services/` centraliza la comunicación con la API del backend y las funcionalidades relacionadas con la sesión.

| Archivo | Responsabilidad |
|---|---|
| `auth.ts` | Operaciones de autenticación. |
| `book-service.ts` | Solicitudes a la API de libros. |
| `loan-service.ts` | Solicitudes a la API de préstamos. |
| `user-service.ts` | Solicitudes a la API de usuarios. |

Los servicios separan la comunicación HTTP de la presentación y la lógica de interacción de los componentes.

### 3.5 Guards de navegación

El directorio `guards/` contiene mecanismos de protección de navegación.

- `auth.guard.ts`: restringe el acceso a las rutas que requieren autenticación.
- `guest.guard.ts`: controla el acceso a rutas destinadas a usuarios no autenticados, como el inicio de sesión.

Estos guards mejoran el control de navegación, pero no reemplazan la autorización del backend.

### 3.6 Interceptor HTTP

El directorio `interceptors/` contiene el interceptor HTTP de autenticación.

`auth-interceptor.ts` se encarga de adjuntar el token de autenticación a las solicitudes salientes y gestionar las respuestas no autorizadas.

Cuando una solicitud autenticada recibe una respuesta HTTP 401, el interceptor limpia la sesión local y redirige al usuario a la pantalla de inicio de sesión.

### 3.7 Configuración y rutas de la aplicación

- `app.config.ts`: configura los proveedores de la aplicación, el enrutamiento y el cliente HTTP con el interceptor de autenticación.
- `app.routes.ts`: define las rutas de navegación.
- `main.ts`: inicia la aplicación Angular.
- `styles.css`: contiene los estilos globales de la aplicación.

### 3.8 Recursos estáticos

El directorio `assets/images/` contiene los recursos gráficos utilizados por la interfaz, incluyendo la ilustración de inicio de sesión, el logotipo, las ilustraciones de estados vacíos y la ilustración de acceso restringido.

## 4. Estructura del backend

El backend está desarrollado con Java y Spring Boot.

El paquete principal de la aplicación es:

```text
librarymanagementsystem/
```

### 4.1 Árbol de paquetes del backend

```text
librarymanagementsystem/
│
├── config/
│   ├── CorsConfig.java
│   ├── DataInitializer.java
│   ├── OpenApiConfig.java
│   └── SecurityConfig.java
│
├── controller/
│   ├── AuthController.java
│   ├── BookController.java
│   ├── LoanController.java
│   └── UserController.java
│
├── dto/
│   ├── BookResponse.java
│   ├── CreateAdministrativeUserRequest.java
│   ├── CreateBookRequest.java
│   ├── CreateLoanRequest.java
│   ├── CreateUserRequest.java
│   ├── LoanResponse.java
│   ├── LoanSearchRequest.java
│   ├── LoginRequest.java
│   ├── UpdateAdministrativeUserRequest.java
│   ├── UpdateUserRequest.java
│   └── UserResponse.java
│
├── entity/
│   ├── Book.java
│   ├── Loan.java
│   ├── User.java
│   └── enums/
│       ├── Language.java
│       └── Role.java
│
├── exception/
│   ├── BookNotFoundException.java
│   ├── EmailAlreadyExistsException.java
│   ├── GlobalExceptionHandler.java
│   ├── InvalidBookCopiesException.java
│   ├── InvalidLoanUserException.java
│   ├── InvalidUserUpdateException.java
│   ├── LoanAccessDeniedException.java
│   ├── LoanAlreadyActiveException.java
│   ├── LoanAlreadyReturnedException.java
│   ├── LoanNotFoundException.java
│   ├── NoCopiesAvailableException.java
│   └── UserNotFoundException.java
│
├── repository/
│   ├── BookRepository.java
│   ├── LoanRepository.java
│   └── UserRepository.java
│
├── security/
│   ├── CustomUserDetails.java
│   ├── CustomUserDetailsService.java
│   ├── JwtAuthenticationFilter.java
│   ├── JwtKeyGenerator.java
│   └── JwtService.java
│
├── service/
│   ├── AuthService.java
│   ├── BookService.java
│   ├── LoanService.java
│   └── UserService.java
│
├── specification/
│   ├── BookSpecification.java
│   └── LoanSpecification.java
│
└── LibraryManagementSystemApplication.java
```

### 4.2 Paquete de configuración

El paquete `config/` contiene las clases de configuración de la aplicación.

| Archivo | Responsabilidad |
|---|---|
| `CorsConfig.java` | Configura el intercambio de recursos de origen cruzado (CORS). |
| `DataInitializer.java` | Inicializa la cuenta del administrador maestro. |
| `OpenApiConfig.java` | Configura la documentación de la API. |
| `SecurityConfig.java` | Define la configuración de Spring Security y las reglas de acceso. |

### 4.3 Paquete de controladores

El paquete `controller/` expone los endpoints REST.

| Controlador | Responsabilidad |
|---|---|
| `AuthController.java` | Endpoints de autenticación. |
| `BookController.java` | Endpoints de gestión de libros. |
| `LoanController.java` | Endpoints de gestión de préstamos. |
| `UserController.java` | Endpoints de gestión de usuarios. |

Los controladores reciben las solicitudes HTTP, delegan las operaciones a los servicios y devuelven las respuestas.

### 4.4 Paquete DTO

El paquete `dto/` contiene los Data Transfer Objects utilizados en las solicitudes y respuestas de la API.

Los DTO definen la información intercambiada entre frontend y backend sin necesidad de exponer directamente las entidades JPA mediante la API.

Algunos ejemplos:

- `LoginRequest`
- `CreateBookRequest`
- `BookResponse`
- `CreateLoanRequest`
- `LoanResponse`
- `CreateUserRequest`
- `UserResponse`

También existen DTO independientes para la creación y actualización de usuarios administrativos.

### 4.5 Paquete Entity

El paquete `entity/` contiene las principales entidades JPA:

- `Book`
- `Loan`
- `User`

El subpaquete `enums/` contiene los valores enumerados utilizados por el modelo de dominio, incluyendo los roles de usuario y los idiomas de los libros.

Estas entidades representan los datos persistentes de la aplicación.

### 4.6 Paquete Repository

El paquete `repository/` proporciona acceso a la base de datos mediante Spring Data JPA.

| Repositorio | Responsabilidad |
|---|---|
| `BookRepository.java` | Persistencia y consultas de libros. |
| `LoanRepository.java` | Persistencia y consultas de préstamos. |
| `UserRepository.java` | Persistencia y consultas de usuarios. |

Los repositorios abstraen las operaciones de base de datos respecto a la capa de negocio.

### 4.7 Paquete Service

El paquete `service/` contiene la lógica de negocio.

| Servicio | Responsabilidad |
|---|---|
| `AuthService.java` | Procesamiento de autenticación e inicio de sesión. |
| `BookService.java` | Reglas y operaciones de gestión de libros. |
| `LoanService.java` | Registro, consulta, devolución y reglas de acceso a préstamos. |
| `UserService.java` | Registro de usuarios, actualización de perfiles y gestión de cuentas administrativas. |

Los servicios coordinan repositorios, validaciones y reglas de negocio.

### 4.8 Paquete Security

El paquete `security/` contiene los componentes relacionados con la autenticación.

| Archivo | Responsabilidad |
|---|---|
| `CustomUserDetails.java` | Adapta la información del usuario a Spring Security. |
| `CustomUserDetailsService.java` | Carga los datos de usuario necesarios para la autenticación. |
| `JwtAuthenticationFilter.java` | Procesa la autenticación JWT en las solicitudes entrantes. |
| `JwtKeyGenerator.java` | Proporciona funcionalidad auxiliar para generar claves JWT. |
| `JwtService.java` | Gestiona la creación y validación de JWT. |

### 4.9 Paquete Specification

El paquete `specification/` contiene especificaciones para construir consultas dinámicas.

- `BookSpecification.java`: construye criterios de búsqueda de libros.
- `LoanSpecification.java`: construye criterios de búsqueda de préstamos.

Este enfoque permite que el backend aplique filtros opcionales sin concentrar toda la lógica de consultas en los controladores.

### 4.10 Paquete Exception

El paquete `exception/` contiene excepciones personalizadas y mecanismos centralizados para gestionar errores.

`GlobalExceptionHandler.java` proporciona un mecanismo centralizado para transformar las excepciones de la aplicación en respuestas HTTP de error.

Las excepciones específicas representan situaciones como libros inexistentes, ejemplares no disponibles, operaciones de préstamo inválidas, correos duplicados y acceso no autorizado a préstamos.

## 5. Punto de entrada de la aplicación

El backend se inicia desde:

`LibraryManagementSystemApplication.java`

Esta clase contiene el punto de entrada de Spring Boot e inicia el contexto de la aplicación.

## 6. Responsabilidades arquitectónicas

El proyecto mantiene una separación de responsabilidades.

| Capa | Responsabilidad principal |
|---|---|
| Componentes Angular | Interfaz de usuario e interacción. |
| Servicios Angular | Comunicación HTTP con el backend. |
| Controllers | Puntos de entrada de la API REST. |
| Services | Reglas de negocio y operaciones de la aplicación. |
| Repositories | Acceso a la base de datos. |
| Entities | Modelo de dominio persistente. |
| DTOs | Estructuras de solicitudes y respuestas de la API. |
| Componentes de seguridad | Autenticación y protección de solicitudes. |
| Configuración | Configuración general de la aplicación. |

Esta separación mejora la mantenibilidad, capacidad de pruebas y organización del código.

## 7. Guías de desarrollo

Al ampliar la aplicación:

1. Coloca las nuevas funcionalidades del frontend en el directorio correspondiente.
2. Mantén la comunicación HTTP dentro de los servicios Angular.
3. Define o actualiza los modelos TypeScript cuando cambie la estructura de los datos.
4. Añade los endpoints del backend al controlador correspondiente.
5. Implementa las reglas de negocio en el servicio correspondiente.
6. Utiliza repositorios para acceder a la base de datos.
7. Utiliza DTO para definir los contratos de la API.
8. Aplica las comprobaciones de autorización en el backend.
9. Actualiza la documentación de API y la documentación técnica cuando cambien los endpoints o comportamientos.
10. Revisa las implicaciones sobre la base de datos antes de modificar entidades o relaciones.

La interfaz del frontend no debe considerarse la única barrera de seguridad. La autorización del backend sigue siendo esencial.

## 8. Mantenimiento

La estructura de directorios puede evolucionar a medida que crezca la aplicación.

Cuando se agreguen, muevan o renombren paquetes y módulos, se debe actualizar este documento y cualquier documentación técnica afectada para mantener comprensible la organización del repositorio.

---

**Fin de la documentación de estructura del proyecto — Library Management System v1.0**