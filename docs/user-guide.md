# User Guide — Library Management System
# Guía de Usuario — Sistema de Gestión de Biblioteca

**Version:** 1.0  
**Document type:** User Manual  
**Languages:** English / Spanish

---

# English

## 1. Introduction

The Library Management System is a web application designed to manage library operations, including books, loans, and user accounts.

The application provides different features depending on the authenticated user's role. These permissions help ensure that each user can access the operations assigned to their responsibilities.

This guide explains how to access the application and use its main modules.

## 2. Accessing the Application

### 2.1 Logging In

1. Open the application using the URL provided by the system administrator.
2. Enter your registered email address.
3. Enter your password.
4. Submit the login form.

If the credentials are valid, the application will open the main dashboard.

If authentication fails, verify your email address and password before trying again.

### 2.2 Creating an Account

The application provides a registration option for regular users.

To create an account:

1. Open the account registration option on the login screen.
2. Enter your first name and last name.
3. Enter a valid email address.
4. Create a password that meets the form requirements.
5. Submit the registration form.

Public registration creates a regular `USER` account. Administrative roles cannot be assigned through public registration.

### 2.3 Session Management

After logging in, the application maintains an authenticated session using a JSON Web Token (JWT).

For security reasons, the token has a configured lifetime of one hour. When the session expires or the server rejects an authenticated request, the application clears the local session and redirects the user to the login screen.

Use the **Log out** option in the sidebar when you finish using the application.

## 3. Application Navigation

After authentication, the sidebar provides access to the main sections:

- **Home:** Opens the main dashboard.
- **Books:** Opens the book management module.
- **Users:** Opens the user management module.
- **Loans:** Opens the loan management module.
- **Log out:** Ends the current session.

The sidebar also displays the authenticated user's email address and role.

The operations available inside each module depend on the user's permissions.

## 4. User Roles and Permissions

The application supports four roles:

| Role | Description |
|---|---|
| `USER` | Regular library user. |
| `EMPLOYEE` | Library employee with operational permissions. |
| `ADMIN` | Administrator with user and library management permissions. |
| `ADMIN_MASTER` | Master administrator responsible for managing administrative accounts. |

Permissions are enforced by the backend. Some unavailable operations may remain visible in the interface but disabled.

### General permissions

| Operation | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|:---:|:---:|:---:|:---:|
| Consult books | Yes | Yes | Yes | Yes |
| Create books | No | Yes | Yes | Yes |
| Modify books | No | Yes | Yes | Yes |
| Delete books | No | Yes | Yes | Yes |
| Register loans | Yes | Yes | Yes | Yes |
| Consult own loans | Yes | Yes | Yes | Yes |
| Search all loans | No | Yes | Yes | Yes |
| Manage other user accounts | No | No | Yes* | Yes |
| Create administrative accounts | No | No | No | Yes |
| Modify own profile | Yes | Yes | Yes | Yes |

\* Administrative account modifications are subject to additional restrictions. An ordinary `ADMIN` cannot modify another `ADMIN` account or assign the `ADMIN` role. Only `ADMIN_MASTER` can manage normal administrator accounts.

## 5. Books Module

The Books module allows authorized users to register, consult, and modify library books.

### 5.1 Main Menu

The module provides the following operations:

- **Create Book**
- **Consult Books**
- **Modify Book**

The available operations depend on the authenticated user's role.

### 5.2 Creating a Book

Users with book-management permissions can register a new book.

1. Open the Books module.
2. Select **Create Book**.
3. Complete the book information.
4. Submit the form.

The book form includes information such as:

- Title
- ISBN
- Publication date
- Language
- Number of pages
- Total copies

The application validates the information entered before submitting the request.

### 5.3 Consulting Books

The consultation section allows users to search for books using available filters:

- Book ID
- Title
- ISBN
- Language

Users can enter one or more search criteria to narrow the results.

The results display the available book information, including its identifier.

### 5.4 Modifying a Book

Users with book-management permissions can search for a book and update its information.

1. Open **Modify Book**.
2. Locate the book using its available search criteria.
3. Select the corresponding book.
4. Update the editable fields.
5. Submit the changes.

