# Changelog — Library Management System
# Historial de Cambios — Sistema de Gestión de Biblioteca

**Project:** Library Management System  
**Current version:** 1.0  
**Document type:** Version History  
**Languages:** English / Spanish

This document records significant changes, implemented features, and relevant maintenance information for each project version.

Only confirmed functionality is listed as implemented. Planned improvements are documented separately and do not represent completed features.

Este documento registra los cambios importantes, funcionalidades implementadas e información relevante de mantenimiento de cada versión del proyecto.

Únicamente las funcionalidades confirmadas se presentan como implementadas. Las mejoras planeadas se documentan por separado y no representan funcionalidades terminadas.

---

# English

## [1.0] — Initial Project Version

**Status:** Initial version baseline  
**Release date:** To be confirmed

### Added

#### Backend
- Java 17 and Spring Boot application architecture.
- REST API organized into controllers, services, repositories, entities, and DTOs.
- PostgreSQL database integration using Spring Data JPA and Hibernate.
- JWT-based authentication.
- Password encoding.
- Role-based authorization with the following roles:
  - `USER`
  - `EMPLOYEE`
  - `ADMIN`
  - `ADMIN_MASTER`
- Centralized exception handling.
- Dynamic search and filtering support for application resources.
- Master administrator initialization through application configuration.
- Additional database protections for the `ADMIN_MASTER` account.

#### Frontend
- Angular 22 application.
- Authentication and login interface.
- Session management and JWT HTTP interceptor.
- Protected routes and guest-only route handling.
- Shared application layout and sidebar navigation.
- Books management module.
- Loans management module.
- Users management module.
- Forms, search filters, loading states, and error feedback.
- Role-dependent interface operations.

#### Books Module
- Book creation.
- Book consultation and search.
- Book modification.
- Search by available book filters.
- Book availability and copy information.
- Logical deletion support through the backend.

#### Loans Module
- Loan creation.
- Loan consultation according to user permissions.
- Personal loan consultation for regular users.
- Loan return operation.
- Search and pagination support for authorized staff.

#### Users Module
- Public user registration with the `USER` role.
- User consultation according to permissions.
- Personal profile modification.
- Administrative user management.
- Master administrator capability to create administrative accounts.
- Restrictions protecting the master administrator account and other administrative roles.

#### Documentation
- Architecture documentation.
- Database documentation.
- Security documentation.
- API documentation.
- Installation guide.
- Testing guide.
- Deployment guide.
- User guide.
- Project structure reference.
- Development guidelines.
- Known limitations.

### Security
- JWT authentication.
- Password encoding.
- Backend role-based access control.
- Protected application routes.
- Authentication token handling through an HTTP interceptor.
- Database-level protection for the master administrator account.

### Notes
- Version 1.0 establishes the initial functional baseline of the project.
- The release date must be assigned when the version is formally published.
- The documented functionality reflects the implementation and verification performed during development.

## Future Improvements — Not Included as Completed in v1.0

The following items are potential improvements for future versions. They are not presented as implemented features of v1.0.

- Expand automated backend unit and integration testing.
- Expand automated frontend workflow testing.
- Introduce a version-controlled database migration strategy.
- Evaluate continuous integration and deployment automation.
- Improve production monitoring and operational procedures.
- Evaluate additional functionality based on user feedback.

## Versioning Policy

Future releases should follow a consistent versioning approach:

- **Major version:** Significant architectural changes or incompatible modifications.
- **Minor version:** New functionality that maintains compatibility.
- **Patch version:** Bug fixes and small corrections.

Example:

- `1.0.0` — Initial release.
- `1.1.0` — New compatible functionality.
- `1.1.1` — Bug fixes.
- `2.0.0` — Major changes.

---

# Español

## [1.0] — Versión Inicial del Proyecto

**Estado:** Línea base de la versión inicial  
**Fecha de publicación:** Por confirmar

### Agregado

