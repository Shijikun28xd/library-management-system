# Database Documentation

# English

## 1. Overview

The Library Management System uses PostgreSQL as its relational database management system.

The database is organized into three main tables:

- `users`: Stores user accounts, credentials, roles, and account status.
- `books`: Stores book information, inventory quantities, and availability.
- `loans`: Stores loan transactions and their relationships with users and books.

The database schema uses primary keys, foreign keys, unique constraints, indexes, and triggers to maintain data integrity and enforce specific business rules.

**Database version:** PostgreSQL 17.11

## 2. Database Tables

### 2.1 Users

The `users` table stores registered users and their account information.

| Column | Data type | Constraints / Default |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| name | VARCHAR(255) | NOT NULL |
| lastname | VARCHAR(255) | NOT NULL |
| email | VARCHAR(255) | NOT NULL, UNIQUE |
| password | VARCHAR(100) | NOT NULL |
| role | VARCHAR(255) | NOT NULL, CHECK constraint |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE |

**Supported roles:**

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

The role constraint prevents values outside the supported roles from being stored.

The `active` column allows accounts to be deactivated without physically deleting their records.

### 2.2 Books

The `books` table stores the library's book catalog and inventory information.

| Column | Data type | Constraints / Default |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| title | VARCHAR(255) | NOT NULL |
| isbn | VARCHAR(255) | NOT NULL |
| language | VARCHAR(255) | NOT NULL |
| publication_date | DATE | NOT NULL |
| pages | INTEGER | NOT NULL |
| total_copies | INTEGER | NOT NULL |
| available_copies | INTEGER | NOT NULL |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE |
| version | BIGINT | NOT NULL, DEFAULT 0 |

The `total_copies` and `available_copies` columns represent the inventory quantities.

The `active` column supports logical deactivation of books.

The `version` column supports entity version tracking and optimistic locking.

### 2.3 Loans

The `loans` table stores loan transactions and connects users with books.

| Column | Data type | Constraints / Default |
|---|---|---|
| id | BIGINT | Primary Key, Identity |
| loan_date | DATE | Nullable |
| due_date | DATE | Nullable |
| return_date | DATE | Nullable |
| book_id | BIGINT | Foreign Key, Nullable |
| user_id | BIGINT | Foreign Key, Nullable |

The table references the `books` and `users` tables through foreign keys.

The `return_date` column can represent whether a loan has been returned.

## 3. Relationships

The database contains the following relationships:

- One user can have multiple loans.
- One book can appear in multiple loans.
- Each loan references one user and one book when the corresponding foreign keys are populated.

The relationships are implemented through:

- `loans.user_id` → `users.id`
- `loans.book_id` → `books.id`

Both foreign keys reference the primary keys of their respective tables.

## 4. Primary Keys and Constraints

The database defines primary keys for all three tables:

- `users_pkey`
- `books_pkey`
- `loans_pkey`

Additional constraints include:

- Unique email addresses in the `users` table.
- A role check constraint restricting user roles to the four supported values.
- Foreign key constraints connecting loans with users and books.

## 5. Indexes

The database includes a unique partial index:

`unique_admin_master`

This index guarantees that only one record can have the `ADMIN_MASTER` role.

It applies exclusively to rows where the role is `ADMIN_MASTER`.

## 6. ADMIN_MASTER Protection

The database implements additional protection for the master administrator through PostgreSQL functions and triggers.

### 6.1 Update Protection

The `protect_admin_master()` function prevents:

- Changing the `ADMIN_MASTER` role.
- Deactivating the `ADMIN_MASTER` account.

It is executed through the `trg_protect_admin_master` trigger before updates on the `users` table.

### 6.2 Delete Protection

The `prevent_admin_master_delete()` function prevents deletion of the master administrator.

It is executed through the `trg_prevent_admin_master_delete` trigger before deletions on the `users` table.

These database-level protections complement the application's authorization rules.

## 7. Identity Generation

The database uses identity columns to generate identifiers automatically.

The following sequences are associated with the primary keys:

- `users_id_seq`
- `books_id_seq`
- `loans_id_seq`

Each sequence starts at 1 and increments by 1.

## 8. Data Integrity

Data integrity is supported through:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Role validation.
- Unique partial indexing.
- Database triggers.
- Non-null constraints.

These mechanisms help preserve consistency and enforce important business rules at the database level.

---

# Documentación de la Base de Datos

# Español

## 1. Descripción general

El Library Management System utiliza PostgreSQL como sistema de gestión de bases de datos relacionales.

La base de datos está organizada en tres tablas principales:

- `users`: Almacena las cuentas de usuario, credenciales, roles y estado de las cuentas.
- `books`: Almacena la información de los libros, cantidades del inventario y disponibilidad.
- `loans`: Almacena las transacciones de préstamos y sus relaciones con usuarios y libros.

El esquema utiliza claves primarias, claves foráneas, restricciones de unicidad, índices y triggers para mantener la integridad de los datos y aplicar reglas de negocio específicas.

**Versión de la base de datos:** PostgreSQL 17.11

## 2. Tablas de la base de datos

### 2.1 Users (Usuarios)

La tabla `users` almacena los usuarios registrados y la información de sus cuentas.

