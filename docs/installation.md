# Installation and Setup Guide / Guía de instalación y configuración

## English

### 1. Overview

This document explains how to prepare the development environment and run the Library Management System locally.

The application consists of three main components:

- **Backend:** Java 17 and Spring Boot.
- **Frontend:** Angular 22 and TypeScript.
- **Database:** PostgreSQL 17, which can run in Docker.

The backend exposes the REST API, the frontend provides the user interface, and PostgreSQL stores application data.

### 2. Prerequisites

Install the following software before starting:

| Software | Version / Requirement | Purpose |
|---|---|---|
| Java JDK | 17 | Backend runtime and development |
| Apache Maven | Compatible with the project | Backend build management |
| Node.js | Compatible with Angular 22 | Frontend runtime and package management |
| npm | Compatible with the installed Node.js version | Frontend dependencies |
| Docker Desktop | Current version | PostgreSQL container |
| PostgreSQL | 17 | Relational database |
| Visual Studio Code | Recommended | Frontend development |
| Spring Tool Suite / Eclipse | Recommended | Backend development |
| Postman | Optional | API testing |

Verify the installations:

```powershell
java -version
mvn -version
node -v
npm -v
docker --version
```

### 3. Database Setup

The application uses PostgreSQL.

#### Option A: Run PostgreSQL with Docker

Create the database container:

```powershell
docker run --name library-postgres `
  -e POSTGRES_DB=library_db `
  -e POSTGRES_USER=library_user `
  -e POSTGRES_PASSWORD=YOUR_DB_PASSWORD `
  -p 5432:5432 `
  -d postgres:17
```

Replace `YOUR_DB_PASSWORD` with a secure password.

Verify that the container is running:

```powershell
docker ps
```

If the container already exists, start it instead of creating another one:

```powershell
docker start library-postgres
```

#### Database configuration

| Property | Value |
|---|---|
| Database name | `library_db` |
| Database user | `library_user` |
| Database port | `5432` |
| Database host | `localhost` |
| Database engine | PostgreSQL 17 |

The database connection URL is:

```text
jdbc:postgresql://localhost:5432/library_db
```

The application uses Hibernate with `spring.jpa.hibernate.ddl-auto=update` to update the database schema according to the entity mappings.

**Important:** For an existing database, create a backup before applying structural changes. Do not assume that Hibernate replaces a database backup or performs data migrations.

### 4. Backend Configuration

Open the Spring Boot backend project in Spring Tool Suite, Eclipse, or another Java IDE.

Configure the environment variables required by `application.properties`.

Required variables:

| Variable | Description |
|---|---|
| `DB_URL` | PostgreSQL JDBC connection URL |
| `DB_USERNAME` | Database username |
| `DB_PASSWORD` | Database password |
| `JWT_SECRET` | Base64-encoded secret used to sign JWTs |
| `ADMIN_MASTER_EMAIL` | Initial master administrator email |
| `ADMIN_MASTER_PASSWORD` | Initial master administrator password |

Optional variables:

| Variable | Default |
|---|---|
| `ADMIN_MASTER_NAME` | `Admin` |
| `ADMIN_MASTER_LASTNAME` | `Master` |

Example configuration using PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/library_db"
$env:DB_USERNAME="library_user"
$env:DB_PASSWORD="YOUR_DB_PASSWORD"

$env:JWT_SECRET="YOUR_BASE64_JWT_SECRET"

$env:ADMIN_MASTER_EMAIL="master@example.com"
$env:ADMIN_MASTER_PASSWORD="YOUR_MASTER_PASSWORD"

$env:ADMIN_MASTER_NAME="Admin"
$env:ADMIN_MASTER_LASTNAME="Master"
```

Replace all example credentials with your own secure values.

#### JWT secret generation

The project includes a `JwtKeyGenerator` class that generates a key suitable for HS256 and prints its Base64 representation.

Run this utility from the backend project using the configured project dependencies. Copy the generated value into `JWT_SECRET`.

Do not publish the secret or commit it to the repository.

#### ADMIN_MASTER initialization

On application startup, `DataInitializer` checks the master administrator account.

The initialization process:

1. Validates that the master email and password are configured.
2. Checks whether an `ADMIN_MASTER` account already exists.
3. Rejects startup if multiple master accounts exist.
4. Rejects startup if the existing master account is inactive.
5. Checks that the configured email is not already assigned to another account.
6. Creates the master account if none exists, encoding its password with BCrypt.

The master account is initialized automatically. Its credentials must be configured before starting the backend.

### 5. Run the Backend

Make sure PostgreSQL is running and the required environment variables are configured.

From the backend project directory, execute:

```powershell
mvn spring-boot:run
```

Alternatively, run the main application class from the Java IDE:

```text
LibraryManagementSystemApplication
```

The backend normally starts on:

```text
http://localhost:8080
```

Check the application console for successful startup and database connection messages.

### 6. Frontend Setup

Open the Angular frontend project in Visual Studio Code.

Navigate to the directory containing `package.json`:

```powershell
cd path\to\frontend
```

Install the project dependencies:

