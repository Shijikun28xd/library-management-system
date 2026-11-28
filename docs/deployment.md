# Deployment Guide / Guía de despliegue

## English

### 1. Overview

This document describes the deployment architecture and the steps required to prepare the Library Management System for a deployment environment.

The application consists of three main components:

- **Frontend:** Angular 22 application.
- **Backend:** Java 17 and Spring Boot REST API.
- **Database:** PostgreSQL 17.

The current development environment uses Docker for PostgreSQL, while the frontend and backend can be executed independently.

A production deployment requires additional configuration, security measures, and infrastructure.

### 2. Deployment Architecture

The recommended production architecture separates the frontend, backend, and database.

```text
                  CLIENT
                    |
                    v
             ANGULAR FRONTEND
                    |
                    v
              SPRING BOOT API
                    |
                    v
                POSTGRESQL
```

The frontend communicates with the backend through HTTP requests. The backend handles business logic, authentication, authorization, and database operations.

### 3. Environment Configuration

The application must use environment-specific configuration.

The backend requires the following environment variables:

| Variable | Purpose |
|---|---|
| `DB_URL` | Database connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Secret used to sign JWT tokens |
| `ADMIN_MASTER_EMAIL` | Master administrator email |
| `ADMIN_MASTER_PASSWORD` | Master administrator password |
| `ADMIN_MASTER_NAME` | Master administrator first name |
| `ADMIN_MASTER_LASTNAME` | Master administrator last name |

Sensitive values must be configured securely on the deployment platform.

They must not be committed to the source repository.

### 4. Database Deployment

The application uses PostgreSQL 17.

For production:

- Use a dedicated PostgreSQL instance or managed database service.
- Do not expose the database port publicly unless strictly necessary.
- Restrict database access to trusted application infrastructure.
- Configure regular backups.
- Protect database credentials.
- Verify that the required indexes, constraints, functions, and triggers exist.

The database must preserve the protections associated with the `ADMIN_MASTER` account.

These include:

- A unique partial index preventing multiple master accounts.
- A trigger preventing modification or deactivation of the master account.
- A trigger preventing deletion of the master account.

**Important:** The database deployment process must preserve the existing schema and its security mechanisms. A database backup should be created before structural changes.

### 5. Backend Deployment

The backend is a Spring Boot application running on Java 17.

Before deployment:

1. Configure all required environment variables.
2. Configure the production database connection.
3. Generate and securely store the JWT signing secret.
4. Verify the master administrator configuration.
5. Build the application using Maven.
6. Start the application using the selected hosting environment.

Build the application:

```bash
mvn clean package
```

The generated executable JAR can be started with:

```bash
java -jar target/library-management-system-*.jar
```

The exact JAR filename depends on the Maven project configuration.

The backend must be accessible to the frontend through the configured API URL.

### 6. Frontend Deployment

The frontend is developed with Angular 22.

Build the production version:

```bash
npm install
npx ng build --configuration production
```

The generated production files must be hosted by a web server or static hosting provider.

The frontend must use the correct backend API URL for the deployment environment.

The production configuration must not point to a local development address unless the frontend and backend are intentionally running on the same machine for testing.

### 7. Network and Security Configuration

A production deployment should follow these recommendations:

- Use HTTPS for public application traffic.
- Configure CORS to allow only trusted frontend origins.
- Keep database access private.
- Store JWT secrets outside the source code.
- Use strong administrator credentials.
- Restrict direct database access.
- Avoid exposing internal management services.
- Configure appropriate firewall rules.

The backend must continue enforcing authorization independently of frontend visibility or disabled controls.

### 8. Deployment Verification

After deployment, verify the following:

1. The frontend loads successfully.
2. The backend starts without configuration errors.
3. The backend connects to PostgreSQL.
4. Login works and returns a valid JWT.
5. Protected endpoints reject requests without valid authentication.
6. Role-based permissions work correctly.
7. Books can be consulted and managed according to permissions.
8. Loans can be created, searched, and returned according to permissions.
9. User management restrictions are enforced.
10. The `ADMIN_MASTER` protections remain active.
11. Database backups can be created and restored.

