# Testing Strategy and Test Plan / Estrategia y plan de pruebas

## English

### 1. Purpose

This document defines the testing strategy for the Library Management System.

The objective is to verify that the main application features work correctly, that role-based permissions are enforced, and that application data remains consistent.

Testing covers:

- Authentication and authorization.
- User management.
- Book management.
- Loan management.
- Database integrity.
- Frontend and backend integration.
- Error handling.

### 2. Testing Approach

The project uses a combination of manual functional testing and API testing.

| Testing type | Purpose | Tool |
|---|---|---|
| Manual functional testing | Verify application features through the user interface | Web browser |
| API testing | Verify REST endpoints, requests, responses and permissions | Postman |
| Database validation | Verify stored data and relationships | PostgreSQL / SQL |
| Integration testing | Verify communication between frontend and backend | Angular + Spring Boot |
| Automated backend testing | Verify service rules and book filters through code | JUnit, Mockito, Spring Boot Test and H2 |

**Current testing status:** The backend contains 70 automated tests in five classes:

| Test class | Tests | Scope |
|---|---:|---|
| `UserServiceTest` | 29 | User rules and role restrictions (unit tests with Mockito) |
| `LoanServiceTest` | 22 | Loan and return rules (unit tests with Mockito) |
| `BookServiceTest` | 12 | Book rules (unit tests with Mockito) |
| `BookSpecificationTest` | 6 | Book search filters (`@DataJpaTest`) |
| `LibraryManagementSystemApplicationTests` | 1 | Application context startup |

REST controllers and the JWT filter do not have automated tests yet. Frontend specifications mainly verify that components and services can be created.

### 3. Test Environment

The application should be running with the following components:

| Component | Local address / configuration |
|---|---|
| Frontend | `http://localhost:4200` |
| Backend | `http://localhost:8080` |
| Database | PostgreSQL 17 |
| Database name | `library_db` |
| API testing | Postman |

Before testing:

1. Start the PostgreSQL container.
2. Start the Spring Boot backend.
3. Start the Angular frontend.
4. Confirm that the database connection is successful.
5. Prepare test accounts with the required roles.

### 4. Authentication Tests

| ID | Test case | Expected result |
|---|---|---|
| AUTH-01 | Log in with valid credentials | Authentication succeeds and a JWT is returned |
| AUTH-02 | Log in with an incorrect password | Authentication is rejected |
| AUTH-03 | Access a protected route without a token | Access is rejected |
| AUTH-04 | Access a protected route with an invalid or expired token | Authentication is rejected |
| AUTH-05 | Refresh the application while authenticated with a valid token | The session is restored according to the application implementation |
| AUTH-06 | Log out | The local session is cleared |

### 5. User Management Tests

| ID | Test case | Expected result |
|---|---|---|
| USER-01 | Register a new user | Account is created with the `USER` role |
| USER-02 | Register using an existing email | Registration is rejected |
| USER-03 | Create an administrative account as `ADMIN_MASTER` | Account is created with the requested permitted role |
| USER-04 | Attempt administrative account creation as a regular `ADMIN` | Access is rejected |
| USER-05 | List users with an authorized role | User list is returned |
| USER-06 | Attempt to list users as `USER` | Access is rejected |
| USER-07 | Update the authenticated user's own profile | Permitted profile fields are updated |
| USER-08 | Attempt to change the user's own role through profile update | Role remains unchanged |
| USER-09 | Attempt to modify an `ADMIN_MASTER` account | Operation is rejected |
| USER-10 | Attempt to modify another `ADMIN` as a regular `ADMIN` | Operation is rejected |

### 6. Book Management Tests

| ID | Test case | Expected result |
|---|---|---|
| BOOK-01 | Create a book with valid information as authorized staff | Book is created |
| BOOK-02 | Create a book with an invalid ISBN | Validation rejects the request |
| BOOK-03 | Create a book with an invalid page count | Validation rejects the request |
| BOOK-04 | Create a book with a future publication date | Validation rejects the request |
| BOOK-05 | List books as an authenticated user | Available book records are returned |
| BOOK-06 | Filter books by title | Matching books are returned |
| BOOK-07 | Filter books by ISBN | Matching books are returned |
| BOOK-08 | Filter books by language | Matching books are returned |
| BOOK-09 | Update a book as authorized staff | Book information is updated |
| BOOK-10 | Attempt to create, update or delete a book as `USER` | Operation is rejected |
| BOOK-11 | Logically delete a book as authorized staff | Book is marked inactive according to the application logic |

