# Development Guidelines — Library Management System
# Guía de Desarrollo — Sistema de Gestión de Biblioteca

**Version:** 1.0  
**Document type:** Development and Maintenance Reference  
**Languages:** English / Spanish

---

# English

## 1. Purpose

This document establishes development and maintenance guidelines for the Library Management System.

Its purpose is to promote consistency, readability, maintainability, and secure development practices across the frontend and backend.

These guidelines describe conventions reflected in the current project structure and recommended practices for future changes. They do not imply that every recommendation is already enforced automatically.

## 2. General Development Principles

All contributions should follow these principles:

- **Separation of responsibilities:** Keep presentation, business logic, data access, and security responsibilities in their appropriate layers.
- **Consistency:** Follow the existing project structure and naming conventions.
- **Reusability:** Prefer extending existing patterns over duplicating functionality.
- **Readability:** Write code that other developers can understand and maintain.
- **Validation:** Validate input data and enforce business rules on the backend.
- **Security:** Never rely exclusively on frontend restrictions to protect application operations.
- **Documentation:** Update relevant documentation when application behavior or architecture changes.

## 3. Frontend Development Guidelines

The frontend uses Angular and TypeScript.

### 3.1 Feature Organization

Frontend functionality should remain organized by feature.

Current feature directories include:

- `books/`
- `loans/`
- `users/`
- `login/`
- `main/`

When adding functionality to an existing module, place its component logic, template, and styles in the corresponding feature directory.

Avoid placing unrelated feature logic inside a single component.

### 3.2 Component Responsibilities

Angular components should primarily manage:

- User interaction.
- Display state.
- Form state and validation feedback.
- Communication with application services.
- Navigation between views.

HTTP request implementation should remain in services rather than being duplicated across components.

### 3.3 Services

Services centralize communication with the backend and reusable application functionality.

Current examples:

| Service | Responsibility |
|---|---|
| `auth.ts` | Authentication and session-related operations. |
| `book-service.ts` | Book API communication. |
| `loan-service.ts` | Loan API communication. |
| `user-service.ts` | User API communication. |

When adding a new API operation, extend the appropriate service instead of implementing the same HTTP request independently in multiple components.

### 3.4 Models and TypeScript Types

Use the `models/` directory to define the data structures shared by components and services.

When an API request or response changes:

1. Review the corresponding TypeScript model.
2. Update the model if its structure has changed.
3. Update the service method that consumes or sends the data.
4. Review the components that use the affected model.

Avoid using inconsistent property names or data types for the same information.

### 3.5 Templates and Styles

Keep HTML templates and CSS styles in their corresponding feature files.

- Use templates for presentation and Angular template bindings.
- Use CSS files for component-specific visual rules.
- Keep global styles in `styles.css`.

Prefer reusable CSS classes and consistent visual patterns across Books, Loans, and Users.

### 3.6 Navigation and Authentication

Use the existing routing and authentication mechanisms:

- `app.routes.ts` defines application routes.
- `auth.guard.ts` protects authenticated routes.
- `guest.guard.ts` controls guest-only routes.
- `auth-interceptor.ts` attaches the authentication token and handles unauthorized responses.

Do not duplicate authentication handling inside individual feature components when the existing authentication infrastructure already provides it.

Frontend guards improve navigation control but do not replace backend authorization.

## 4. Backend Development Guidelines

The backend uses Java and Spring Boot.

It follows a layered organization based on controllers, services, repositories, entities, and DTOs.

### 4.1 Package Organization

Place new classes in the package that corresponds to their responsibility.

| Package | Contains |
|---|---|
| `config/` | Application and framework configuration. |
| `controller/` | REST API controllers. |
| `dto/` | API request and response objects. |
| `entity/` | JPA entities and domain enumerations. |
| `exception/` | Custom exceptions and centralized exception handling. |
| `repository/` | Database access interfaces. |
| `security/` | Authentication and JWT components. |
| `service/` | Business logic and application operations. |
| `specification/` | Dynamic query specifications. |