### 9. Backup and Recovery

A production environment should have a documented backup and recovery strategy.

Recommended practices:

- Schedule regular PostgreSQL backups.
- Store backups separately from the production database.
- Restrict access to backup files.
- Test restoration procedures periodically.
- Back up before schema changes or application upgrades.

A backup is not considered reliable until its restoration has been tested.

### 10. Current Deployment Status

The current project includes a Docker-based PostgreSQL development environment and independently executable frontend and backend applications.

The following production deployment capabilities should be considered separate implementation tasks:

- Backend containerization.
- Frontend containerization or static hosting configuration.
- Production reverse proxy configuration.
- HTTPS certificate management.
- Production CORS configuration.
- Automated deployment pipeline.
- Production monitoring and logging.

These capabilities must not be considered implemented until they have been configured and tested.

---

## Español

### 1. Descripción general

Este documento describe la arquitectura de despliegue y los pasos necesarios para preparar el Library Management System para un entorno de ejecución.

La aplicación está compuesta por tres componentes principales:

- **Frontend:** aplicación Angular 22.
- **Backend:** API REST desarrollada con Java 17 y Spring Boot.
- **Base de datos:** PostgreSQL 17.

El entorno actual de desarrollo utiliza Docker para PostgreSQL, mientras que el frontend y el backend pueden ejecutarse de manera independiente.

Un despliegue en producción requiere configuración adicional, medidas de seguridad e infraestructura.

### 2. Arquitectura de despliegue

La arquitectura recomendada para producción separa el frontend, el backend y la base de datos.

```text
                  CLIENTE
                     |
                     v
              FRONTEND ANGULAR
                     |
                     v
               API SPRING BOOT
                     |
                     v
                 POSTGRESQL
```

El frontend se comunica con el backend mediante solicitudes HTTP. El backend administra la lógica de negocio, autenticación, autorización y operaciones con la base de datos.

### 3. Configuración del entorno

La aplicación debe utilizar configuraciones específicas para cada entorno.

El backend requiere las siguientes variables de entorno:

| Variable | Propósito |
|---|---|
| `DB_URL` | URL de conexión a la base de datos |
| `DB_USERNAME` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |
| `JWT_SECRET` | Clave utilizada para firmar los tokens JWT |
| `ADMIN_MASTER_EMAIL` | Correo del administrador maestro |
| `ADMIN_MASTER_PASSWORD` | Contraseña del administrador maestro |
| `ADMIN_MASTER_NAME` | Nombre del administrador maestro |
| `ADMIN_MASTER_LASTNAME` | Apellido del administrador maestro |

Los valores sensibles deben configurarse de manera segura en la plataforma de despliegue.

No deben incluirse en el repositorio de código fuente.

### 4. Despliegue de la base de datos

La aplicación utiliza PostgreSQL 17.

Para producción:

- Utilizar una instancia dedicada de PostgreSQL o un servicio de base de datos administrado.
- No exponer públicamente el puerto de la base de datos, salvo que sea estrictamente necesario.
- Restringir el acceso a la infraestructura de la aplicación.
- Configurar respaldos periódicos.
- Proteger las credenciales de la base de datos.
- Verificar la existencia de los índices, restricciones, funciones y triggers necesarios.

La base de datos debe conservar las protecciones asociadas a la cuenta `ADMIN_MASTER`.

Estas incluyen:

- Un índice único parcial que impide múltiples cuentas maestras.
- Un trigger que impide modificar o desactivar la cuenta maestra.
- Un trigger que impide eliminar la cuenta maestra.

**Importante:** El proceso de despliegue debe conservar el esquema existente y sus mecanismos de seguridad. Antes de realizar cambios estructurales, debe crearse un respaldo de la base de datos.

