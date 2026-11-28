# Security Documentation

# English

## 1. Overview

The Library Management System uses Spring Security and JSON Web Tokens (JWT) to authenticate users and control access to protected resources.

The security implementation is based on:

- JWT-based authentication.
- Role-based access control (RBAC).
- Password hashing with BCrypt.
- Request filtering and authentication through Spring Security.
- Method-level authorization using `@PreAuthorize`.
- Additional business-level authorization checks in service classes.
- Database-level protection for the `ADMIN_MASTER` account.

The backend is responsible for enforcing security rules. Frontend restrictions are not considered a replacement for backend authorization.

## 2. User Roles

The application defines four roles:

| Role | Description |
|---|---|
| USER | Standard library user. |
| EMPLOYEE | Library employee with operational permissions. |
| ADMIN | Administrator with administrative permissions subject to restrictions. |
| ADMIN_MASTER | Master administrator with exclusive administrative privileges. |

Roles are defined in the `Role` enum and converted into Spring Security authorities using the `ROLE_` prefix.

## 3. Authentication

### 3.1 Login

The authentication process is implemented through:

- `AuthController`
- `AuthService`
- `AuthenticationManager`
- `CustomUserDetailsService`
- `CustomUserDetails`
- `JwtService`

The login endpoint is:

`POST /auth/login`

The process follows these steps:

1. The client submits an email and password.
2. The email is normalized before authentication.
3. Spring Security validates the credentials through `AuthenticationManager`.
4. `CustomUserDetailsService` retrieves the user from PostgreSQL.
5. `CustomUserDetails` adapts the application user to Spring Security's `UserDetails` interface.
6. BCrypt is used to verify the submitted password.
7. If authentication succeeds, `JwtService` generates a signed JWT.
8. The backend returns the token to the client.

### 3.2 JWT Generation

The `JwtService` generates tokens containing:

- Subject: the authenticated user's email.
- Issued-at timestamp.
- Expiration timestamp.
- Digital signature.

The signing key is obtained from the `jwt.secret` configuration property and decoded from Base64.

The expiration period is configured through `jwt.expiration`.

The application currently uses a JWT expiration value of 3,600,000 milliseconds (one hour).

The JWT is signed using an HMAC key.

### 3.3 Authenticated User Information

The endpoint:

`GET /auth/me`

Returns the authenticated user's email and role.

The role is obtained from the current Spring Security authentication authorities.

## 4. JWT Request Filtering

The `JwtAuthenticationFilter` extends `OncePerRequestFilter` and processes incoming requests.

The filter performs the following operations:

1. Reads the `Authorization` HTTP header.
2. Checks whether the header contains the `Bearer` prefix.
3. Extracts the JWT.
4. Reads and verifies the token through `JwtService`.
5. Extracts the email stored in the token subject.
6. Loads the corresponding user from the database.
7. Checks whether the account is enabled.
8. Creates the Spring Security authentication object using the user's current authorities.
9. Stores the authentication in `SecurityContextHolder`.
10. Continues the request through the filter chain.

The filter excludes the public Swagger and OpenAPI documentation paths from JWT processing.

The user's authorities are loaded from the database rather than being taken from a role claim in the JWT.

The `CustomUserDetails.isEnabled()` method uses the account's `active` property. Inactive accounts cannot continue through the authentication filter.

## 5. Password Security

The application uses `BCryptPasswordEncoder` as its password encoder.

Passwords are encoded before being stored in the database.

BCrypt is also used by Spring Security during login to verify submitted passwords against their stored hashes.

Passwords are not returned in the user response DTO.

## 6. Authorization and Access Control

### 6.1 Request-Level Security

The main configuration is defined in `SecurityConfig`.

The following paths are publicly accessible:

| Endpoint | Access |
|---|---|
| `/auth/**` | Public |
| `POST /users` | Public |
| Swagger UI and OpenAPI documentation | Public |

All other requests require authentication.

### 6.2 Method-Level Security

The application enables method-level security using:

`@EnableMethodSecurity`

Controllers use `@PreAuthorize` to restrict operations according to user roles.

Additional authorization rules are implemented inside service classes when access depends on the target resource or business conditions.

### 6.3 Books Permissions

| Operation | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| List books | Yes | Yes | Yes | Yes |
| Consult a book | Yes | Yes | Yes | Yes |
| Create a book | No | Yes | Yes | Yes |
| Update a book | No | Yes | Yes | Yes |
| Delete a book | No | Yes | Yes | Yes |

All book endpoints require authentication. The read operations do not impose an additional role restriction.

### 6.4 Loans Permissions

| Operation | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| Create a loan | Yes | Yes | Yes | Yes |
| Consult own loans | Yes | No | No | No |
| Search all loans | No | Yes | Yes | Yes |
| Return own loan | Yes | Yes | Yes | Yes |
| Return another user's loan | No | Yes | Yes | Yes |