Avoid placing business logic directly inside controllers or database queries inside unrelated application components.

### 4.2 Controllers

Controllers should:

- Define REST endpoints.
- Receive and validate request data.
- Delegate business operations to services.
- Return appropriate HTTP responses.

Controllers should not become the primary location for business rules.

### 4.3 Services

Services contain application rules and coordinate operations between repositories and other components.

Examples include:

- Book creation and modification rules.
- Loan registration and return rules.
- User account management.
- Authentication processing.

When implementing a new operation, place its business rules in the appropriate service.

### 4.4 Repositories

Repositories are responsible for database access through Spring Data JPA.

Use the existing repository for the corresponding entity when possible.

If a new query is required, determine whether it belongs in a repository method or a specification, depending on its complexity and filtering requirements.

### 4.5 DTOs

Use DTOs to define the information exchanged through the REST API.

Recommended naming patterns, consistent with the current project, include:

- `Create...Request`
- `Update...Request`
- `...Response`

Do not expose entity objects directly as API responses without evaluating the security and data-contract implications.

### 4.6 Entities and Database Changes

Entities represent persistent application data.

Changes to entities may affect the database schema and existing records.

Before modifying an entity:

1. Identify the affected table and relationships.
2. Review the current database schema.
3. Determine whether the change affects existing data.
4. Prepare the necessary database migration or SQL instructions.
5. Back up relevant data before applying changes.
6. Verify the application against the updated schema.

The current project uses Hibernate schema update configuration. This should not be treated as a replacement for reviewing and documenting important database changes.

The project does not currently use Flyway as its database migration system.

## 5. Naming Conventions

Follow the naming patterns already established in the project.

| Element | Convention | Example |
|---|---|---|
| Java packages | Lowercase | `controller` |
| Java classes | PascalCase | `BookService` |
| Java methods | camelCase | `createBook()` |
| Java variables | camelCase | `availableCopies` |
| Java enums | PascalCase | `Role` |
| Angular files | Feature-oriented filenames | `book-service.ts` |
| TypeScript classes | PascalCase | `BookService` |
| TypeScript methods | camelCase | `searchBooks()` |
| TypeScript properties | camelCase | `currentUser` |
| CSS classes | kebab-case | `search-container` |
| API DTOs | Descriptive suffixes | `BookResponse` |

Names should describe the responsibility of the class, method, property, or component.

Avoid unnecessary abbreviations and ambiguous names.

## 6. Security Guidelines

Security must be considered whenever new functionality is introduced.

### 6.1 Authentication

The application uses JWT-based authentication.

New protected operations must work with the existing authentication flow and must not bypass token validation.

### 6.2 Authorization

Use the established roles:

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

Before implementing an operation, determine which roles are authorized to perform it.

Enforce permissions on the backend using the established Spring Security configuration and service-level authorization checks.

Disabling or hiding a frontend control is not sufficient protection by itself.

### 6.3 Password Handling

Passwords must never be stored in plain text.

Continue using the application's password-encoding mechanism and avoid returning password fields in API responses.

### 6.4 ADMIN_MASTER Protection

The master administrator account has special protection requirements.

Changes affecting this account must preserve its protected status.

The database includes additional protection for the `ADMIN_MASTER` role and account, including a unique partial index and triggers that prevent ordinary role changes, deactivation, and deletion.

Do not remove or bypass these protections as part of routine maintenance.

### 6.5 Secrets and Configuration

Sensitive values must be supplied through environment variables or an appropriate secret-management mechanism.

Do not commit:

- Database passwords.
- JWT secrets.
- Master administrator passwords.
- Other private credentials.

Configuration examples should use placeholders rather than real credentials.

## 7. Error Handling and Validation

Input validation and error handling should be consistent across the application.

### Frontend

- Validate required fields.
- Provide understandable validation feedback.
- Prevent submission when the form is invalid.
- Display meaningful error messages returned by the backend.

### Backend

- Validate incoming request data.
- Enforce business rules in services.
- Use specific exceptions when appropriate.
- Maintain centralized error handling through `GlobalExceptionHandler`.

