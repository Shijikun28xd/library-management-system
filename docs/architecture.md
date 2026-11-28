# System Architecture

# English

## 1. Overview

The Library Management System is a full-stack web application designed to manage books, users, and library loans.

The application follows a client-server architecture divided into three main layers:

1. Frontend: Angular application.
2. Backend: Spring Boot REST API.
3. Database: PostgreSQL.

Each layer has a specific responsibility and communicates with the adjacent layer through HTTP requests and database operations.

## 2. Architecture Diagram

```mermaid
flowchart TD
    A[User] --> B[Angular Frontend]
    B --> C[Spring Boot REST API]
    C --> D[Spring Security and JWT]
    C --> E[Service Layer]
    E --> F[Repository Layer]
    F --> G[(PostgreSQL Database)]
```

## 3. Frontend Architecture

The frontend is developed with Angular and TypeScript.

Its main responsibilities include displaying the user interface, handling user interactions, validating forms, managing application state, and communicating with the backend API.

Main frontend components:

- **Components:** Manage the user interface and user interactions.
- **Services:** Encapsulate HTTP communication with the backend.
- **Models:** Define the structure of application data.
- **Route Guards:** Protect routes according to authentication state.
- **HTTP Interceptor:** Adds JWT authentication headers to outgoing requests and handles unauthorized responses.
- **Session:** Maintains the authenticated user's session information.

The frontend is organized into functional modules:

- Books
- Loans
- Users
- Authentication
- Shared layout and navigation

## 4. Backend Architecture

The backend is developed with Java and Spring Boot.

It exposes REST endpoints consumed by the Angular frontend.

The backend follows a layered architecture:

### 4.1 Controller Layer

Controllers expose REST endpoints and receive HTTP requests.

They validate request data and delegate business operations to services.

### 4.2 Service Layer

Services contain the application's business logic.

They coordinate operations, apply business rules, and enforce resource-level authorization where necessary.

### 4.3 Repository Layer

Repositories use Spring Data JPA to communicate with PostgreSQL.

They provide database operations without requiring SQL queries for every operation.

### 4.4 Entity Layer

Entities represent persistent database objects.

The main entities are:

- User
- Book
- Loan

### 4.5 DTO Layer

Data Transfer Objects define the information accepted and returned by the API.

They separate external API contracts from internal database entities.

### 4.6 Security Layer

Spring Security and JWT protect backend resources.

Role-based authorization determines which operations each user can perform.

### 4.7 Additional Backend Components

The backend also includes:

- Specifications for dynamic search and filtering.
- Exception handling for application errors.
- Configuration classes.
- Data initialization for the master administrator.

## 5. Database Architecture

PostgreSQL is used as the relational database.

The database contains three main tables:

- `users`
- `books`
- `loans`

The `loans` table references users and books through foreign keys.

The database uses primary keys, unique constraints, role validation, identity columns, indexes, and triggers to maintain data integrity.

The `ADMIN_MASTER` account receives additional database-level protection.

Further details are documented in `database.md`.

## 6. Authentication Flow

The application uses JWT-based authentication.

The general authentication flow is:

1. The user submits login credentials through Angular.
2. The backend validates the credentials using Spring Security.
3. The backend generates a signed JWT.
4. Angular receives and uses the token in subsequent requests.
5. The HTTP interceptor attaches the token to protected requests.
6. The backend validates the token through its JWT authentication filter.
7. Spring Security establishes the authenticated user's security context.
8. The backend evaluates the user's permissions before executing protected operations.

## 7. Authorization Model

The application implements Role-Based Access Control (RBAC).

The four supported roles are:

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

Each role has different permissions according to the application's business rules.

The backend enforces these permissions through Spring Security and service-level authorization checks.

Further details are documented in `security.md`.

## 8. Technology Stack

| Technology | Purpose |
|---|---|
| Angular 22 | Frontend framework |
| TypeScript 6 | Frontend programming language |
| RxJS 7.8 | Reactive programming |
| Java 17 | Backend programming language |
| Spring Boot 4.1 | Backend framework |
| Spring Web MVC | REST API |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| PostgreSQL 17 | Relational database |
| Springdoc OpenAPI | API documentation |
| Maven | Backend dependency and build management |
| npm | Frontend package management |
| Docker | Database containerization |

## 9. Deployment Considerations

The application is currently developed in a local environment.

The frontend communicates with the backend through HTTP requests.

For production deployment:

- Configure environment-specific API URLs.
- Store sensitive configuration values in environment variables or a secure secrets manager.
- Use HTTPS.
- Configure database access securely.
- Restrict direct database access.
- Review CORS settings according to the deployment environment.

---

# Arquitectura del Sistema

# Español

## 1. Descripción general

El Library Management System es una aplicación web full-stack diseñada para gestionar libros, usuarios y préstamos de una biblioteca.

La aplicación sigue una arquitectura cliente-servidor dividida en tres capas principales:

1. Frontend: aplicación Angular.
2. Backend: API REST desarrollada con Spring Boot.
3. Base de datos: PostgreSQL.

Cada capa tiene una responsabilidad específica y se comunica con la capa correspondiente mediante solicitudes HTTP y operaciones de base de datos.

## 2. Diagrama de arquitectura

```mermaid
flowchart TD
    A[Usuario] --> B[Frontend Angular]
    B --> C[API REST Spring Boot]
    C --> D[Spring Security y JWT]
    C --> E[Capa de servicios]
    E --> F[Capa de repositorios]
    F --> G[(Base de datos PostgreSQL)]
```