### 7. Loan Management Tests

| ID | Test case | Expected result |
|---|---|---|
| LOAN-01 | Create a loan for the authenticated user | Loan is created |
| LOAN-02 | Create a loan for another user as `USER` | Operation is rejected |
| LOAN-03 | Create a loan for another user as authorized staff | Loan is created if business rules are satisfied |
| LOAN-04 | Create a loan when no copies are available | Operation is rejected |
| LOAN-05 | Create another active loan for the same book and user | Operation is rejected |
| LOAN-06 | Request the authenticated user's loans | Only the user's own loans are returned |
| LOAN-07 | Search all loans as authorized staff | Matching loans are returned |
| LOAN-08 | Return an active loan as its owner | Return is registered |
| LOAN-09 | Return another user's loan as `USER` | Operation is rejected |
| LOAN-10 | Return an already returned loan | Operation is rejected |
| LOAN-11 | Verify book availability after a return | Available-copy count is updated |

### 8. Role and Permission Tests

The following matrix summarizes the intended access behavior.

| Operation | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---:|---:|---:|---:|
| View books | Yes | Yes | Yes | Yes |
| Create books | No | Yes | Yes | Yes |
| Update books | No | Yes | Yes | Yes |
| Delete books | No | Yes | Yes | Yes |
| Create own loan | Yes | Yes | Yes | Yes |
| View own loans | Yes | Yes | Yes | Yes |
| Search all loans | No | Yes | Yes | Yes |
| Register loan return | Own loans | Yes | Yes | Yes |
| List users | No | Yes | Yes | Yes |
| Update own profile | Yes | Yes | Yes | Yes |
| Create administrative users | No | No | No | Yes |

Administrative user modifications are subject to additional restrictions enforced by the backend service.

The `ADMIN_MASTER` account is protected against modification, deactivation and deletion through database-level safeguards.

### 9. Database Integrity Tests

Verify the following conditions directly in PostgreSQL:

1. User email addresses remain unique.
2. Book and user references in loans point to existing records.
3. Available book copies are updated when loans are created and returned.
4. The `ADMIN_MASTER` role remains unique.
5. The master account cannot be downgraded or deactivated through ordinary database operations.
6. The master account cannot be deleted through ordinary database operations.

Database-level protections should be tested in a controlled environment, preferably using transactions and a backup.

### 10. Test Results Record

Record the result of each executed test.

| Test ID | Result | Notes |
|---|---|---|
| Example: AUTH-01 | Passed / Failed / Not executed | Add observations |
| Example: BOOK-01 | Passed / Failed / Not executed | Add observations |
| Example: LOAN-01 | Passed / Failed / Not executed | Add observations |

Do not mark a test as passed until its expected result has been verified.

### 11. Future Improvements

The following improvements can be considered for future versions:

- Add automated tests for REST controllers and JWT authentication.
- Add Spring Boot integration tests.
- Add repository tests for database queries.
- Add Angular component and service tests.
- Add automated API regression tests.
- Integrate tests into a continuous integration pipeline.

---

## Español

### 1. Propósito

Este documento define la estrategia de pruebas del Library Management System.

El objetivo es verificar que las funcionalidades principales funcionen correctamente, que los permisos basados en roles se cumplan y que los datos de la aplicación mantengan su integridad.

Las pruebas cubren:

- Autenticación y autorización.
- Gestión de usuarios.
- Gestión de libros.
- Gestión de préstamos.
- Integridad de la base de datos.
- Integración entre frontend y backend.
- Manejo de errores.

### 2. Enfoque de pruebas

El proyecto utiliza una combinación de pruebas funcionales manuales y pruebas de API.

| Tipo de prueba | Propósito | Herramienta |
|---|---|---|
| Pruebas funcionales manuales | Verificar las funcionalidades mediante la interfaz | Navegador web |
| Pruebas de API | Verificar endpoints REST, solicitudes, respuestas y permisos | Postman |
| Validación de base de datos | Verificar datos almacenados y relaciones | PostgreSQL / SQL |
| Pruebas de integración | Verificar la comunicación entre frontend y backend | Angular + Spring Boot |
| Pruebas automatizadas del backend | Verificar reglas de servicio y filtros de libros mediante código | JUnit, Mockito, Spring Boot Test y H2 |

