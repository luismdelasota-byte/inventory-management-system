# Backend

API REST del sistema de gestión de inventario. Implementa autenticación, autorización, productos, categorías, existencias, movimientos, usuarios y resumen del panel.

Para ejecutar la aplicación completa, consulta el [README principal](../README.md).

## Tecnologías

- Java 21.
- Spring Boot 4.1.2.
- Spring Web.
- Spring Security.
- Spring Data JPA e Hibernate.
- PostgreSQL.
- Flyway.
- JWT.
- BCrypt.
- OpenAPI y Swagger UI.
- Maven Wrapper.
- Docker con construcción de imagen multietapa.
- JUnit, Spring Boot Test y H2 para pruebas.

## Funcionalidades implementadas

### Autenticación y seguridad

- Inicio de sesión mediante usuario o correo electrónico.
- Generación de token JWT.
- Obtención del usuario autenticado.
- Protección de rutas mediante filtro JWT.
- Contraseñas cifradas con BCrypt.
- Acceso administrativo protegido por el rol `ADMIN`.
- Configuración CORS mediante `FRONTEND_URL`.
- Creación opcional de un administrador al iniciar la aplicación.

### Usuarios

- Crear usuarios.
- Consultar todos los usuarios.
- Consultar un usuario por identificador.
- Actualizar usuarios.
- Activar o desactivar usuarios.

### Categorías

- Consultar todas las categorías.
- Consultar únicamente categorías activas.
- Consultar una categoría por identificador.
- Crear categorías.
- Actualizar categorías.
- Activar o desactivar categorías.

### Productos

- Consultar productos.
- Consultar un producto por identificador.
- Crear productos.
- Actualizar productos.
- Activar o desactivar productos.
- Relacionar productos con categorías.
- Validar precios y existencia mínima.

### Inventario

- Consultar el inventario completo.
- Consultar productos con stock bajo.
- Determinar si un producto tiene stock disponible, stock bajo o está sin existencias.

### Movimientos

- Registrar entradas de inventario.
- Registrar salidas de inventario.
- Impedir una salida superior al stock disponible.
- Consultar movimientos registrados.
- Consultar un movimiento por identificador.
- Actualizar automáticamente la cantidad de existencias.

### Panel

- Obtener el resumen de inventario.
- Consultar movimientos recientes.
- Consultar productos con alertas de stock bajo.

## Organización

```text
src/main/java/com/inventory
├── common/
│   ├── exception/
│   └── response/
├── config/
├── modules/
│   ├── auth/
│   ├── categories/
│   ├── dashboard/
│   ├── inventory/
│   ├── movements/
│   ├── products/
│   └── users/
└── security/
```

Los módulos siguen una separación por dominio y utilizan controladores, DTO, entidades, repositorios, servicios y mappers.

## API

La API utiliza el prefijo `/api`.

| Módulo | Endpoints |
|---|---|
| Autenticación | `POST /api/auth/login`, `GET /api/auth/me` |
| Panel | `GET /api/dashboard/summary` |
| Productos | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT /api/products/{id}`, `PATCH /api/products/{id}/status` |
| Categorías | `GET /api/categories`, `GET /api/categories/active`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `PATCH /api/categories/{id}/status` |
| Inventario | `GET /api/inventory`, `GET /api/inventory/low-stock` |
| Movimientos | `POST /api/movements/in`, `POST /api/movements/out`, `GET /api/movements`, `GET /api/movements/{id}` |
| Usuarios | `GET /api/users`, `GET /api/users/{id}`, `POST /api/users`, `PUT /api/users/{id}`, `PATCH /api/users/{id}/status` |

El endpoint de login es público. Los demás endpoints requieren un token JWT.

Las operaciones de usuarios, creación y actualización de categorías y productos requieren el rol `ADMIN`.

## Persistencia

Hibernate usa `ddl-auto: validate`; no crea ni modifica tablas automáticamente.

Las migraciones se encuentran en `src/main/resources/db/migration`:

| Migración | Contenido |
|---|---|
| `V1__create_users_and_roles.sql` | Tablas de roles y usuarios. Crea los roles `ADMIN` e `INVENTORY_USER`. |
| `V2__create_categories_and_products.sql` | Tablas de categorías y productos. |
| `V3__create_stock_movements.sql` | Tablas de movimientos y líneas de movimiento. |

Las migraciones no crean usuarios ni datos de inventario. Los datos de demostración pueden agregarse mediante el administrador o los endpoints correspondientes.

## Configuración

Variables utilizadas en Docker:

| Variable | Descripción |
|---|---|
| `DB_URL` | URL JDBC de PostgreSQL. |
| `DB_USERNAME` | Usuario de PostgreSQL. |
| `DB_PASSWORD` | Contraseña de PostgreSQL. |
| `JWT_SECRET` | Secreto Base64 usado para firmar tokens. |
| `JWT_EXPIRATION` | Duración del token en milisegundos. |
| `FRONTEND_URL` | Origen permitido por CORS. |
| `ADMIN_USERNAME` | Usuario administrador inicial, opcional. |
| `ADMIN_EMAIL` | Correo administrador inicial, opcional. |
| `ADMIN_PASSWORD` | Contraseña inicial, mínimo 12 caracteres. |
| `ADMIN_FULL_NAME` | Nombre completo del administrador inicial. |

Ejemplo de ejecución directa sin Docker:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/inventory_db"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "contraseña"
$env:JWT_SECRET = (node -e "console.log(require('crypto').randomBytes(64).toString('base64'))")
$env:FRONTEND_URL = "http://localhost:5173"

.\mvnw.cmd spring-boot:run
```

Para configuración persistente y ejecución completa, se recomienda usar el `.env` ubicado en la raíz del proyecto y Docker Compose.

## Ejecución con Docker

Desde la raíz del proyecto:

```powershell
docker compose up -d --build backend
docker compose ps backend
docker compose logs -f backend
```

Direcciones expuestas:

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- OpenAPI: http://localhost:8080/api-docs
- Salud: http://localhost:8080/actuator/health

La imagen utiliza Maven y Java 21 durante la compilación y una imagen JRE 21 para ejecución.

## Dockerfile

El archivo `Dockerfile` usa una construcción multietapa:

1. Maven compila el JAR.
2. La imagen final usa Eclipse Temurin JRE 21.
3. La aplicación se ejecuta con un usuario no administrador.
4. Expone el puerto `8080`.

`target`, archivos locales y logs quedan excluidos mediante `.dockerignore`.

## Pruebas

```powershell
.\mvnw.cmd test
```

El proyecto incluye:

- Pruebas unitarias de autenticación.
- Pruebas unitarias de categorías.
- Pruebas unitarias de movimientos.
- Pruebas unitarias de productos.
- Pruebas unitarias de usuarios.
- Pruebas de integración de seguridad.

Las pruebas utilizan H2. La aplicación Docker utiliza PostgreSQL.