Additional rules:

- A `USER` can only create a loan for themselves.
- Administrative and employee roles can create loans for another user when a valid user identifier is provided.
- The `GET /loans/my/loans` endpoint is restricted to `USER`.
- The `GET /loans` search endpoint is restricted to `EMPLOYEE`, `ADMIN`, and `ADMIN_MASTER`.
- Loan return permissions are checked inside `LoanService`. A `USER` can only return their own loan, while staff roles can return loans belonging to other users.

### 6.5 Users Permissions

| Operation | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| Register a normal user | Yes, public | Yes, public | Yes, public | Yes, public |
| Create administrative users | No | No | No | Yes |
| List users | No | Yes | Yes | Yes |
| Consult a user by ID | No | Yes | Yes | Yes |
| Update own profile | Yes | Yes | Yes | Yes |
| Administratively update another user | No | No | Yes, restricted | Yes, restricted |

Additional administrative restrictions:

- Only `ADMIN_MASTER` can create `ADMIN` and `EMPLOYEE` accounts through `POST /users/admin`.
- Normal registration always creates a `USER` account.
- `EMPLOYEE` cannot administratively modify other users.
- `ADMIN` can modify eligible non-administrative accounts but cannot modify another `ADMIN` account.
- Only `ADMIN_MASTER` can modify `ADMIN` accounts or assign the `ADMIN` role.
- The `ADMIN_MASTER` role cannot be assigned through the administrative update operation.
- The `ADMIN_MASTER` account cannot be modified through the administrative user update operation.

## 7. ADMIN_MASTER Protection

The master administrator is a special account initialized by `DataInitializer` when the application starts.

Its credentials are provided through configuration properties:

- `admin.master.email`
- `admin.master.password`

The initializer:

1. Validates that the configured email and password are present.
2. Checks how many `ADMIN_MASTER` accounts exist.
3. Stops startup if more than one master account is found.
4. Stops startup if the existing master account is inactive.
5. Checks that the configured email is not already assigned to another account.
6. Creates the master account if one does not exist.
7. Encodes its password using BCrypt.

The database provides additional protection through:

- A unique partial index that allows only one `ADMIN_MASTER`.
- An update trigger that prevents changing the master's role or deactivating the account.
- A delete trigger that prevents deleting the master account.

These protections complement the backend authorization rules.

## 8. HTTP Security Responses

The security configuration defines the following responses:

| HTTP Status | Meaning |
|---|---|
| 401 Unauthorized | The request does not have valid authentication. |
| 403 Forbidden | The authenticated user does not have sufficient permissions. |

The application also configures CORS using its dedicated `CorsConfig` configuration.

CSRF protection is disabled in `SecurityConfig` because the application uses JWT-based authentication.

## 9. Security Configuration

The main security-related components are:

| Component | Responsibility |
|---|---|
| `SecurityConfig` | Configures Spring Security, public routes, authentication requirements and authorization handling. |
| `JwtAuthenticationFilter` | Processes JWTs in incoming requests. |
| `JwtService` | Generates and verifies JWTs. |
| `CustomUserDetails` | Adapts the application user to Spring Security. |
| `CustomUserDetailsService` | Retrieves users from the database. |
| `AuthController` | Exposes authentication endpoints. |
| `AuthService` | Handles login and token generation. |
| `DataInitializer` | Creates and verifies the master administrator. |
| `PasswordEncoder` | Encodes passwords using BCrypt. |

---

# Documentación de Seguridad

# Español

## 1. Descripción general

El Library Management System utiliza Spring Security y JSON Web Tokens (JWT) para autenticar usuarios y controlar el acceso a los recursos protegidos.

La implementación de seguridad se basa en:

- Autenticación mediante JWT.
- Control de acceso basado en roles (RBAC).
- Hash de contraseñas mediante BCrypt.
- Filtrado de solicitudes y autenticación mediante Spring Security.
- Autorización a nivel de métodos mediante `@PreAuthorize`.
- Validaciones adicionales de autorización en las clases Service.
- Protección de la cuenta `ADMIN_MASTER` a nivel de base de datos.

El backend es responsable de aplicar las reglas de seguridad. Las restricciones del frontend no sustituyen la autorización del backend.

## 2. Roles de usuario

La aplicación define cuatro roles:

| Rol | Descripción |
|---|---|
| USER | Usuario estándar de la biblioteca. |
| EMPLOYEE | Empleado de la biblioteca con permisos operativos. |
| ADMIN | Administrador con permisos administrativos sujetos a restricciones. |
| ADMIN_MASTER | Administrador maestro con privilegios administrativos exclusivos. |