```powershell
npm install
```

Start the Angular development server:

```powershell
npx ng serve
```

The frontend is normally available at:

```text
http://localhost:4200
```

Keep the frontend and backend running in separate terminals.

### 7. Verify the Installation

Perform the following checks:

1. Confirm that the PostgreSQL Docker container is running.
2. Confirm that the Spring Boot backend starts without database or configuration errors.
3. Confirm that the Angular development server starts successfully.
4. Open the frontend in a browser.
5. Log in using the configured `ADMIN_MASTER` credentials.
6. Verify that the main application modules are accessible.
7. Test authentication and API requests.

### 8. Common Setup Issues

| Problem | Possible cause | Suggested check |
|---|---|---|
| Database connection refused | PostgreSQL is stopped or the port is incorrect | Check Docker container status and port 5432 |
| Database authentication failure | Incorrect database credentials | Verify `DB_USERNAME` and `DB_PASSWORD` |
| JWT configuration error | Missing or invalid secret | Verify `JWT_SECRET` |
| ADMIN_MASTER initialization failure | Missing credentials or conflicting database account | Review the startup logs and master account |
| Maven build failure | Incorrect Java version or unresolved dependencies | Check Java 17 and Maven configuration |
| Angular dependency error | Incompatible Node.js version or missing dependencies | Check Node.js and run `npm install` |
| Port already in use | Another process is using the required port | Check ports 8080, 4200, and 5432 |

### 9. Development Notes

- Keep database credentials and JWT secrets outside the source code.
- Do not commit `.env` files or other files containing private credentials.
- Back up the PostgreSQL database before significant changes.
- Use separate development and production configurations.
- Do not expose the master administrator credentials in public repositories.

---

## Español

### 1. Descripción general

Este documento explica cómo preparar el entorno de desarrollo y ejecutar localmente el Library Management System.

La aplicación está compuesta por tres componentes principales:

- **Backend:** Java 17 y Spring Boot.
- **Frontend:** Angular 22 y TypeScript.
- **Base de datos:** PostgreSQL 17, que puede ejecutarse en Docker.

El backend expone la API REST, el frontend proporciona la interfaz de usuario y PostgreSQL almacena los datos de la aplicación.

### 2. Requisitos previos

Instala los siguientes programas antes de comenzar:

| Software | Versión / Requisito | Propósito |
|---|---|---|
| Java JDK | 17 | Ejecución y desarrollo del backend |
| Apache Maven | Compatible con el proyecto | Gestión y construcción del backend |
| Node.js | Compatible con Angular 22 | Ejecución del frontend y gestión de paquetes |
| npm | Compatible con Node.js instalado | Dependencias del frontend |
| Docker Desktop | Versión actual | Contenedor de PostgreSQL |
| PostgreSQL | 17 | Base de datos relacional |
| Visual Studio Code | Recomendado | Desarrollo frontend |
| Spring Tool Suite / Eclipse | Recomendado | Desarrollo backend |
| Postman | Opcional | Pruebas de la API |

Verifica las instalaciones:

```powershell
java -version
mvn -version
node -v
npm -v
docker --version
```

### 3. Configuración de la base de datos

La aplicación utiliza PostgreSQL.

#### Opción A: Ejecutar PostgreSQL con Docker

Crea el contenedor de la base de datos:

```powershell
docker run --name library-postgres `
  -e POSTGRES_DB=library_db `
  -e POSTGRES_USER=library_user `
  -e POSTGRES_PASSWORD=TU_PASSWORD_DB `
  -p 5432:5432 `
  -d postgres:17
```

Reemplaza `TU_PASSWORD_DB` por una contraseña segura.

Verifica que el contenedor esté ejecutándose:

```powershell
docker ps
```

Si el contenedor ya existe, inícialo en lugar de crear otro:

```powershell
docker start library-postgres
```

#### Configuración de la base de datos

| Propiedad | Valor |
|---|---|
| Nombre de la base de datos | `library_db` |
| Usuario | `library_user` |
| Puerto | `5432` |
| Host | `localhost` |
| Motor de base de datos | PostgreSQL 17 |

La URL de conexión es:

```text
jdbc:postgresql://localhost:5432/library_db
```

La aplicación utiliza Hibernate con `spring.jpa.hibernate.ddl-auto=update` para actualizar el esquema de la base de datos según los mapeos de las entidades.

**Importante:** Si ya existe una base de datos, realiza un respaldo antes de aplicar cambios estructurales. No asumas que Hibernate reemplaza un respaldo o realiza migraciones de datos.

### 4. Configuración del backend

Abre el proyecto Spring Boot en Spring Tool Suite, Eclipse u otro IDE de Java.

Configura las variables de entorno requeridas por `application.properties`.

Variables obligatorias:

| Variable | Descripción |
|---|---|
| `DB_URL` | URL de conexión JDBC a PostgreSQL |
| `DB_USERNAME` | Usuario de la base de datos |
| `DB_PASSWORD` | Contraseña de la base de datos |
| `JWT_SECRET` | Clave secreta codificada en Base64 para firmar JWT |
| `ADMIN_MASTER_EMAIL` | Correo del administrador maestro inicial |
| `ADMIN_MASTER_PASSWORD` | Contraseña inicial del administrador maestro |

Variables opcionales:

| Variable | Valor predeterminado |
|---|---|
| `ADMIN_MASTER_NAME` | `Admin` |
| `ADMIN_MASTER_LASTNAME` | `Master` |

Ejemplo de configuración en PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/library_db"
$env:DB_USERNAME="library_user"
$env:DB_PASSWORD="TU_PASSWORD_DB"

$env:JWT_SECRET="TU_CLAVE_JWT_BASE64"

$env:ADMIN_MASTER_EMAIL="master@example.com"
$env:ADMIN_MASTER_PASSWORD="TU_PASSWORD_MASTER"

$env:ADMIN_MASTER_NAME="Admin"
$env:ADMIN_MASTER_LASTNAME="Master"
```

