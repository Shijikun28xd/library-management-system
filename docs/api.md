# REST API Documentation / Documentación de la API REST

## English

### 1. Overview

The Library Management System exposes a REST API developed with Spring Boot.

The API allows clients to authenticate, manage books, manage users, and handle book loans.

**Base URL (local development):**

```text
http://localhost:8080
```

All endpoints use JSON request and response bodies unless otherwise specified.

Protected endpoints require a valid JWT in the HTTP Authorization header:

```http
Authorization: Bearer <token>
```

### 2. Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/auth/login` | Authenticate and obtain a JWT | Public |
| GET | `/auth/me` | Get the authenticated user's email and role | Authenticated |

#### POST `/auth/login`

Request body:

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

Request DTO: `LoginRequest`

- `email`: required, valid email format.
- `password`: required.

Response: JWT token returned as a string.

#### GET `/auth/me`

Returns information about the authenticated account.

Example response:

```json
{
  "email": "user@example.com",
  "role": "USER"
}
```

### 3. Books

All book endpoints require authentication.

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/books` | Create a book | ADMIN, EMPLOYEE, ADMIN_MASTER |
| GET | `/books` | List and filter books | All authenticated roles |
| GET | `/books/{id}` | Get a book by ID | All authenticated roles |
| PUT | `/books/{id}` | Update a book | ADMIN, EMPLOYEE, ADMIN_MASTER |
| DELETE | `/books/{id}` | Logically delete a book | ADMIN, EMPLOYEE, ADMIN_MASTER |

#### GET `/books`

Optional query parameters:

| Parameter | Type | Description |
|---|---|---|
| `title` | String | Filter by title |
| `language` | Language | Filter by language |
| `isbn` | String | Filter by ISBN |
| `id` | Long | Filter by book ID |

Example:

```http
GET /books?title=Clean%20Code&language=ENGLISH
```

#### POST `/books`

Request body: `CreateBookRequest`

```json
{
  "title": "Clean Code",
  "isbn": "9780132350884",
  "publicationDate": "2008-08-01",
  "language": "ENGLISH",
  "pages": 464,
  "totalCopies": 5
}
```

Validation:
- Title is required, maximum 200 characters.
- ISBN must contain exactly 13 numeric digits.
- Publication date is required and cannot be in the future.
- Language is required.
- Pages must be at least 1.
- Total copies must be zero or greater.

Response: `BookResponse`.

#### PUT `/books/{id}`

Uses the same request structure and validation as book creation.

Example:

```http
PUT /books/1
```

Response: updated `BookResponse`.

#### DELETE `/books/{id}`

Performs a logical deletion through the service layer.

Successful response: `204 No Content`.

### 4. Users

All user endpoints require authentication except public registration.

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/users` | Register a normal user | Public |
| POST | `/users/admin` | Create an administrative user | ADMIN_MASTER |
| GET | `/users` | List users, optionally filtered by role | ADMIN, EMPLOYEE, ADMIN_MASTER |
| GET | `/users/{id}` | Get a user by ID | ADMIN, EMPLOYEE, ADMIN_MASTER |
| PATCH | `/users/me` | Update the authenticated user's profile | Any authenticated role |
| PATCH | `/users/{id}` | Update another user's administrative data | ADMIN, ADMIN_MASTER, subject to service restrictions |

#### POST `/users`

Public registration. The service assigns the `USER` role and activates the account.

Request body: `CreateUserRequest`

```json
{
  "name": "John",
  "lastname": "Smith",
  "email": "john@example.com",
  "password": "password123"
}
```

#### POST `/users/admin`

Creates an administrative account.

Request body: `CreateAdministrativeUserRequest`

```json
{
  "name": "Jane",
  "lastname": "Smith",
  "email": "jane@example.com",
  "password": "password123",
  "role": "EMPLOYEE"
}
```

Only `ADMIN` and `EMPLOYEE` roles can be created through this endpoint. The `ADMIN_MASTER` role cannot be assigned through this operation.

#### GET `/users`

Optional query parameter:

| Parameter | Type | Description |
|---|---|---|
| `role` | Role | Filter users by role |

Available roles: `USER`, `EMPLOYEE`, `ADMIN`, `ADMIN_MASTER`.

Example:

```http
GET /users?role=EMPLOYEE
```

#### PATCH `/users/me`

Updates the authenticated user's own profile.

Request body: `UpdateUserRequest`

```json
{
  "name": "John",
  "lastname": "Doe",
  "email": "john.doe@example.com",
  "password": "newpassword123"
}
```

All fields are optional, but at least one must be provided.

This endpoint does not allow changing the user's role or active status.

#### PATCH `/users/{id}`

Updates another user's administrative information.