Los roles están definidos en el enum `Role` y se convierten en autoridades de Spring Security utilizando el prefijo `ROLE_`.

## 3. Autenticación

### 3.1 Inicio de sesión

El proceso de autenticación está implementado mediante:

- `AuthController`
- `AuthService`
- `AuthenticationManager`
- `CustomUserDetailsService`
- `CustomUserDetails`
- `JwtService`

El endpoint de inicio de sesión es:

`POST /auth/login`

El proceso sigue estos pasos:

1. El cliente envía un correo electrónico y una contraseña.
2. El correo se normaliza antes de la autenticación.
3. Spring Security valida las credenciales mediante `AuthenticationManager`.
4. `CustomUserDetailsService` recupera el usuario desde PostgreSQL.
5. `CustomUserDetails` adapta el usuario de la aplicación a la interfaz `UserDetails` de Spring Security.
6. BCrypt se utiliza para verificar la contraseña enviada.
7. Si la autenticación es correcta, `JwtService` genera un JWT firmado.
8. El backend devuelve el token al cliente.

### 3.2 Generación del JWT

El `JwtService` genera tokens que contienen:

- Subject: correo electrónico del usuario autenticado.
- Fecha y hora de emisión.
- Fecha y hora de expiración.
- Firma digital.

La clave de firma se obtiene de la propiedad de configuración `jwt.secret` y se decodifica desde Base64.

El tiempo de expiración se configura mediante `jwt.expiration`.

Actualmente, la aplicación utiliza un tiempo de expiración de 3.600.000 milisegundos (una hora).

El JWT se firma mediante una clave HMAC.

### 3.3 Información del usuario autenticado

El endpoint:

`GET /auth/me`

Devuelve el correo electrónico y el rol del usuario autenticado.

El rol se obtiene de las autoridades de la autenticación actual de Spring Security.

## 4. Filtrado de solicitudes JWT

El `JwtAuthenticationFilter` extiende `OncePerRequestFilter` y procesa las solicitudes entrantes.

El filtro realiza las siguientes operaciones:

1. Lee el encabezado HTTP `Authorization`.
2. Comprueba si el encabezado contiene el prefijo `Bearer`.
3. Extrae el JWT.
4. Lee y verifica el token mediante `JwtService`.
5. Extrae el correo electrónico almacenado en el subject del token.
6. Busca el usuario correspondiente en la base de datos.
7. Comprueba que la cuenta esté habilitada.
8. Crea el objeto de autenticación de Spring Security utilizando las autoridades actuales del usuario.
9. Guarda la autenticación en `SecurityContextHolder`.
10. Continúa con el procesamiento de la solicitud mediante la cadena de filtros.

El filtro excluye las rutas públicas de Swagger y OpenAPI del procesamiento JWT.

Las autoridades del usuario se cargan desde la base de datos y no se obtienen de una declaración de rol dentro del JWT.

El método `CustomUserDetails.isEnabled()` utiliza la propiedad `active` de la cuenta. Las cuentas inactivas no pueden continuar a través del filtro de autenticación.

## 5. Seguridad de las contraseñas

La aplicación utiliza `BCryptPasswordEncoder` como codificador de contraseñas.

Las contraseñas se codifican antes de almacenarse en la base de datos.

BCrypt también es utilizado por Spring Security durante el inicio de sesión para verificar las contraseñas enviadas contra los hashes almacenados.

Las contraseñas no se devuelven en los DTO de respuesta de usuarios.

## 6. Autorización y control de acceso

### 6.1 Seguridad a nivel de solicitudes

La configuración principal se encuentra en `SecurityConfig`.

Las siguientes rutas son accesibles públicamente:

| Endpoint | Acceso |
|---|---|
| `/auth/**` | Público |
| `POST /users` | Público |
| Swagger UI y documentación OpenAPI | Público |

Todas las demás solicitudes requieren autenticación.

### 6.2 Seguridad a nivel de métodos

La aplicación habilita la seguridad a nivel de métodos mediante:

`@EnableMethodSecurity`

Los controladores utilizan `@PreAuthorize` para restringir operaciones según los roles de los usuarios.

También existen reglas adicionales de autorización dentro de las clases Service cuando el acceso depende del recurso solicitado o de condiciones del negocio.

### 6.3 Permisos de Books (Libros)

| Operación | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| Listar libros | Sí | Sí | Sí | Sí |
| Consultar un libro | Sí | Sí | Sí | Sí |
| Crear un libro | No | Sí | Sí | Sí |
| Modificar un libro | No | Sí | Sí | Sí |
| Eliminar un libro | No | Sí | Sí | Sí |

Todos los endpoints de libros requieren autenticación. Las operaciones de lectura no imponen una restricción adicional por rol.

### 6.4 Permisos de Loans (Préstamos)