### 5.5 Deleting a Book

The application provides a delete operation for authorized staff.

Book deletion follows the backend's logical-deletion behavior rather than being treated as an ordinary permanent removal from the database.

The operation may be unavailable to regular users.

## 6. Loans Module

The Loans module manages book loans and returns.

The module displays a different heading depending on the authenticated user's role:

- Regular users see **My Loans**.
- Staff users see **Loan Management**.

### 6.1 Registering a Loan

All authenticated roles can register a loan.

1. Open the Loans module.
2. Enter the ID of the book.
3. If you are an `EMPLOYEE`, `ADMIN`, or `ADMIN_MASTER`, enter the ID of the recipient user.
4. Submit the loan registration.

Regular users register loans for themselves. Staff users can specify the recipient user.

The backend validates the request and applies the loan rules.

### 6.2 Consulting Loans

Regular users can consult their own loans.

Employees and administrators can search all loans using the available filters:

- User ID
- Book ID
- Start date
- End date

Staff users can also select **Consult All** to retrieve loans without applying specific filters.

### 6.3 Understanding Loan Results

The loan results display:

- Loan ID
- Book ID
- User
- Loan date
- Due date
- Return date
- Loan status
- Available actions

The status is displayed as:

- **Active:** The loan has not been returned.
- **Returned:** A return date has been registered.

If the return date is pending, the application displays it as pending.

### 6.4 Registering a Return

A loan can be returned using the **Register Return** action when the authenticated user has permission to perform that operation.

- Regular users can return their own loans.
- Employees and administrators can return loans according to their staff permissions.

Once the return is registered, the loan status changes to returned.

### 6.5 Search Results and Pagination

Staff users can navigate through loan results using pagination.

The available page sizes are:

- 5 loans
- 10 loans
- 20 loans

The interface provides previous and next page navigation.

Regular users consult their own loan history and do not use the administrative search pagination.

## 7. Users Module

The Users module provides account consultation and management features according to the authenticated user's role.

### 7.1 Consulting Users

Employees and administrators can access user consultation.

Available search options include:

- Search by user ID
- Filter by role
- Filter by account status
- Consult all users

The information displayed depends on the data returned by the application.

### 7.2 Creating a Regular User

Authorized staff can create regular user accounts.

1. Open the Users module.
2. Select **Create User**.
3. Enter the user's first name and last name.
4. Enter an email address.
5. Enter a password.
6. Submit the form.

The regular user registration operation creates an account with the `USER` role.

### 7.3 Creating an Administrative User

Only `ADMIN_MASTER` can create administrative accounts.

The master administrator can create accounts with either of these roles:

- `EMPLOYEE`
- `ADMIN`

The form requires the user's name, last name, email address, password, and assigned role.

### 7.4 Modifying User Accounts

Authorized administrators can search for a user by ID and modify the fields permitted by their role.

The application applies additional restrictions:

- An ordinary `ADMIN` cannot modify another `ADMIN` account.
- An ordinary `ADMIN` cannot assign the `ADMIN` role.
- `ADMIN_MASTER` can manage normal administrative accounts.
- The `ADMIN_MASTER` account cannot be modified through normal administrative operations.

The account status can also be managed by authorized administrators.

### 7.5 Modifying Your Own Profile

All authenticated users can access **Modify My Profile**.

This section allows users to update their own personal information, including:

- First name
- Last name
- Email address
- Password

Changing your own profile does not provide permission to change your role or administrative status.

## 8. Security and Good Practices

To protect library information and user accounts:

- Do not share your password.
- Log out when using a shared computer.
- Do not leave an authenticated session unattended.
- Use only the operations authorized for your role.
- Contact the system administrator if you experience access problems.

The application uses role-based permissions and authenticated requests to protect its operations.

## 9. Troubleshooting

| Situation | Recommended action |
|---|---|
| Login is rejected | Verify your email address and password. |
| The application redirects to login | Your session may have expired. Log in again. |
| An operation is disabled | Your role may not have permission to perform it. |
| An operation returns an authorization error | Contact an administrator if you believe you should have access. |
| A search returns no results | Verify the search criteria and identifiers. |
| A form displays an error | Review the required fields and validation rules. |

