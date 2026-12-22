# Library Management System

Full-stack application for managing the books, loans and users of a library, with JWT authentication and role-based permissions.

> Personal learning project, developed with AI assistance.

[Versión en español](#versión-en-español)

## Features

- **Books:** create, edit, filter and logically delete books.
- **Loans:** 14-day loans, returns, and a paginated search by user, book and date. A loan requires an available copy and an active user, and the same user cannot borrow the same book twice at once.
- **Users:** public registration, profile editing, and account administration by role.
- **Security:** JWT authentication, BCrypt passwords, and four roles (`USER`, `EMPLOYEE`, `ADMIN`, `ADMIN_MASTER`).
- **Data consistency:** optimistic locking on books with `@Version`.

## Tech stack

| Layer | Technologies |
|---|---|
| Backend | Java 17, Spring Boot 4.1, Spring Security, Spring Data JPA |
| Frontend | Angular 22, TypeScript |
| Database | PostgreSQL 17 (Docker) |
| Testing | JUnit, Mockito, H2 |
| API documentation | Swagger / OpenAPI |

## Architecture

```text
Angular  →  REST API (Controller → Service → Repository)  →  PostgreSQL
```

## Run locally

You need Java 17, Docker, and a Node.js version compatible with Angular 22.

1. In `library-management-system/`, create a `.env` file with `POSTGRES_PASSWORD=your_password` and start the database:

   ```bash
   docker compose up -d
   ```

2. Set the environment variables `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_MASTER_EMAIL` and `ADMIN_MASTER_PASSWORD`. The [installation guide](docs/installation.md) explains each one.

3. In the same folder, start the backend (on Windows, use `.\mvnw.cmd`):

   ```bash
   ./mvnw spring-boot:run
   ```

4. In `library-management-frontend/`, start the frontend:

   ```bash
   npm install
   npm start
   ```

Open the application at `http://localhost:4200` and the API documentation at `http://localhost:8080/swagger-ui.html`.

## Tests

The backend has 70 automated tests covering service rules, book filters and application startup. See the [testing document](docs/testing.md) for details.

## Documentation

The [`docs/`](docs/README.md) folder covers architecture, database, security, API and [known limitations](docs/known-limitations.md), in English and Spanish.

---

## Versión en español

Aplicación full stack para gestionar los libros, préstamos y usuarios de una biblioteca, con autenticación JWT y permisos por rol.

> Proyecto personal de aprendizaje, desarrollado con apoyo de IA.

### Funcionalidades

- **Libros:** creación, edición, filtros y eliminación lógica.
- **Préstamos:** préstamos de 14 días, devoluciones y búsqueda paginada por usuario, libro y fecha. Un préstamo exige una copia disponible y un usuario activo, y un usuario no puede tener dos préstamos activos del mismo libro.
- **Usuarios:** registro público, edición del perfil y administración de cuentas según el rol.
- **Seguridad:** autenticación JWT, contraseñas con BCrypt y cuatro roles (`USER`, `EMPLOYEE`, `ADMIN`, `ADMIN_MASTER`).
- **Consistencia de datos:** bloqueo optimista en los libros con `@Version`.

### Tecnologías

Java 17, Spring Boot 4.1, Spring Security, Spring Data JPA, Angular 22, TypeScript, PostgreSQL 17, Docker, JUnit, Mockito y Swagger / OpenAPI.

### Ejecución y documentación

Los pasos de instalación en español están en la [guía de instalación](docs/installation.md). La carpeta [`docs/`](docs/README.md) contiene el resto de la documentación.