## 3. Arquitectura del Frontend

El frontend está desarrollado con Angular y TypeScript.

Sus responsabilidades principales son mostrar la interfaz de usuario, gestionar las interacciones, validar formularios, administrar el estado de la aplicación y comunicarse con la API del backend.

Principales componentes del frontend:

- **Components:** Gestionan la interfaz de usuario y las interacciones.
- **Services:** Encapsulan la comunicación HTTP con el backend.
- **Models:** Definen la estructura de los datos de la aplicación.
- **Route Guards:** Protegen las rutas según el estado de autenticación.
- **HTTP Interceptor:** Agrega los encabezados de autenticación JWT a las solicitudes salientes y gestiona respuestas de acceso no autorizado.
- **Session:** Mantiene la información de la sesión del usuario autenticado.

El frontend está organizado en módulos funcionales:

- Books (Libros)
- Loans (Préstamos)
- Users (Usuarios)
- Authentication (Autenticación)
- Layout compartido y navegación

## 4. Arquitectura del Backend

El backend está desarrollado con Java y Spring Boot.

Expone endpoints REST consumidos por el frontend Angular.

El backend sigue una arquitectura por capas:

### 4.1 Capa Controller

Los controladores exponen endpoints REST y reciben las solicitudes HTTP.

Validan los datos de las solicitudes y delegan las operaciones de negocio a los servicios.

### 4.2 Capa Service

Los servicios contienen la lógica de negocio de la aplicación.

Coordinan operaciones, aplican reglas de negocio y verifican la autorización sobre recursos cuando es necesario.

### 4.3 Capa Repository

Los repositorios utilizan Spring Data JPA para comunicarse con PostgreSQL.

Proporcionan operaciones de base de datos sin requerir consultas SQL para cada operación.

### 4.4 Capa Entity

Las entidades representan los objetos persistentes de la base de datos.

Las principales entidades son:

- User
- Book
- Loan

### 4.5 Capa DTO

Los Data Transfer Objects definen la información que acepta y devuelve la API.

Separan los contratos externos de la API de las entidades internas de la base de datos.

### 4.6 Capa Security

Spring Security y JWT protegen los recursos del backend.

La autorización basada en roles determina qué operaciones puede realizar cada usuario.

### 4.7 Componentes adicionales del Backend

El backend también incluye:

- Specifications para búsquedas y filtros dinámicos.
- Manejo de excepciones para errores de la aplicación.
- Clases de configuración.
- Inicialización de datos para el administrador maestro.

## 5. Arquitectura de la Base de Datos

PostgreSQL se utiliza como base de datos relacional.

La base de datos contiene tres tablas principales:

- `users`
- `books`
- `loans`

La tabla `loans` referencia a usuarios y libros mediante claves foráneas.

La base de datos utiliza claves primarias, restricciones de unicidad, validación de roles, columnas Identity, índices y triggers para mantener la integridad de los datos.

La cuenta `ADMIN_MASTER` cuenta con protección adicional a nivel de base de datos.

Los detalles adicionales se encuentran en `database.md`.

## 6. Flujo de autenticación

La aplicación utiliza autenticación basada en JWT.

El flujo general de autenticación es:

1. El usuario envía sus credenciales de inicio de sesión desde Angular.
2. El backend valida las credenciales mediante Spring Security.
3. El backend genera un JWT firmado.
4. Angular recibe y utiliza el token en las solicitudes posteriores.
5. El HTTP Interceptor adjunta el token a las solicitudes protegidas.
6. El backend valida el token mediante su filtro de autenticación JWT.
7. Spring Security establece el contexto de seguridad del usuario autenticado.
8. El backend evalúa los permisos del usuario antes de ejecutar operaciones protegidas.

## 7. Modelo de autorización

La aplicación implementa control de acceso basado en roles (RBAC).

Los cuatro roles permitidos son:

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

Cada rol tiene diferentes permisos según las reglas de negocio de la aplicación.

El backend aplica estos permisos mediante Spring Security y comprobaciones de autorización en la capa Service.

Los detalles adicionales se encuentran en `security.md`.

## 8. Tecnologías utilizadas

| Tecnología | Propósito |
|---|---|
| Angular 22 | Framework del frontend |
| TypeScript 6 | Lenguaje de programación del frontend |
| RxJS 7.8 | Programación reactiva |
| Java 17 | Lenguaje de programación del backend |
| Spring Boot 4.1 | Framework del backend |
| Spring Web MVC | API REST |
| Spring Security | Autenticación y autorización |
| JWT | Autenticación mediante tokens |
| Spring Data JPA | Persistencia de datos |
| Hibernate | ORM |
| PostgreSQL 17 | Base de datos relacional |
| Springdoc OpenAPI | Documentación de API |
| Maven | Gestión de dependencias y construcción del backend |
| npm | Gestión de paquetes del frontend |
| Docker | Contenedorización de la base de datos |

## 9. Consideraciones de despliegue

Actualmente, la aplicación se desarrolla en un entorno local.

El frontend se comunica con el backend mediante solicitudes HTTP.

Para un despliegue en producción:

- Configurar las URL de API según el entorno.
- Almacenar los valores sensibles de configuración mediante variables de entorno o un gestor seguro de secretos.
- Utilizar HTTPS.
- Configurar de forma segura el acceso a la base de datos.
- Restringir el acceso directo a la base de datos.
- Revisar la configuración CORS según el entorno de despliegue.