# Known Limitations — Library Management System
# Limitaciones Conocidas — Sistema de Gestión de Biblioteca

**Version:** 1.0  
**Document type:** Project Limitations and Future Improvements  
**Languages:** English / Spanish

---

# English

## 1. Purpose

This document records the known limitations of Library Management System v1.0 based on the available project source files and verified implementation details.

Its purpose is to provide transparency about the current state of the project and identify areas that may be considered for future improvements.

This document distinguishes confirmed limitations from potential enhancements. It does not classify unverified assumptions as existing defects.

## 2. Confirmed Limitations

### 2.1 Automated Backend Test Coverage

The available backend source archive does not contain automated test classes.

Consequently, automated backend test coverage cannot be established from the supplied source files.

Manual verification and API testing have been used during development, but these do not replace a comprehensive automated test suite.

**Potential improvement:**
- Introduce unit tests for service-layer business rules.
- Add repository and integration tests.
- Test authentication and role-based authorization.
- Automate API tests for critical operations.

### 2.2 Frontend Test Coverage

The frontend contains Angular specification files (`.spec.ts`) for components, services, and the authentication interceptor.

However, the reviewed specifications primarily contain component-creation and service-instantiation checks. They do not demonstrate comprehensive automated verification of the application's business workflows.

The application specification also contains a default title assertion that should be reviewed against the actual application interface.

**Potential improvement:**
- Add tests for form validation.
- Test search and filtering behavior.
- Verify role-dependent operations.
- Test authentication and session handling.
- Add tests for API success and error responses.

### 2.3 Database Migration Management

The application currently uses Hibernate's schema-update configuration.

Flyway is not currently implemented as a database migration management system.

Important schema changes therefore require deliberate review and corresponding SQL instructions or migration procedures.

**Potential improvement:**
- Evaluate a version-controlled database migration strategy.
- Document each schema change.
- Validate migrations against existing data before deployment.

### 2.4 Deployment Automation

The available project documentation describes a deployment approach, but the reviewed source archives do not establish the existence of a complete automated deployment pipeline.

A production CI/CD process should therefore not be considered an implemented feature of v1.0.

**Potential improvement:**
- Introduce automated build and verification workflows.
- Automate deployment to the selected hosting environment.
- Add environment-specific configuration and release procedures.

## 3. Scope and Version Considerations

Library Management System v1.0 is intended to provide the core functionality for managing books, loans, and users.

The project is structured to support future maintenance and improvements. However, not every possible enterprise-level capability is part of the confirmed v1.0 scope.

Features not verified in the current implementation should not be interpreted as either implemented or defective.

Examples of areas that may be evaluated in future versions include:

- More extensive automated testing.
- Database migration automation.
- Continuous integration and deployment.
- Additional operational monitoring and maintenance procedures.

These are potential development directions, not claims that the application currently has specific failures.

## 4. Security Considerations

The application implements JWT authentication, role-based authorization, password encoding, and additional database protections for the master administrator account.

These mechanisms do not eliminate the need for operational security practices.

The deployment environment must still protect secrets, database access, network communication, backups, and administrative credentials.

Production security should be evaluated in the context of the actual hosting infrastructure.

## 5. Future Improvement Strategy

Future improvements should be prioritized according to their impact on reliability, security, maintainability, and user experience.

A reasonable progression is:

1. Expand automated frontend and backend testing.
2. Establish a controlled database migration strategy.
3. Implement automated build and deployment workflows.
4. Review production monitoring, backup, and recovery procedures.
5. Evaluate additional functionality based on actual user feedback.

## 6. Version 1.0 Status

The limitations documented here do not invalidate the purpose of the first release.

Version 1.0 focuses on delivering the core library-management functionality and establishing a maintainable foundation for future versions.

Known limitations should be reviewed before subsequent releases and updated when improvements are implemented.

---

# Español

## 1. Propósito

Este documento registra las limitaciones conocidas de Library Management System v1.0, tomando como base los archivos fuente disponibles y los detalles de implementación verificados.

Su objetivo es ofrecer transparencia sobre el estado actual del proyecto e identificar áreas que podrían considerarse para futuras mejoras.

Este documento diferencia las limitaciones confirmadas de las posibles mejoras. No clasifica suposiciones no verificadas como defectos existentes.

## 2. Limitaciones confirmadas

### 2.1 Cobertura de pruebas automatizadas del backend

El archivo fuente disponible del backend no contiene clases de pruebas automatizadas.

Por lo tanto, no es posible establecer una cobertura de pruebas automatizadas del backend a partir de los archivos suministrados.

Durante el desarrollo se han utilizado verificaciones manuales y pruebas de API, pero estas no sustituyen una suite completa de pruebas automatizadas.