**Estado actual de las pruebas:** El backend contiene 70 pruebas automatizadas en cinco clases:

| Clase de prueba | Pruebas | Alcance |
|---|---:|---|
| `UserServiceTest` | 29 | Reglas de usuarios y restricciones por rol (unitarias con Mockito) |
| `LoanServiceTest` | 22 | Reglas de préstamos y devoluciones (unitarias con Mockito) |
| `BookServiceTest` | 12 | Reglas de libros (unitarias con Mockito) |
| `BookSpecificationTest` | 6 | Filtros de búsqueda de libros (`@DataJpaTest`) |
| `LibraryManagementSystemApplicationTests` | 1 | Arranque del contexto de la aplicación |

Los controladores REST y el filtro JWT todavía no tienen pruebas automatizadas. Las especificaciones del frontend verifican principalmente que los componentes y servicios se puedan crear.

### 3. Entorno de pruebas

La aplicación debe estar ejecutándose con los siguientes componentes:

| Componente | Dirección / configuración local |
|---|---|
| Frontend | `http://localhost:4200` |
| Backend | `http://localhost:8080` |
| Base de datos | PostgreSQL 17 |
| Nombre de la base de datos | `library_db` |
| Pruebas de API | Postman |

Antes de realizar las pruebas:

1. Inicia el contenedor de PostgreSQL.
2. Inicia el backend Spring Boot.
3. Inicia el frontend Angular.
4. Confirma que la conexión con la base de datos sea exitosa.
5. Prepara cuentas de prueba con los roles necesarios.

### 4. Pruebas de autenticación

| ID | Caso de prueba | Resultado esperado |
|---|---|---|
| AUTH-01 | Iniciar sesión con credenciales válidas | La autenticación es exitosa y se devuelve un JWT |
| AUTH-02 | Iniciar sesión con una contraseña incorrecta | La autenticación es rechazada |
| AUTH-03 | Acceder a una ruta protegida sin token | El acceso es rechazado |
| AUTH-04 | Acceder a una ruta protegida con token inválido o vencido | La autenticación es rechazada |
| AUTH-05 | Actualizar la aplicación mientras existe una sesión con token válido | La sesión se recupera según la implementación |
| AUTH-06 | Cerrar sesión | La sesión local se limpia |

### 5. Pruebas de gestión de usuarios

| ID | Caso de prueba | Resultado esperado |
|---|---|---|
| USER-01 | Registrar un usuario nuevo | La cuenta se crea con el rol `USER` |
| USER-02 | Registrar un correo que ya existe | El registro es rechazado |
| USER-03 | Crear una cuenta administrativa como `ADMIN_MASTER` | La cuenta se crea con el rol permitido solicitado |
| USER-04 | Intentar crear una cuenta administrativa como `ADMIN` normal | El acceso es rechazado |
| USER-05 | Listar usuarios con un rol autorizado | Se devuelve la lista de usuarios |
| USER-06 | Intentar listar usuarios como `USER` | El acceso es rechazado |
| USER-07 | Actualizar el perfil propio | Se actualizan los campos permitidos |
| USER-08 | Intentar cambiar el rol mediante la actualización del perfil propio | El rol permanece sin cambios |
| USER-09 | Intentar modificar una cuenta `ADMIN_MASTER` | La operación es rechazada |
| USER-10 | Intentar modificar otro `ADMIN` como `ADMIN` normal | La operación es rechazada |

### 6. Pruebas de gestión de libros

| ID | Caso de prueba | Resultado esperado |
|---|---|---|
| BOOK-01 | Crear un libro con información válida como personal autorizado | El libro se crea |
| BOOK-02 | Crear un libro con ISBN inválido | La validación rechaza la solicitud |
| BOOK-03 | Crear un libro con cantidad de páginas inválida | La validación rechaza la solicitud |
| BOOK-04 | Crear un libro con fecha de publicación futura | La validación rechaza la solicitud |
| BOOK-05 | Consultar libros como usuario autenticado | Se devuelven los libros disponibles |
| BOOK-06 | Filtrar libros por título | Se devuelven los libros coincidentes |
| BOOK-07 | Filtrar libros por ISBN | Se devuelven los libros coincidentes |
| BOOK-08 | Filtrar libros por idioma | Se devuelven los libros coincidentes |
| BOOK-09 | Modificar un libro como personal autorizado | La información del libro se actualiza |
| BOOK-10 | Intentar crear, modificar o eliminar un libro como `USER` | La operación es rechazada |
| BOOK-11 | Eliminar lógicamente un libro como personal autorizado | El libro queda marcado como inactivo según la lógica de la aplicación |