Do not rely exclusively on frontend validation because API requests can be sent independently of the user interface.

## 8. Testing Guidelines

Every meaningful change should be verified before integration.

Recommended checks include:

1. Compile the backend.
2. Run the frontend application.
3. Verify the affected API endpoints.
4. Test the operation with the appropriate user roles.
5. Verify invalid input and unauthorized access.
6. Review the application logs for unexpected errors.
7. Confirm that existing functionality has not been broken.

The project contains frontend specification files. Their existence should not be interpreted as proof that every feature has comprehensive automated test coverage.

New automated tests should be added as the test suite evolves.

## 9. Code Reuse and Refactoring

Before implementing a new feature, review existing modules for reusable patterns.

Books, Loans, and Users share common concepts such as:

- Search operations.
- Form handling.
- Loading states.
- Error messages.
- Role-based operation restrictions.

Reuse should preserve the business differences between modules.

Refactoring should not remove existing functionality or change established behavior without evaluating the impact and obtaining the necessary approval.

## 10. Documentation Maintenance

Update the appropriate documentation whenever a change affects:

| Change | Documentation to review |
|---|---|
| Architecture or module organization | `architecture.md`, `project-structure.md` |
| Database entities or relationships | `database.md` |
| Authentication or permissions | `security.md` |
| API endpoints or DTOs | `api.md` |
| Installation requirements | `installation.md` |
| Testing procedures | `testing.md` |
| Deployment configuration | `deployment.md` |
| User-facing functionality | `user-guide.md` |

Documentation should describe the actual implemented behavior, not planned or assumed functionality.

## 11. Recommended Contribution Workflow

For future development work, follow this sequence:

1. Understand the requested change.
2. Identify the affected frontend and backend modules.
3. Review existing implementations and reusable patterns.
4. Identify security and database implications.
5. Implement the change in the appropriate layer.
6. Run relevant tests and manual verification.
7. Review for regressions.
8. Update the affected documentation.
9. Commit the change with a descriptive message.

This workflow helps keep future versions consistent and easier to maintain.

---

# Español

## 1. Propósito

Este documento establece las pautas de desarrollo y mantenimiento del Sistema de Gestión de Biblioteca.

Su objetivo es promover la consistencia, legibilidad, mantenibilidad y seguridad del código tanto en el frontend como en el backend.

Estas pautas describen las convenciones reflejadas en la estructura actual del proyecto y las prácticas recomendadas para futuros cambios. No significa que todas las recomendaciones estén implementadas o verificadas automáticamente.

## 2. Principios generales de desarrollo

Todas las contribuciones deben seguir estos principios:

- **Separación de responsabilidades:** Mantener la presentación, lógica de negocio, acceso a datos y seguridad en sus capas correspondientes.
- **Consistencia:** Respetar la estructura y las convenciones de nombres existentes.
- **Reutilización:** Preferir la extensión de patrones existentes antes que duplicar funcionalidades.
- **Legibilidad:** Escribir código que otros desarrolladores puedan comprender y mantener.
- **Validación:** Validar los datos de entrada y aplicar las reglas de negocio en el backend.
- **Seguridad:** No depender exclusivamente de las restricciones del frontend para proteger las operaciones.
- **Documentación:** Actualizar la documentación correspondiente cuando cambien el comportamiento o la arquitectura de la aplicación.

## 3. Pautas de desarrollo del frontend

El frontend utiliza Angular y TypeScript.

### 3.1 Organización por funcionalidades

Las funcionalidades del frontend deben mantenerse organizadas por módulos.

Los directorios funcionales actuales incluyen:

- `books/`
- `loans/`
- `users/`
- `login/`
- `main/`

Al agregar funcionalidades a un módulo existente, coloca la lógica del componente, su plantilla y sus estilos en el directorio correspondiente.

Evita concentrar funcionalidades independientes dentro de un único componente.

### 3.2 Responsabilidades de los componentes

Los componentes Angular deben encargarse principalmente de:

- Interacción con el usuario.
- Estado de visualización.
- Estado de formularios y mensajes de validación.
- Comunicación con los servicios de la aplicación.
- Navegación entre vistas.

La implementación de solicitudes HTTP debe mantenerse en los servicios, evitando duplicarla en diferentes componentes.

### 3.3 Servicios

Los servicios centralizan la comunicación con el backend y las funcionalidades reutilizables.

Ejemplos actuales:

| Servicio | Responsabilidad |
|---|---|
| `auth.ts` | Operaciones de autenticación y sesión. |
| `book-service.ts` | Comunicación con la API de libros. |
| `loan-service.ts` | Comunicación con la API de préstamos. |
| `user-service.ts` | Comunicación con la API de usuarios. |

Al agregar una nueva operación de API, extiende el servicio correspondiente en lugar de implementar independientemente la misma solicitud HTTP en varios componentes.

### 3.4 Modelos y tipos TypeScript

Utiliza el directorio `models/` para definir las estructuras de datos compartidas por componentes y servicios.

Cuando cambie una solicitud o respuesta de la API:

1. Revisa el modelo TypeScript correspondiente.
2. Actualiza el modelo si cambió su estructura.
3. Actualiza el método del servicio que envía o consume esos datos.
4. Revisa los componentes que utilizan el modelo afectado.

Evita utilizar nombres de propiedades o tipos de datos inconsistentes para representar la misma información.

### 3.5 Plantillas y estilos

Mantén las plantillas HTML y los estilos CSS en los archivos correspondientes a cada funcionalidad.

- Utiliza las plantillas para la presentación y los enlaces de Angular.
- Utiliza los archivos CSS para las reglas visuales específicas de cada componente.
- Mantén los estilos globales en `styles.css`.

Prefiere clases CSS reutilizables y patrones visuales consistentes entre Libros, Préstamos y Usuarios.

### 3.6 Navegación y autenticación

Utiliza los mecanismos existentes de rutas y autenticación:

- `app.routes.ts` define las rutas de la aplicación.
- `auth.guard.ts` protege las rutas autenticadas.
- `guest.guard.ts` controla las rutas destinadas a invitados.
- `auth-interceptor.ts` adjunta el token de autenticación y gestiona las respuestas no autorizadas.

No dupliques la gestión de autenticación dentro de los componentes funcionales cuando la infraestructura existente ya proporciona ese comportamiento.

Los guards del frontend mejoran el control de navegación, pero no reemplazan la autorización del backend.

## 4. Pautas de desarrollo del backend

El backend utiliza Java y Spring Boot.

Su organización por capas se basa en controladores, servicios, repositorios, entidades y DTO.

### 4.1 Organización de paquetes

Coloca las nuevas clases en el paquete que corresponda a su responsabilidad.

| Paquete | Contenido |
|---|---|
| `config/` | Configuración de la aplicación y del framework. |
| `controller/` | Controladores de la API REST. |
| `dto/` | Objetos de solicitud y respuesta de la API. |
| `entity/` | Entidades JPA y enumeraciones del dominio. |
| `exception/` | Excepciones personalizadas y gestión centralizada de errores. |
| `repository/` | Interfaces de acceso a datos. |
| `security/` | Componentes de autenticación y JWT. |
| `service/` | Lógica de negocio y operaciones de la aplicación. |
| `specification/` | Especificaciones para consultas dinámicas. |

Evita colocar lógica de negocio directamente en los controladores o consultas de base de datos en componentes que no correspondan.

### 4.2 Controladores

Los controladores deben:

- Definir los endpoints REST.
- Recibir y validar los datos de las solicitudes.
- Delegar las operaciones de negocio a los servicios.
- Devolver respuestas HTTP apropiadas.

Los controladores no deben convertirse en la ubicación principal de las reglas de negocio.

### 4.3 Servicios

Los servicios contienen las reglas de la aplicación y coordinan las operaciones entre repositorios y otros componentes.

Algunos ejemplos:

- Reglas para crear y modificar libros.
- Reglas para registrar y devolver préstamos.
- Gestión de cuentas de usuario.
- Procesamiento de autenticación.