Request body: `UpdateAdministrativeUserRequest`

```json
{
  "name": "Jane",
  "role": "EMPLOYEE",
  "active": true
}
```

All fields are optional, but at least one must be provided.

Administrative restrictions:
- `ADMIN_MASTER` cannot be modified through this endpoint.
- A regular `ADMIN` cannot modify another `ADMIN` account.
- Only `ADMIN_MASTER` can assign the `ADMIN` role or modify an `ADMIN` account.
- `ADMIN_MASTER` cannot be assigned through this endpoint.

### 5. Loans

All loan endpoints require authentication.

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/loans` | Create a loan | USER, EMPLOYEE, ADMIN, ADMIN_MASTER |
| PATCH | `/loans/{id}` | Register a loan return | Authenticated; ownership and role restrictions apply |
| GET | `/loans/my/loans` | Get the authenticated user's loans | USER |
| GET | `/loans` | Search and paginate loans | ADMIN, EMPLOYEE, ADMIN_MASTER |

#### POST `/loans`

Request body: `CreateLoanRequest`

```json
{
  "bookId": 1,
  "userId": 5
}
```

- `bookId` is required and must be positive.
- `userId` is optional for a `USER`.
- A `USER` can only create a loan for themselves.
- Administrative roles must provide the ID of the user receiving the loan.
- Only active users with the `USER` role can receive loans.
- The book must be active and have available copies.
- A user cannot have another active loan for the same book.
- The loan period is calculated by the service as 14 days.

Successful response: `201 Created`, with a `LoanResponse`.

#### GET `/loans/my/loans`

Returns the loans belonging to the authenticated `USER`.

Response: a list of `LoanResponse` objects.

#### GET `/loans`

Searches loans using optional filters and Spring Data pagination.

`LoanSearchRequest` parameters:

| Parameter | Type | Description |
|---|---|---|
| `userId` | Long | Filter by user ID |
| `bookId` | Long | Filter by book ID |
| `from` | LocalDate | Start date filter |
| `to` | LocalDate | End date filter |

Pagination is provided through Spring Data `Pageable`.

Example:

```http
GET /loans?userId=5&bookId=1&page=0&size=10
```

Response: a paginated `Page<LoanResponse>`.

#### PATCH `/loans/{id}`

Registers the return of a loan.

- A `USER` can only return their own loan.
- Administrative roles can return loans belonging to other users.
- A loan that has already been returned cannot be returned again.
- The book's available-copy count is updated when the return is registered.

Response: updated `LoanResponse`.

### 6. Response DTOs

#### BookResponse

| Field | Type |
|---|---|
| `id` | Long |
| `title` | String |
| `isbn` | String |
| `publicationDate` | LocalDate |
| `language` | Language |
| `pages` | Integer |
| `totalCopies` | Integer |
| `availableCopies` | Integer |

#### UserResponse

| Field | Type |
|---|---|
| `id` | Long |
| `name` | String |
| `lastname` | String |
| `email` | String |
| `role` | Role |
| `active` | Boolean |

#### LoanResponse

| Field | Type |
|---|---|
| `loanId` | Long |
| `bookId` | Long |
| `userId` | Long |
| `userEmail` | String |
| `loanDate` | LocalDate |
| `dueDate` | LocalDate |
| `returnDate` | LocalDate |

### 7. HTTP Status Codes

The following status codes are relevant to the API:

| Status | Meaning |
|---|---|
| 200 | OK — Request completed successfully |
| 201 | Created — Resource created successfully |
| 204 | No Content — Operation completed without a response body |
| 400 | Bad Request — Invalid request or validation failure |
| 401 | Unauthorized — Authentication is missing or invalid |
| 403 | Forbidden — Authenticated user lacks permission |
| 404 | Not Found — Requested resource does not exist |

The exact error response body depends on the application's exception handling.

---

## Español

### 1. Descripción general

El Library Management System expone una API REST desarrollada con Spring Boot.

La API permite autenticar usuarios, gestionar libros, gestionar usuarios y administrar préstamos.

**URL base (desarrollo local):**

```text
http://localhost:8080
```

Todos los endpoints utilizan cuerpos de solicitud y respuesta JSON, salvo que se indique lo contrario.

Los endpoints protegidos requieren un JWT válido en el encabezado HTTP Authorization:

```http
Authorization: Bearer <token>
```

### 2. Autenticación

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/auth/login` | Autenticar y obtener un JWT | Público |
| GET | `/auth/me` | Consultar el correo y rol del usuario autenticado | Autenticado |

#### POST `/auth/login`

Cuerpo de solicitud:

```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

DTO: `LoginRequest`

- `email`: obligatorio y con formato de correo válido.
- `password`: obligatorio.

Respuesta: token JWT devuelto como una cadena de texto.

#### GET `/auth/me`

Devuelve información de la cuenta autenticada.

Ejemplo de respuesta:

```json
{
  "email": "user@example.com",
  "role": "USER"
}
```

### 3. Libros

Todos los endpoints de libros requieren autenticación.

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/books` | Crear un libro | ADMIN, EMPLOYEE, ADMIN_MASTER |
| GET | `/books` | Listar y filtrar libros | Todos los roles autenticados |
| GET | `/books/{id}` | Consultar un libro por ID | Todos los roles autenticados |
| PUT | `/books/{id}` | Actualizar un libro | ADMIN, EMPLOYEE, ADMIN_MASTER |
| DELETE | `/books/{id}` | Eliminar lógicamente un libro | ADMIN, EMPLOYEE, ADMIN_MASTER |

#### GET `/books`

Parámetros de consulta opcionales:

| Parámetro | Tipo | Descripción |
|---|---|---|
| `title` | String | Filtrar por título |
| `language` | Language | Filtrar por idioma |
| `isbn` | String | Filtrar por ISBN |
| `id` | Long | Filtrar por ID del libro |

Ejemplo:

```http
GET /books?title=Clean%20Code&language=ENGLISH
```

#### POST `/books`

Cuerpo de solicitud: `CreateBookRequest`

```json
{
  "title": "Clean Code",
  "isbn": "9780132350884",
  "publicationDate": "2008-08-01",
  "language": "ENGLISH",
  "pages": 464,
  "totalCopies": 5
}
```

Validaciones:
- El título es obligatorio y admite máximo 200 caracteres.
- El ISBN debe contener exactamente 13 dígitos numéricos.
- La fecha de publicación es obligatoria y no puede ser futura.
- El idioma es obligatorio.
- El número de páginas debe ser como mínimo 1.
- El total de copias debe ser igual o mayor que cero.

Respuesta: `BookResponse`.

#### PUT `/books/{id}`

Utiliza la misma estructura y validaciones que la creación de libros.

Ejemplo:

```http
PUT /books/1
```

Respuesta: `BookResponse` actualizado.

#### DELETE `/books/{id}`

Realiza una eliminación lógica a través de la capa de servicio.

Respuesta exitosa: `204 No Content`.

### 4. Usuarios