**Mejoras potenciales:**
- Incorporar pruebas unitarias para las reglas de negocio de los servicios.
- Agregar pruebas de repositorios e integración.
- Probar la autenticación y la autorización basada en roles.
- Automatizar pruebas de API para las operaciones críticas.

### 2.2 Cobertura de pruebas del frontend

El frontend contiene archivos de especificación Angular (`.spec.ts`) para componentes, servicios y el interceptor de autenticación.

Sin embargo, las especificaciones revisadas contienen principalmente comprobaciones de creación de componentes e instanciación de servicios. No demuestran una verificación automatizada completa de los flujos de negocio de la aplicación.

La especificación principal de la aplicación también contiene una comprobación de título predeterminado que debería revisarse frente a la interfaz real.

**Mejoras potenciales:**
- Incorporar pruebas de validación de formularios.
- Probar el comportamiento de búsqueda y filtrado.
- Verificar las operaciones según el rol del usuario.
- Probar la autenticación y la gestión de sesiones.
- Incorporar pruebas de respuestas exitosas y errores de la API.

### 2.3 Gestión de migraciones de base de datos

La aplicación utiliza actualmente la configuración de actualización del esquema de Hibernate.

Flyway no está implementado actualmente como sistema de gestión de migraciones de base de datos.

Por lo tanto, los cambios importantes en el esquema requieren una revisión deliberada y las instrucciones SQL o procedimientos de migración correspondientes.

**Mejoras potenciales:**
- Evaluar una estrategia de migraciones de base de datos con control de versiones.
- Documentar cada cambio del esquema.
- Validar las migraciones con los datos existentes antes del despliegue.

### 2.4 Automatización del despliegue

La documentación del proyecto describe un enfoque de despliegue, pero los archivos fuente revisados no permiten confirmar la existencia de un proceso completo de despliegue automatizado.

Por lo tanto, no debe considerarse que v1.0 cuenta con un proceso CI/CD implementado.

**Mejoras potenciales:**
- Incorporar flujos automatizados de compilación y verificación.
- Automatizar el despliegue en el entorno de alojamiento seleccionado.
- Agregar configuraciones específicas por entorno y procedimientos de publicación.

## 3. Consideraciones de alcance y versión

Library Management System v1.0 tiene como objetivo proporcionar las funcionalidades principales para gestionar libros, préstamos y usuarios.

El proyecto está organizado para facilitar su mantenimiento y futuras mejoras. Sin embargo, no todas las capacidades posibles de una plataforma empresarial forman parte del alcance confirmado de v1.0.

Las funcionalidades que no hayan sido verificadas en la implementación actual no deben interpretarse como implementadas ni como defectuosas.

Algunos aspectos que podrían evaluarse en futuras versiones incluyen:

- Ampliación de las pruebas automatizadas.
- Automatización de las migraciones de base de datos.
- Integración y despliegue continuos.
- Procedimientos adicionales de supervisión y mantenimiento operativo.

Estas son posibles líneas de desarrollo, no afirmaciones de que la aplicación presente fallos específicos.

## 4. Consideraciones de seguridad

La aplicación implementa autenticación JWT, autorización basada en roles, codificación de contraseñas y protecciones adicionales en la base de datos para la cuenta del administrador maestro.

Estos mecanismos no eliminan la necesidad de aplicar buenas prácticas de seguridad operativa.

El entorno de despliegue debe proteger los secretos, el acceso a la base de datos, las comunicaciones de red, las copias de seguridad y las credenciales administrativas.

La seguridad en producción debe evaluarse teniendo en cuenta la infraestructura real de alojamiento.

## 5. Estrategia de mejoras futuras

Las mejoras futuras deben priorizarse según su impacto en la confiabilidad, seguridad, mantenibilidad y experiencia de usuario.

Una progresión razonable sería:

1. Ampliar las pruebas automatizadas del frontend y backend.
2. Establecer una estrategia controlada de migraciones de base de datos.
3. Implementar flujos automatizados de compilación y despliegue.
4. Revisar los procedimientos de supervisión, copias de seguridad y recuperación en producción.
5. Evaluar nuevas funcionalidades según los comentarios reales de los usuarios.

## 6. Estado de la versión 1.0

Las limitaciones documentadas aquí no invalidan el propósito de la primera versión.

La versión 1.0 se centra en entregar las funcionalidades principales de gestión bibliotecaria y establecer una base mantenible para futuras versiones.

Las limitaciones conocidas deberán revisarse antes de las siguientes publicaciones y actualizarse cuando se implementen mejoras.

---

**End of Known Limitations — Library Management System v1.0**  
**Fin del documento de Limitaciones Conocidas — Library Management System v1.0**