| Operación | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| Crear un préstamo | Sí | Sí | Sí | Sí |
| Consultar préstamos propios | Sí | No | No | No |
| Buscar todos los préstamos | No | Sí | Sí | Sí |
| Devolver un préstamo propio | Sí | Sí | Sí | Sí |
| Devolver el préstamo de otro usuario | No | Sí | Sí | Sí |

Reglas adicionales:

- Un `USER` solamente puede crear préstamos para sí mismo.
- Los roles administrativos y de empleado pueden crear préstamos para otro usuario cuando se proporciona un identificador válido.
- El endpoint `GET /loans/my/loans` está restringido a `USER`.
- El endpoint de búsqueda `GET /loans` está restringido a `EMPLOYEE`, `ADMIN` y `ADMIN_MASTER`.
- Los permisos para devolver préstamos se comprueban dentro de `LoanService`. Un `USER` solamente puede devolver sus propios préstamos, mientras que los roles de personal pueden devolver préstamos de otros usuarios.

### 6.5 Permisos de Users (Usuarios)

| Operación | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---|---|---|---|
| Registrar un usuario normal | Sí, público | Sí, público | Sí, público | Sí, público |
| Crear usuarios administrativos | No | No | No | Sí |
| Listar usuarios | No | Sí | Sí | Sí |
| Consultar usuario por ID | No | Sí | Sí | Sí |
| Modificar perfil propio | Sí | Sí | Sí | Sí |
| Modificar administrativamente otro usuario | No | No | Sí, restringido | Sí, restringido |

Restricciones administrativas adicionales:

- Solamente `ADMIN_MASTER` puede crear cuentas `ADMIN` y `EMPLOYEE` mediante `POST /users/admin`.
- El registro normal siempre crea una cuenta con rol `USER`.
- `EMPLOYEE` no puede modificar administrativamente a otros usuarios.
- `ADMIN` puede modificar cuentas no administrativas elegibles, pero no puede modificar otra cuenta `ADMIN`.
- Solamente `ADMIN_MASTER` puede modificar cuentas `ADMIN` o asignar el rol `ADMIN`.
- El rol `ADMIN_MASTER` no puede asignarse mediante la operación de actualización administrativa.
- La cuenta `ADMIN_MASTER` no puede modificarse mediante la operación de actualización administrativa de usuarios.

## 7. Protección del ADMIN_MASTER

El administrador maestro es una cuenta especial inicializada por `DataInitializer` cuando se inicia la aplicación.

Sus credenciales se proporcionan mediante las propiedades de configuración:

- `admin.master.email`
- `admin.master.password`

El inicializador:

1. Valida que el correo y la contraseña configurados estén presentes.
2. Comprueba cuántas cuentas `ADMIN_MASTER` existen.
3. Detiene el inicio de la aplicación si encuentra más de una cuenta maestra.
4. Detiene el inicio si la cuenta maestra existente está inactiva.
5. Comprueba que el correo configurado no esté asignado a otra cuenta.
6. Crea la cuenta maestra si todavía no existe.
7. Codifica su contraseña mediante BCrypt.

La base de datos proporciona protección adicional mediante:

- Un índice único parcial que permite una sola cuenta `ADMIN_MASTER`.
- Un trigger de actualización que impide cambiar el rol del administrador maestro o desactivar su cuenta.
- Un trigger de eliminación que impide eliminar la cuenta maestra.

Estas protecciones complementan las reglas de autorización del backend.

## 8. Respuestas HTTP de seguridad

La configuración de seguridad define las siguientes respuestas:

| Código HTTP | Significado |
|---|---|
| 401 Unauthorized | La solicitud no tiene una autenticación válida. |
| 403 Forbidden | El usuario autenticado no tiene permisos suficientes. |

La aplicación también configura CORS mediante su configuración específica `CorsConfig`.

La protección CSRF está deshabilitada en `SecurityConfig` porque la aplicación utiliza autenticación mediante JWT.

## 9. Componentes de configuración de seguridad

| Componente | Responsabilidad |
|---|---|
| `SecurityConfig` | Configura Spring Security, rutas públicas, requisitos de autenticación y manejo de autorización. |
| `JwtAuthenticationFilter` | Procesa los JWT de las solicitudes entrantes. |
| `JwtService` | Genera y verifica los JWT. |
| `CustomUserDetails` | Adapta el usuario de la aplicación a Spring Security. |
| `CustomUserDetailsService` | Recupera usuarios desde la base de datos. |
| `AuthController` | Expone los endpoints de autenticación. |
| `AuthService` | Gestiona el inicio de sesión y la generación de tokens. |
| `DataInitializer` | Crea y verifica el administrador maestro. |
| `PasswordEncoder` | Codifica las contraseñas utilizando BCrypt. |