| Columna | Tipo de dato | Restricciones / Valor predeterminado |
|---|---|---|
| id | BIGINT | Clave primaria, Identity |
| name | VARCHAR(255) | NOT NULL |
| lastname | VARCHAR(255) | NOT NULL |
| email | VARCHAR(255) | NOT NULL, UNIQUE |
| password | VARCHAR(100) | NOT NULL |
| role | VARCHAR(255) | NOT NULL, restricción CHECK |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE |

**Roles permitidos:**

- `USER`
- `EMPLOYEE`
- `ADMIN`
- `ADMIN_MASTER`

La restricción sobre el rol impide almacenar valores diferentes de los cuatro roles permitidos.

La columna `active` permite desactivar cuentas sin eliminar físicamente sus registros.

### 2.2 Books (Libros)

La tabla `books` almacena el catálogo de libros y la información del inventario de la biblioteca.

| Columna | Tipo de dato | Restricciones / Valor predeterminado |
|---|---|---|
| id | BIGINT | Clave primaria, Identity |
| title | VARCHAR(255) | NOT NULL |
| isbn | VARCHAR(255) | NOT NULL |
| language | VARCHAR(255) | NOT NULL |
| publication_date | DATE | NOT NULL |
| pages | INTEGER | NOT NULL |
| total_copies | INTEGER | NOT NULL |
| available_copies | INTEGER | NOT NULL |
| active | BOOLEAN | NOT NULL, DEFAULT TRUE |
| version | BIGINT | NOT NULL, DEFAULT 0 |

Las columnas `total_copies` y `available_copies` representan las cantidades del inventario.

La columna `active` permite realizar una desactivación lógica de los libros.

La columna `version` permite llevar el control de versiones de las entidades y soportar el bloqueo optimista.

### 2.3 Loans (Préstamos)

La tabla `loans` almacena las transacciones de préstamos y relaciona usuarios con libros.

| Columna | Tipo de dato | Restricciones / Valor predeterminado |
|---|---|---|
| id | BIGINT | Clave primaria, Identity |
| loan_date | DATE | Permite NULL |
| due_date | DATE | Permite NULL |
| return_date | DATE | Permite NULL |
| book_id | BIGINT | Clave foránea, permite NULL |
| user_id | BIGINT | Clave foránea, permite NULL |

La tabla referencia las tablas `books` y `users` mediante claves foráneas.

La columna `return_date` permite representar si un préstamo ha sido devuelto.

## 3. Relaciones

La base de datos contiene las siguientes relaciones:

- Un usuario puede tener múltiples préstamos.
- Un libro puede aparecer en múltiples préstamos.
- Cada préstamo referencia un usuario y un libro cuando las correspondientes claves foráneas tienen valores.

Las relaciones se implementan mediante:

- `loans.user_id` → `users.id`
- `loans.book_id` → `books.id`

Ambas claves foráneas hacen referencia a las claves primarias de sus respectivas tablas.

## 4. Claves primarias y restricciones

La base de datos define claves primarias para las tres tablas:

- `users_pkey`
- `books_pkey`
- `loans_pkey`

También existen las siguientes restricciones:

- Correos electrónicos únicos en la tabla `users`.
- Una restricción CHECK que limita los roles a los cuatro valores permitidos.
- Restricciones de claves foráneas que relacionan los préstamos con usuarios y libros.

## 5. Índices

La base de datos incluye un índice único parcial:

`unique_admin_master`

Este índice garantiza que solamente un registro pueda tener el rol `ADMIN_MASTER`.

Se aplica exclusivamente a las filas cuyo rol es `ADMIN_MASTER`.

## 6. Protección del ADMIN_MASTER

La base de datos implementa mecanismos adicionales de protección para el administrador maestro mediante funciones y triggers de PostgreSQL.

### 6.1 Protección contra modificaciones

La función `protect_admin_master()` impide:

- Cambiar el rol del `ADMIN_MASTER`.
- Desactivar la cuenta del `ADMIN_MASTER`.

Se ejecuta mediante el trigger `trg_protect_admin_master` antes de realizar actualizaciones sobre la tabla `users`.

### 6.2 Protección contra eliminación

La función `prevent_admin_master_delete()` impide eliminar al administrador maestro.

Se ejecuta mediante el trigger `trg_prevent_admin_master_delete` antes de realizar eliminaciones sobre la tabla `users`.

Estas protecciones a nivel de base de datos complementan las reglas de autorización de la aplicación.

## 7. Generación de identificadores

La base de datos utiliza columnas Identity para generar identificadores automáticamente.

Las siguientes secuencias están asociadas a las claves primarias:

- `users_id_seq`
- `books_id_seq`
- `loans_id_seq`

Cada secuencia comienza en 1 y aumenta de uno en uno.

## 8. Integridad de los datos

La integridad de los datos se mantiene mediante:

- Claves primarias.
- Claves foráneas.
- Restricciones de unicidad.
- Validación de roles.
- Índices únicos parciales.
- Triggers de protección.
- Restricciones de valores no nulos.

Estos mecanismos ayudan a mantener la consistencia y aplicar reglas importantes del negocio a nivel de base de datos.