## 10. Support

For account, permission, or application-related issues, contact the person responsible for administering the Library Management System.

---

# Español

## 1. Introducción

El Sistema de Gestión de Biblioteca es una aplicación web diseñada para administrar las operaciones de una biblioteca, incluyendo libros, préstamos y cuentas de usuario.

La aplicación ofrece diferentes funcionalidades según el rol del usuario autenticado. Estos permisos permiten que cada persona acceda a las operaciones correspondientes a sus responsabilidades.

Esta guía explica cómo acceder a la aplicación y utilizar sus módulos principales.

## 2. Acceso a la aplicación

### 2.1 Iniciar sesión

1. Abre la aplicación utilizando la dirección proporcionada por el administrador del sistema.
2. Introduce tu correo electrónico registrado.
3. Introduce tu contraseña.
4. Envía el formulario de inicio de sesión.

Si las credenciales son válidas, accederás al panel principal.

Si la autenticación falla, verifica tu correo electrónico y contraseña antes de intentarlo nuevamente.

### 2.2 Crear una cuenta

La aplicación ofrece una opción de registro para usuarios regulares.

Para crear una cuenta:

1. Abre la opción de registro disponible en la pantalla de inicio de sesión.
2. Introduce tu nombre y apellido.
3. Introduce una dirección de correo electrónico válida.
4. Crea una contraseña que cumpla los requisitos del formulario.
5. Envía el formulario de registro.

El registro público crea una cuenta con el rol `USER`. No es posible asignar roles administrativos mediante el registro público.

### 2.3 Administración de la sesión

Después de iniciar sesión, la aplicación mantiene una sesión autenticada mediante un JSON Web Token (JWT).

Por motivos de seguridad, el token tiene una duración configurada de una hora. Cuando la sesión expira o el servidor rechaza una solicitud autenticada, la aplicación limpia la sesión local y redirige al usuario a la pantalla de inicio de sesión.

Utiliza la opción **Cerrar sesión** de la barra lateral cuando termines de utilizar la aplicación.

## 3. Navegación de la aplicación

Después de autenticarte, la barra lateral permite acceder a las secciones principales:

- **Inicio:** Abre el panel principal.
- **Libros:** Abre el módulo de gestión de libros.
- **Usuarios:** Abre el módulo de gestión de usuarios.
- **Préstamos:** Abre el módulo de gestión de préstamos.
- **Cerrar sesión:** Finaliza la sesión actual.

La barra lateral también muestra el correo electrónico y el rol del usuario autenticado.

Las operaciones disponibles dentro de cada módulo dependen de los permisos del usuario.

## 4. Roles y permisos de usuario

La aplicación contempla cuatro roles:

| Rol | Descripción |
|---|---|
| `USER` | Usuario regular de la biblioteca. |
| `EMPLOYEE` | Empleado de biblioteca con permisos operativos. |
| `ADMIN` | Administrador con permisos de gestión de usuarios y biblioteca. |
| `ADMIN_MASTER` | Administrador maestro responsable de gestionar las cuentas administrativas. |

Los permisos se aplican en el backend. Algunas operaciones no disponibles pueden permanecer visibles en la interfaz, pero deshabilitadas.

### Permisos generales

| Operación | USER | EMPLOYEE | ADMIN | ADMIN_MASTER |
|---|:---:|:---:|:---:|:---:|
| Consultar libros | Sí | Sí | Sí | Sí |
| Crear libros | No | Sí | Sí | Sí |
| Modificar libros | No | Sí | Sí | Sí |
| Eliminar libros | No | Sí | Sí | Sí |
| Registrar préstamos | Sí | Sí | Sí | Sí |
| Consultar préstamos propios | Sí | Sí | Sí | Sí |
| Buscar todos los préstamos | No | Sí | Sí | Sí |
| Gestionar otras cuentas de usuario | No | No | Sí* | Sí |
| Crear cuentas administrativas | No | No | No | Sí |
| Modificar perfil propio | Sí | Sí | Sí | Sí |