Todos los endpoints de usuarios requieren autenticación, excepto el registro público.

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/users` | Registrar un usuario normal | Público |
| POST | `/users/admin` | Crear un usuario administrativo | ADMIN_MASTER |
| GET | `/users` | Listar usuarios, opcionalmente filtrados por rol | ADMIN, EMPLOYEE, ADMIN_MASTER |
| GET | `/users/{id}` | Consultar un usuario por ID | ADMIN, EMPLOYEE, ADMIN_MASTER |
| PATCH | `/users/me` | Actualizar el perfil propio | Cualquier rol autenticado |
| PATCH | `/users/{id}` | Actualizar datos administrativos de otro usuario | ADMIN, ADMIN_MASTER, sujeto a restricciones del servicio |

#### POST `/users`

Registro público. El servicio asigna el rol `USER` y activa la cuenta.

Cuerpo de solicitud: `CreateUserRequest`

```json
{
  "name": "John",
  "lastname": "Smith",
  "email": "john@example.com",
  "password": "password123"
}
```

#### POST `/users/admin`

Crea una cuenta administrativa.

Cuerpo de solicitud: `CreateAdministrativeUserRequest`

```json
{
  "name": "Jane",
  "lastname": "Smith",
  "email": "jane@example.com",
  "password": "password123",
  "role": "EMPLOYEE"
}
```

Este endpoint solamente permite crear usuarios con los roles `ADMIN` y `EMPLOYEE`. No permite asignar el rol `ADMIN_MASTER`.

#### GET `/users`

Parámetro de consulta opcional:

| Parámetro | Tipo | Descripción |
|---|---|---|
| `role` | Role | Filtrar usuarios por rol |

Roles disponibles: `USER`, `EMPLOYEE`, `ADMIN`, `ADMIN_MASTER`.

Ejemplo:

```http
GET /users?role=EMPLOYEE
```

#### PATCH `/users/me`

Actualiza el perfil del usuario autenticado.

Cuerpo de solicitud: `UpdateUserRequest`

```json
{
  "name": "John",
  "lastname": "Doe",
  "email": "john.doe@example.com",
  "password": "newpassword123"
}
```

Todos los campos son opcionales, pero debe proporcionarse al menos uno.

Este endpoint no permite cambiar el rol ni el estado activo del usuario.

#### PATCH `/users/{id}`

Actualiza información administrativa de otro usuario.

Cuerpo de solicitud: `UpdateAdministrativeUserRequest`

```json
{
  "name": "Jane",
  "role": "EMPLOYEE",
  "active": true
}
```

Todos los campos son opcionales, pero debe proporcionarse al menos uno.

Restricciones administrativas:
- `ADMIN_MASTER` no puede modificarse mediante este endpoint.
- Un `ADMIN` normal no puede modificar otra cuenta `ADMIN`.
- Solamente `ADMIN_MASTER` puede asignar el rol `ADMIN` o modificar una cuenta `ADMIN`.
- No se puede asignar `ADMIN_MASTER` mediante este endpoint.

### 5. Préstamos

Todos los endpoints de préstamos requieren autenticación.

| Método | Endpoint | Descripción | Acceso |
|---|---|---|---|
| POST | `/loans` | Crear un préstamo | USER, EMPLOYEE, ADMIN, ADMIN_MASTER |
| PATCH | `/loans/{id}` | Registrar la devolución de un préstamo | Autenticado; se aplican restricciones de propiedad y rol |
| GET | `/loans/my/loans` | Consultar los préstamos del usuario autenticado | USER |
| GET | `/loans` | Buscar y paginar préstamos | ADMIN, EMPLOYEE, ADMIN_MASTER |

#### POST `/loans`

Cuerpo de solicitud: `CreateLoanRequest`

```json
{
  "bookId": 1,
  "userId": 5
}
```

- `bookId` es obligatorio y debe ser positivo.
- `userId` es opcional para un usuario `USER`.
- Un `USER` solamente puede crear préstamos para sí mismo.
- Los roles administrativos deben proporcionar el ID del usuario que recibirá el préstamo.
- Solamente los usuarios activos con rol `USER` pueden recibir préstamos.
- El libro debe estar activo y tener copias disponibles.
- Un usuario no puede tener otro préstamo activo del mismo libro.
- El servicio calcula un período de préstamo de 14 días.

Respuesta exitosa: `201 Created`, con un objeto `LoanResponse`.

#### GET `/loans/my/loans`

Devuelve los préstamos pertenecientes al usuario `USER` autenticado.

Respuesta: una lista de objetos `LoanResponse`.

#### GET `/loans`

Busca préstamos utilizando filtros opcionales y paginación de Spring Data.

Parámetros de `LoanSearchRequest`:

| Parámetro | Tipo | Descripción |
|---|---|---|
| `userId` | Long | Filtrar por ID del usuario |
| `bookId` | Long | Filtrar por ID del libro |
| `from` | LocalDate | Fecha inicial del filtro |
| `to` | LocalDate | Fecha final del filtro |

La paginación se proporciona mediante Spring Data `Pageable`.

Ejemplo:

```http
GET /loans?userId=5&bookId=1&page=0&size=10
```

Respuesta: un objeto paginado `Page<LoanResponse>`.

#### PATCH `/loans/{id}`

Registra la devolución de un préstamo.

- Un `USER` solamente puede devolver sus propios préstamos.
- Los roles administrativos pueden devolver préstamos pertenecientes a otros usuarios.
- Un préstamo que ya fue devuelto no puede devolverse nuevamente.
- La cantidad de copias disponibles del libro se actualiza al registrar la devolución.

Respuesta: `LoanResponse` actualizado.

### 6. DTOs de respuesta

#### BookResponse

| Campo | Tipo |
|---|---|
| `id` | Long |
| `title` | String |
| `isbn` | String |
| `publicationDate` | LocalDate |
| `language` | Language |
| `pages` | Integer |
| `totalCopies` | Integer |
| `availableCopies` | Integer |

#### UserResponse

| Campo | Tipo |
|---|---|
| `id` | Long |
| `name` | String |
| `lastname` | String |
| `email` | String |
| `role` | Role |
| `active` | Boolean |

#### LoanResponse

| Campo | Tipo |
|---|---|
| `loanId` | Long |
| `bookId` | Long |
| `userId` | Long |
| `userEmail` | String |
| `loanDate` | LocalDate |
| `dueDate` | LocalDate |
| `returnDate` | LocalDate |

### 7. Códigos de estado HTTP

Los siguientes códigos son relevantes para la API:

| Código | Significado |
|---|---|
| 200 | OK — Solicitud completada correctamente |
| 201 | Created — Recurso creado correctamente |
| 204 | No Content — Operación completada sin cuerpo de respuesta |
| 400 | Bad Request — Solicitud inválida o error de validación |
| 401 | Unauthorized — Autenticación ausente o inválida |
| 403 | Forbidden — El usuario autenticado no tiene permisos |
| 404 | Not Found — El recurso solicitado no existe |

El cuerpo exacto de las respuestas de error depende del manejo de excepciones de la aplicación.