#### Backend
- Arquitectura de aplicación con Java 17 y Spring Boot.
- API REST organizada mediante controladores, servicios, repositorios, entidades y DTO.
- Integración con PostgreSQL mediante Spring Data JPA e Hibernate.
- Autenticación basada en JWT.
- Codificación de contraseñas.
- Autorización basada en los siguientes roles:
  - `USER`
  - `EMPLOYEE`
  - `ADMIN`
  - `ADMIN_MASTER`
- Gestión centralizada de excepciones.
- Soporte para búsquedas dinámicas y filtrado de recursos.
- Inicialización del administrador maestro mediante la configuración de la aplicación.
- Protecciones adicionales en la base de datos para la cuenta `ADMIN_MASTER`.

#### Frontend
- Aplicación desarrollada con Angular 22.
- Interfaz de autenticación e inicio de sesión.
- Gestión de sesiones e interceptor HTTP para JWT.
- Rutas protegidas y control de rutas para invitados.
- Diseño compartido de la aplicación y navegación mediante sidebar.
- Módulo de gestión de libros.
- Módulo de gestión de préstamos.
- Módulo de gestión de usuarios.
- Formularios, filtros de búsqueda, estados de carga y mensajes de error.
- Operaciones de interfaz condicionadas por los roles.

#### Módulo de Libros
- Creación de libros.
- Consulta y búsqueda de libros.
- Modificación de libros.
- Búsqueda mediante los filtros disponibles.
- Información de disponibilidad y cantidad de ejemplares.
- Soporte para eliminación lógica mediante el backend.

#### Módulo de Préstamos
- Creación de préstamos.
- Consulta de préstamos según los permisos del usuario.
- Consulta de préstamos personales para usuarios regulares.
- Operación de devolución de préstamos.
- Soporte para búsqueda y paginación para el personal autorizado.

#### Módulo de Usuarios
- Registro público de usuarios con el rol `USER`.
- Consulta de usuarios según los permisos.
- Modificación del perfil personal.
- Gestión administrativa de usuarios.
- Capacidad del administrador maestro para crear cuentas administrativas.
- Restricciones para proteger la cuenta del administrador maestro y otros roles administrativos.

#### Documentación
- Documentación de arquitectura.
- Documentación de base de datos.
- Documentación de seguridad.
- Documentación de API.
- Guía de instalación.
- Guía de pruebas.
- Guía de despliegue.
- Manual de usuario.
- Referencia de estructura del proyecto.
- Guía de desarrollo.
- Documento de limitaciones conocidas.

### Seguridad
- Autenticación JWT.
- Codificación de contraseñas.
- Control de acceso por roles en el backend.
- Protección de rutas de la aplicación.
- Gestión del token de autenticación mediante interceptor HTTP.
- Protección de la cuenta del administrador maestro a nivel de base de datos.

### Notas
- La versión 1.0 establece la línea base funcional inicial del proyecto.
- La fecha de publicación debe asignarse cuando la versión sea publicada formalmente.
- Las funcionalidades documentadas reflejan la implementación y las verificaciones realizadas durante el desarrollo.

## Mejoras Futuras — No Incluidas como Implementadas en v1.0

Los siguientes elementos representan posibles mejoras para futuras versiones. No se presentan como funcionalidades implementadas en v1.0.

- Ampliar las pruebas unitarias y de integración del backend.
- Ampliar las pruebas automatizadas de flujos del frontend.
- Incorporar una estrategia de migraciones de base de datos con control de versiones.
- Evaluar la automatización de integración y despliegue continuos.
- Mejorar la supervisión y los procedimientos operativos en producción.
- Evaluar nuevas funcionalidades según los comentarios de los usuarios.

## Política de Versionado

Las futuras publicaciones deben seguir un enfoque de versionado consistente:

- **Versión mayor:** Cambios arquitectónicos importantes o modificaciones incompatibles.
- **Versión menor:** Nuevas funcionalidades que mantienen la compatibilidad.
- **Versión de parche:** Correcciones de errores y ajustes pequeños.

Ejemplo:

- `1.0.0` — Publicación inicial.
- `1.1.0` — Nuevas funcionalidades compatibles.
- `1.1.1` — Correcciones de errores.
- `2.0.0` — Cambios importantes.

---

**End of Changelog — Library Management System**  
**Fin del Historial de Cambios — Library Management System**