Reemplaza todas las credenciales de ejemplo por valores seguros propios.

#### Generación de la clave JWT

El proyecto incluye una clase `JwtKeyGenerator` que genera una clave compatible con HS256 y muestra su representación en Base64.

Ejecuta esta utilidad desde el proyecto backend utilizando las dependencias configuradas. Copia el valor generado en `JWT_SECRET`.

No publiques esta clave ni la incluyas en el repositorio.

#### Inicialización de ADMIN_MASTER

Al iniciar la aplicación, `DataInitializer` verifica la cuenta del administrador maestro.

El proceso de inicialización:

1. Comprueba que el correo y la contraseña del administrador maestro estén configurados.
2. Busca si ya existe una cuenta con rol `ADMIN_MASTER`.
3. Impide el inicio si encuentra varias cuentas maestras.
4. Impide el inicio si la cuenta maestra existente está inactiva.
5. Comprueba que el correo configurado no esté asignado a otra cuenta.
6. Crea la cuenta maestra si todavía no existe, codificando su contraseña mediante BCrypt.

La cuenta maestra se inicializa automáticamente. Sus credenciales deben configurarse antes de iniciar el backend.

### 5. Ejecutar el backend

Asegúrate de que PostgreSQL esté funcionando y de que las variables de entorno estén configuradas.

Desde el directorio del proyecto backend, ejecuta:

```powershell
mvn spring-boot:run
```

También puedes ejecutar la clase principal desde el IDE:

```text
LibraryManagementSystemApplication
```

Normalmente, el backend estará disponible en:

```text
http://localhost:8080
```

Revisa la consola de la aplicación para confirmar el inicio correcto y la conexión con la base de datos.

### 6. Configuración del frontend

Abre el proyecto Angular en Visual Studio Code.

Navega hasta el directorio que contiene `package.json`:

```powershell
cd ruta\al\frontend
```

Instala las dependencias:

```powershell
npm install
```

Inicia el servidor de desarrollo Angular:

```powershell
npx ng serve
```

Normalmente, el frontend estará disponible en:

```text
http://localhost:4200
```

Mantén el frontend y el backend ejecutándose en terminales independientes.

### 7. Verificar la instalación

Realiza las siguientes comprobaciones:

1. Confirma que el contenedor Docker de PostgreSQL esté funcionando.
2. Confirma que el backend Spring Boot inicie sin errores de conexión o configuración.
3. Confirma que el servidor de desarrollo Angular inicie correctamente.
4. Abre el frontend en el navegador.
5. Inicia sesión utilizando las credenciales configuradas de `ADMIN_MASTER`.
6. Verifica que los módulos principales de la aplicación estén disponibles.
7. Prueba la autenticación y las solicitudes a la API.

### 8. Problemas comunes de instalación

| Problema | Posible causa | Comprobación sugerida |
|---|---|---|
| Conexión a la base de datos rechazada | PostgreSQL está detenido o el puerto es incorrecto | Comprueba el contenedor Docker y el puerto 5432 |
| Error de autenticación de PostgreSQL | Credenciales incorrectas | Verifica `DB_USERNAME` y `DB_PASSWORD` |
| Error de configuración JWT | Clave ausente o inválida | Verifica `JWT_SECRET` |
| Error al inicializar ADMIN_MASTER | Credenciales ausentes o cuenta conflictiva | Revisa los logs y la cuenta maestra |
| Error de compilación Maven | Versión de Java incorrecta o dependencias sin resolver | Comprueba Java 17 y Maven |
| Error de dependencias Angular | Versión incompatible de Node.js o dependencias faltantes | Comprueba Node.js y ejecuta `npm install` |
| Puerto ocupado | Otro proceso utiliza el puerto requerido | Comprueba los puertos 8080, 4200 y 5432 |

### 9. Consideraciones de desarrollo

- Mantén las credenciales de la base de datos y las claves JWT fuera del código fuente.
- No subas archivos `.env` ni otros archivos que contengan credenciales privadas.
- Realiza respaldos de PostgreSQL antes de cambios importantes.
- Utiliza configuraciones independientes para desarrollo y producción.
- No expongas las credenciales de `ADMIN_MASTER` en repositorios públicos.