Al implementar una nueva operación, coloca sus reglas de negocio en el servicio correspondiente.

### 4.4 Repositorios

Los repositorios son responsables del acceso a la base de datos mediante Spring Data JPA.

Cuando sea posible, utiliza el repositorio existente para la entidad correspondiente.

Si se necesita una nueva consulta, determina si corresponde implementarla mediante un método del repositorio o mediante una specification, dependiendo de su complejidad y de los filtros requeridos.

### 4.5 DTO

Utiliza DTO para definir la información intercambiada mediante la API REST.

Los patrones de nombres recomendados, consistentes con el proyecto actual, incluyen:

- `Create...Request`
- `Update...Request`
- `...Response`

No expongas directamente las entidades como respuestas de la API sin evaluar las implicaciones de seguridad y del contrato de datos.

### 4.6 Entidades y cambios en la base de datos

Las entidades representan los datos persistentes de la aplicación.

Los cambios en las entidades pueden afectar el esquema de la base de datos y los registros existentes.

Antes de modificar una entidad:

1. Identifica la tabla y las relaciones afectadas.
2. Revisa el esquema actual de la base de datos.
3. Determina si el cambio afecta los datos existentes.
4. Prepara la migración necesaria o las instrucciones SQL.
5. Realiza una copia de seguridad de los datos relevantes antes de aplicar los cambios.
6. Verifica la aplicación utilizando el esquema actualizado.

El proyecto utiliza actualmente la configuración de actualización del esquema de Hibernate. Esto no debe considerarse un reemplazo de la revisión y documentación de cambios importantes en la base de datos.

El proyecto no utiliza actualmente Flyway como sistema de migraciones.

## 5. Convenciones de nombres

Sigue los patrones de nombres establecidos en el proyecto.

| Elemento | Convención | Ejemplo |
|---|---|---|
| Paquetes Java | Minúsculas | `controller` |
| Clases Java | PascalCase | `BookService` |
| Métodos Java | camelCase | `createBook()` |
| Variables Java | camelCase | `availableCopies` |
| Enumeraciones Java | PascalCase | `Role` |
| Archivos Angular | Nombres orientados a funcionalidades | `book-service.ts` |
| Clases TypeScript | PascalCase | `BookService` |
| Métodos TypeScript | camelCase | `searchBooks()` |
| Propiedades TypeScript | camelCase | `currentUser` |
| Clases CSS | kebab-case | `search-container` |
| DTO de API | Sufijos descriptivos | `BookResponse` |

Los nombres deben describir la responsabilidad de la clase, método, propiedad o componente.

Evita abreviaturas innecesarias y nombres ambiguos.

## 6. Pautas de seguridad

La seguridad debe considerarse cada vez que se incorpora una nueva funcionalidad.

### 6.1 Autenticación

La aplicación utiliza autenticación basada en JWT.

Las nuevas operaciones protegidas deben integrarse con el flujo de autenticación existente y no deben omitir la validación del token.

### 6.2 Autorización

Utiliza los roles establecidos:

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

Antes de implementar una operación, determina qué roles están autorizados para realizarla.

Aplica los permisos en el backend mediante la configuración existente de Spring Security y las comprobaciones de autorización a nivel de servicio.

Deshabilitar u ocultar un control del frontend no constituye protección suficiente por sí solo.

### 6.3 Gestión de contraseñas

Las contraseñas nunca deben almacenarse en texto plano.

Continúa utilizando el mecanismo de codificación de contraseñas de la aplicación y evita devolver campos de contraseña en las respuestas de la API.

### 6.4 Protección de ADMIN_MASTER

La cuenta del administrador maestro tiene requisitos especiales de protección.

Los cambios que afecten esta cuenta deben preservar su condición protegida.

La base de datos incluye protecciones adicionales para el rol y la cuenta `ADMIN_MASTER`, incluyendo un índice único parcial y triggers que impiden cambios ordinarios de rol, desactivación y eliminación.