\* La modificación de cuentas administrativas está sujeta a restricciones adicionales. Un `ADMIN` normal no puede modificar otra cuenta `ADMIN` ni asignar el rol `ADMIN`. Únicamente `ADMIN_MASTER` puede gestionar las cuentas de administradores normales.

## 5. Módulo de libros

El módulo de Libros permite registrar, consultar y modificar libros de la biblioteca a los usuarios autorizados.

### 5.1 Menú principal

El módulo ofrece las siguientes operaciones:

- **Crear libro**
- **Consultar libros**
- **Modificar libro**

Las operaciones disponibles dependen del rol del usuario autenticado.

### 5.2 Crear un libro

Los usuarios con permisos de gestión de libros pueden registrar nuevos ejemplares.

1. Abre el módulo de Libros.
2. Selecciona **Crear libro**.
3. Completa la información del libro.
4. Envía el formulario.

El formulario incluye información como:

- Título
- ISBN
- Fecha de publicación
- Idioma
- Número de páginas
- Cantidad total de ejemplares

La aplicación valida la información introducida antes de enviar la solicitud.

### 5.3 Consultar libros

La sección de consulta permite buscar libros mediante los filtros disponibles:

- ID del libro
- Título
- ISBN
- Idioma

Puedes introducir uno o varios criterios de búsqueda para reducir los resultados.

Los resultados muestran la información disponible del libro, incluyendo su identificador.

### 5.4 Modificar un libro

Los usuarios con permisos de gestión pueden buscar un libro y actualizar su información.

1. Abre **Modificar libro**.
2. Localiza el libro utilizando los criterios de búsqueda disponibles.
3. Selecciona el libro correspondiente.
4. Actualiza los campos permitidos.
5. Envía los cambios.

### 5.5 Eliminar un libro

La aplicación ofrece una operación de eliminación para el personal autorizado.

La eliminación de libros sigue el comportamiento de eliminación lógica implementado en el backend, en lugar de tratarse como una eliminación física ordinaria de la base de datos.

Esta operación puede estar deshabilitada para los usuarios regulares.

## 6. Módulo de préstamos

El módulo de Préstamos permite gestionar los préstamos y las devoluciones de libros.

El título del módulo cambia según el rol autenticado:

- Los usuarios regulares ven **Mis préstamos**.
- El personal autorizado ve **Gestión de préstamos**.

### 6.1 Registrar un préstamo

Todos los roles autenticados pueden registrar un préstamo.

1. Abre el módulo de Préstamos.
2. Introduce el ID del libro.
3. Si eres `EMPLOYEE`, `ADMIN` o `ADMIN_MASTER`, introduce el ID del usuario destinatario.
4. Envía el registro del préstamo.

Los usuarios regulares registran préstamos para sí mismos. El personal puede especificar el usuario destinatario.

El backend valida la solicitud y aplica las reglas correspondientes al préstamo.

### 6.2 Consultar préstamos

Los usuarios regulares pueden consultar sus propios préstamos.

Los empleados y administradores pueden buscar todos los préstamos mediante los filtros disponibles:

- ID del usuario
- ID del libro
- Fecha inicial
- Fecha final

El personal también puede seleccionar **Consultar todos** para recuperar préstamos sin aplicar filtros específicos.

### 6.3 Interpretar los resultados

Los resultados de préstamos muestran:

- ID del préstamo
- ID del libro
- Usuario
- Fecha del préstamo
- Fecha límite
- Fecha de devolución
- Estado del préstamo
- Acciones disponibles

El estado se muestra de la siguiente manera:

- **Activo:** El préstamo todavía no ha sido devuelto.
- **Devuelto:** Se ha registrado una fecha de devolución.

Cuando la fecha de devolución está pendiente, la aplicación la muestra como pendiente.

### 6.4 Registrar una devolución

Un préstamo puede devolverse mediante la acción **Registrar devolución** cuando el usuario autenticado tiene permiso para realizar esa operación.

- Los usuarios regulares pueden devolver sus propios préstamos.
- Los empleados y administradores pueden devolver préstamos de acuerdo con sus permisos operativos.

Una vez registrada la devolución, el estado del préstamo cambia a devuelto.