### 5. Despliegue del backend

El backend es una aplicación Spring Boot que utiliza Java 17.

Antes del despliegue:

1. Configurar todas las variables de entorno requeridas.
2. Configurar la conexión con la base de datos de producción.
3. Generar y almacenar de forma segura la clave de firma JWT.
4. Verificar la configuración del administrador maestro.
5. Construir la aplicación utilizando Maven.
6. Iniciar la aplicación desde el entorno de alojamiento seleccionado.

Construir la aplicación:

```bash
mvn clean package
```

El archivo JAR ejecutable generado puede iniciarse con:

```bash
java -jar target/library-management-system-*.jar
```

El nombre exacto del archivo JAR depende de la configuración del proyecto Maven.

El backend debe estar disponible para el frontend mediante la URL de API configurada.

### 6. Despliegue del frontend

El frontend está desarrollado con Angular 22.

Construir la versión de producción:

```bash
npm install
npx ng build --configuration production
```

Los archivos de producción generados deben alojarse en un servidor web o proveedor de alojamiento estático.

El frontend debe utilizar la URL correcta del backend para el entorno de despliegue.

La configuración de producción no debe apuntar a una dirección local de desarrollo, salvo que el frontend y el backend estén ejecutándose intencionalmente en la misma máquina para pruebas.

### 7. Configuración de red y seguridad

Un despliegue en producción debe seguir estas recomendaciones:

- Utilizar HTTPS para el tráfico público.
- Configurar CORS para permitir únicamente orígenes frontend confiables.
- Mantener privado el acceso a la base de datos.
- Almacenar las claves JWT fuera del código fuente.
- Utilizar credenciales administrativas seguras.
- Restringir el acceso directo a la base de datos.
- Evitar exponer servicios internos de administración.
- Configurar reglas de firewall apropiadas.

El backend debe continuar aplicando la autorización independientemente de la visibilidad de los controles o botones desactivados en el frontend.

### 8. Verificación del despliegue

Después del despliegue, verifica lo siguiente:

1. El frontend carga correctamente.
2. El backend inicia sin errores de configuración.
3. El backend se conecta a PostgreSQL.
4. El inicio de sesión funciona y devuelve un JWT válido.
5. Los endpoints protegidos rechazan solicitudes sin autenticación válida.
6. Los permisos por roles funcionan correctamente.
7. Los libros pueden consultarse y gestionarse según los permisos.
8. Los préstamos pueden crearse, buscarse y devolverse según los permisos.
9. Se respetan las restricciones de gestión de usuarios.
10. Las protecciones de `ADMIN_MASTER` permanecen activas.
11. Se pueden crear y restaurar respaldos de la base de datos.

### 9. Respaldo y recuperación

Un entorno de producción debe contar con una estrategia documentada de respaldo y recuperación.

Prácticas recomendadas:

- Programar respaldos periódicos de PostgreSQL.
- Almacenar los respaldos por separado de la base de datos de producción.
- Restringir el acceso a los archivos de respaldo.
- Probar periódicamente los procedimientos de restauración.
- Realizar respaldos antes de cambios de esquema o actualizaciones de la aplicación.

Un respaldo no se considera confiable hasta que se haya probado su restauración.

### 10. Estado actual del despliegue

El proyecto actual incluye un entorno de desarrollo de PostgreSQL basado en Docker y aplicaciones frontend y backend que pueden ejecutarse de manera independiente.

Las siguientes capacidades de despliegue en producción deben considerarse tareas de implementación independientes:

- Contenerización del backend.
- Contenerización del frontend o configuración de alojamiento estático.
- Configuración de un proxy inverso para producción.
- Gestión de certificados HTTPS.
- Configuración de CORS para producción.
- Pipeline de despliegue automatizado.
- Monitoreo y registro de eventos en producción.

Estas capacidades no deben considerarse implementadas hasta que hayan sido configuradas y probadas.