No elimines ni omitas estas protecciones durante el mantenimiento habitual.

### 6.5 Secretos y configuración

Los valores sensibles deben suministrarse mediante variables de entorno o un mecanismo apropiado de gestión de secretos.

No subas al repositorio:

- Contraseñas de la base de datos.
- Secretos JWT.
- Contraseñas del administrador maestro.
- Otras credenciales privadas.

Los ejemplos de configuración deben utilizar valores de referencia en lugar de credenciales reales.

## 7. Gestión de errores y validaciones

La validación de datos y la gestión de errores deben ser consistentes en toda la aplicación.

### Frontend

- Validar los campos obligatorios.
- Proporcionar mensajes de validación comprensibles.
- Impedir el envío cuando el formulario no sea válido.
- Mostrar mensajes de error significativos devueltos por el backend.

### Backend

- Validar los datos recibidos.
- Aplicar las reglas de negocio en los servicios.
- Utilizar excepciones específicas cuando corresponda.
- Mantener la gestión centralizada de errores mediante `GlobalExceptionHandler`.

No dependas exclusivamente de la validación del frontend, porque las solicitudes a la API pueden enviarse independientemente de la interfaz de usuario.

## 8. Pautas de pruebas

Cada cambio significativo debe verificarse antes de integrarse.

Comprobaciones recomendadas:

1. Compilar el backend.
2. Ejecutar la aplicación frontend.
3. Verificar los endpoints afectados.
4. Probar la operación con los roles de usuario correspondientes.
5. Probar datos inválidos y accesos no autorizados.
6. Revisar los registros de la aplicación para detectar errores inesperados.
7. Confirmar que las funcionalidades existentes continúan funcionando.

El proyecto contiene archivos de especificación del frontend. Su existencia no debe interpretarse como prueba de que todas las funcionalidades cuentan con una cobertura automatizada completa.

Se deben incorporar nuevas pruebas automatizadas a medida que evolucione la suite de pruebas.

## 9. Reutilización de código y refactorización

Antes de implementar una nueva funcionalidad, revisa los módulos existentes para identificar patrones reutilizables.

Libros, Préstamos y Usuarios comparten conceptos como:

- Operaciones de búsqueda.
- Gestión de formularios.
- Estados de carga.
- Mensajes de error.
- Restricciones de operaciones según el rol.

La reutilización debe preservar las diferencias de negocio entre los módulos.

La refactorización no debe eliminar funcionalidades existentes ni cambiar comportamientos establecidos sin evaluar su impacto y obtener la aprobación necesaria.

## 10. Mantenimiento de la documentación

Actualiza la documentación correspondiente cuando un cambio afecte:

| Cambio | Documentación que debe revisarse |
|---|---|
| Arquitectura u organización de módulos | `architecture.md`, `project-structure.md` |
| Entidades o relaciones de base de datos | `database.md` |
| Autenticación o permisos | `security.md` |
| Endpoints o DTO de la API | `api.md` |
| Requisitos de instalación | `installation.md` |
| Procedimientos de prueba | `testing.md` |
| Configuración de despliegue | `deployment.md` |
| Funcionalidades visibles para usuarios | `user-guide.md` |

La documentación debe describir el comportamiento realmente implementado, no funcionalidades planeadas o supuestas.

## 11. Flujo de trabajo recomendado para contribuciones

Para futuros desarrollos, sigue esta secuencia:

1. Comprender el cambio solicitado.
2. Identificar los módulos afectados del frontend y backend.
3. Revisar las implementaciones existentes y los patrones reutilizables.
4. Identificar las implicaciones de seguridad y base de datos.
5. Implementar el cambio en la capa correspondiente.
6. Ejecutar las pruebas y verificaciones manuales relevantes.
7. Revisar posibles regresiones.
8. Actualizar la documentación afectada.
9. Registrar el cambio mediante un commit con un mensaje descriptivo.

Este flujo ayuda a mantener la consistencia y facilita el mantenimiento de futuras versiones.

---

**Fin de la Guía de Desarrollo — Library Management System v1.0**