### 6.5 Resultados y paginación

El personal puede navegar por los resultados de préstamos utilizando la paginación.

Los tamaños de página disponibles son:

- 5 préstamos
- 10 préstamos
- 20 préstamos

La interfaz proporciona navegación hacia la página anterior y la siguiente.

Los usuarios regulares consultan su propio historial de préstamos y no utilizan la paginación de búsqueda administrativa.

## 7. Módulo de usuarios

El módulo de Usuarios ofrece funciones de consulta y gestión de cuentas según el rol del usuario autenticado.

### 7.1 Consultar usuarios

Los empleados y administradores pueden acceder a la consulta de usuarios.

Las opciones de búsqueda disponibles incluyen:

- Buscar por ID de usuario
- Filtrar por rol
- Filtrar por estado de cuenta
- Consultar todos los usuarios

La información mostrada depende de los datos devueltos por la aplicación.

### 7.2 Crear un usuario regular

El personal autorizado puede crear cuentas de usuarios regulares.

1. Abre el módulo de Usuarios.
2. Selecciona **Crear usuario**.
3. Introduce el nombre y apellido.
4. Introduce una dirección de correo electrónico.
5. Introduce una contraseña.
6. Envía el formulario.

La operación de registro regular crea una cuenta con el rol `USER`.

### 7.3 Crear un usuario administrativo

Únicamente `ADMIN_MASTER` puede crear cuentas administrativas.

El administrador maestro puede crear cuentas con cualquiera de estos roles:

- `EMPLOYEE`
- `ADMIN`

El formulario requiere nombre, apellido, correo electrónico, contraseña y rol asignado.

### 7.4 Modificar cuentas de usuario

Los administradores autorizados pueden buscar un usuario por ID y modificar los campos permitidos según su rol.

La aplicación aplica restricciones adicionales:

- Un `ADMIN` normal no puede modificar otra cuenta `ADMIN`.
- Un `ADMIN` normal no puede asignar el rol `ADMIN`.
- `ADMIN_MASTER` puede gestionar las cuentas administrativas normales.
- La cuenta `ADMIN_MASTER` no puede modificarse mediante las operaciones administrativas habituales.

Los administradores autorizados también pueden gestionar el estado de las cuentas.

### 7.5 Modificar mi perfil

Todos los usuarios autenticados pueden acceder a **Modificar mi perfil**.

Esta sección permite actualizar la información personal propia, incluyendo:

- Nombre
- Apellido
- Correo electrónico
- Contraseña

Modificar el perfil propio no concede permisos para cambiar el rol ni el estado administrativo de la cuenta.

## 8. Seguridad y buenas prácticas

Para proteger la información de la biblioteca y las cuentas de usuario:

- No compartas tu contraseña.
- Cierra sesión cuando utilices un equipo compartido.
- No dejes una sesión autenticada sin supervisión.
- Utiliza únicamente las operaciones autorizadas para tu rol.
- Contacta al administrador del sistema si experimentas problemas de acceso.

La aplicación utiliza permisos basados en roles y solicitudes autenticadas para proteger sus operaciones.

## 9. Solución de problemas

| Situación | Acción recomendada |
|---|---|
| El inicio de sesión es rechazado | Verifica tu correo electrónico y contraseña. |
| La aplicación redirige al inicio de sesión | Es posible que la sesión haya expirado. Inicia sesión nuevamente. |
| Una operación está deshabilitada | Es posible que tu rol no tenga permiso para realizarla. |
| Una operación devuelve un error de autorización | Contacta a un administrador si consideras que deberías tener acceso. |
| Una búsqueda no devuelve resultados | Verifica los criterios de búsqueda y los identificadores. |
| Un formulario muestra un error | Revisa los campos obligatorios y las reglas de validación. |

## 10. Soporte

Para resolver problemas relacionados con cuentas, permisos o funcionamiento de la aplicación, contacta a la persona responsable de administrar el Sistema de Gestión de Biblioteca.

---

**End of User Guide — Library Management System v1.0**  
**Fin de la Guía de Usuario — Sistema de Gestión de Biblioteca v1.0**