### 7. Pruebas de gestión de préstamos

| ID | Caso de prueba | Resultado esperado |
|---|---|---|
| LOAN-01 | Crear un préstamo para el usuario autenticado | El préstamo se crea |
| LOAN-02 | Crear un préstamo para otro usuario como `USER` | La operación es rechazada |
| LOAN-03 | Crear un préstamo para otro usuario como personal autorizado | El préstamo se crea si cumple las reglas de negocio |
| LOAN-04 | Crear un préstamo cuando no hay copias disponibles | La operación es rechazada |
| LOAN-05 | Crear otro préstamo activo del mismo libro para el mismo usuario | La operación es rechazada |
| LOAN-06 | Consultar los préstamos del usuario autenticado | Se devuelven únicamente sus propios préstamos |
| LOAN-07 | Buscar todos los préstamos como personal autorizado | Se devuelven los préstamos coincidentes |
| LOAN-08 | Devolver un préstamo activo como su propietario | La devolución se registra |
| LOAN-09 | Devolver el préstamo de otro usuario como `USER` | La operación es rechazada |
| LOAN-10 | Intentar devolver un préstamo ya devuelto | La operación es rechazada |
| LOAN-11 | Verificar la disponibilidad del libro después de una devolución | Se actualiza la cantidad de copias disponibles |

### 8. Pruebas de roles y permisos

La siguiente matriz resume el comportamiento de acceso esperado.

| Operación | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|---:|---:|---:|---:|
| Consultar libros | Sí | Sí | Sí | Sí |
| Crear libros | No | Sí | Sí | Sí |
| Modificar libros | No | Sí | Sí | Sí |
| Eliminar libros | No | Sí | Sí | Sí |
| Crear préstamo propio | Sí | Sí | Sí | Sí |
| Consultar préstamos propios | Sí | Sí | Sí | Sí |
| Buscar todos los préstamos | No | Sí | Sí | Sí |
| Registrar devolución | Propios | Sí | Sí | Sí |
| Listar usuarios | No | Sí | Sí | Sí |
| Modificar perfil propio | Sí | Sí | Sí | Sí |
| Crear usuarios administrativos | No | No | No | Sí |

Las modificaciones administrativas de usuarios están sujetas a restricciones adicionales aplicadas por el servicio backend.

La cuenta `ADMIN_MASTER` está protegida contra modificaciones, desactivación y eliminación mediante mecanismos de protección a nivel de base de datos.

### 9. Pruebas de integridad de la base de datos

Verifica directamente en PostgreSQL las siguientes condiciones:

1. Los correos electrónicos de los usuarios permanecen únicos.
2. Las referencias a libros y usuarios en los préstamos apuntan a registros existentes.
3. La cantidad de copias disponibles se actualiza al crear y devolver préstamos.
4. El rol `ADMIN_MASTER` permanece único.
5. La cuenta maestra no puede degradarse ni desactivarse mediante operaciones normales de base de datos.
6. La cuenta maestra no puede eliminarse mediante operaciones normales de base de datos.

Las protecciones a nivel de base de datos deben probarse en un entorno controlado, preferiblemente utilizando transacciones y un respaldo.

### 10. Registro de resultados

Registra el resultado de cada prueba ejecutada.

| ID de prueba | Resultado | Observaciones |
|---|---|---|
| Ejemplo: AUTH-01 | Aprobada / Fallida / No ejecutada | Añadir observaciones |
| Ejemplo: BOOK-01 | Aprobada / Fallida / No ejecutada | Añadir observaciones |
| Ejemplo: LOAN-01 | Aprobada / Fallida / No ejecutada | Añadir observaciones |

No marques una prueba como aprobada hasta verificar su resultado esperado.

### 11. Mejoras futuras

Las siguientes mejoras pueden considerarse para versiones posteriores:

- Incorporar pruebas automatizadas de los controladores REST y la autenticación JWT.
- Incorporar pruebas de integración con Spring Boot.
- Incorporar pruebas de repositorios para las consultas a la base de datos.
- Incorporar pruebas de componentes y servicios Angular.
- Incorporar pruebas automatizadas de regresión de la API.
- Integrar las pruebas en un flujo de integración continua.