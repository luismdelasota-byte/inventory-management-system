# Sistema de gestión de inventario

Aplicación web full-stack para administrar categorías, productos, existencias, movimientos de inventario y usuarios. El proyecto está dividido en backend, frontend y base de datos PostgreSQL, y puede ejecutarse localmente mediante Docker Compose.

## Estado actual

El proyecto cuenta con:

- Backend REST implementado con Java y Spring Boot.
- Frontend web implementado con React y TypeScript.
- Base de datos PostgreSQL administrada con JPA y Flyway.
- Autenticación con JWT y autorización por roles.
- Contenedores Docker para los tres servicios.
- Orquestación completa con Docker Compose.
- Volumen persistente para conservar los datos de PostgreSQL.
- Validación local mediante pruebas automatizadas y comprobaciones HTTP.

La aplicación todavía no está publicada en la nube.

## Funcionalidades implementadas

### Autenticación y perfil

- Inicio de sesión con usuario o correo electrónico y contraseña.
- Generación y validación de tokens JWT.
- Consulta del perfil del usuario autenticado.
- Protección de rutas en el frontend.
- Validación de permisos en el backend.
- Inicio de un usuario administrador mediante variables de entorno.

### Usuarios

- Consulta de usuarios.
- Consulta individual.
- Creación de usuarios.
- Actualización de usuarios.
- Activación o desactivación de cuentas.
- Roles `ADMIN` e `INVENTORY_USER`.

### Categorías

- Consulta de todas las categorías.
- Consulta de categorías activas.
- Consulta individual.
- Creación y actualización.
- Activación o desactivación.

### Productos

- Consulta y búsqueda.
- Consulta individual.
- Creación y actualización.
- Activación o desactivación.
- Asociación con categorías.
- Control de precio de compra, precio de venta y existencias.

### Inventario

- Consulta del inventario.
- Cálculo del estado disponible, stock bajo o sin existencias.
- Consulta de productos con stock bajo.

### Movimientos

- Registro de entradas de inventario.
- Registro de salidas de inventario.
- Validación de existencias para una salida.
- Consulta del historial.
- Consulta individual de un movimiento.

Las entradas y salidas son responsables de modificar el stock. El stock no se modifica directamente desde la edición del producto.

### Panel

- Resumen de métricas.
- Movimientos recientes.
- Productos con stock bajo.

## Tecnologías

| Componente | Tecnología |
|---|---|
| Frontend | React 19, TypeScript 7, Vite 8, Tailwind CSS 4 |
| Estado y formularios | React Context, React Hook Form, Zod |
| Comunicación HTTP | Axios |
| Navegación | React Router |
| Backend | Java 21, Spring Boot 4.1.2 |
| API | REST, OpenAPI y Swagger UI |
| Seguridad | Spring Security, JWT y BCrypt |
| Persistencia | Spring Data JPA e Hibernate |
| Base de datos | PostgreSQL 17 |
| Migraciones | Flyway |
| Contenedores | Docker y Docker Compose |
| Servidor web frontend | Nginx |
| Pruebas backend | JUnit, Spring Boot Test y H2 |
| Pruebas frontend | Vitest |

## Arquitectura

```text
Navegador
   |
   | http://localhost:5173
   v
Frontend React servido por Nginx
   |
   | http://localhost:8080/api
   v
Backend Spring Boot
   |
   | JDBC
   v
PostgreSQL 17
```

Los servicios se conectan mediante la red interna `inventory-network`. PostgreSQL conserva los datos en el volumen Docker `inventory-postgres-data`.

## Estructura del repositorio

```text
.
├── backend/
│   ├── src/
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── pom.xml
│   └── README.md
├── frontend/
│   ├── src/
│   ├── dist/
│   ├── Dockerfile
│   ├── .dockerignore
│   ├── nginx.conf
│   ├── package.json
│   └── README.md
├── docker-compose.yml
├── .env
├── .env.example
└── README.md
```

## Requisitos

- Windows con Docker Desktop.
- Docker Compose incluido en Docker Desktop.
- Git, opcional para clonar y versionar el proyecto.

No es necesario instalar PostgreSQL, Java, Maven o Node.js directamente en Windows para ejecutar el proyecto en Docker.

## Inicio diario

Después de apagar o reiniciar el equipo:

1. Inicia Docker Desktop.
2. Abre una terminal en la raíz del proyecto.
3. Ejecuta:

```powershell
docker compose up -d
```

4. Verifica los servicios:

```powershell
docker compose ps
```

5. Abre http://localhost:5173.

No es necesario iniciar nuevamente el servicio PostgreSQL de Windows ni ejecutar Maven o Vite por separado.

## Configuración inicial

La primera vez, crea el archivo local desde la raíz:

```powershell
Copy-Item .env.example .env
```

Luego genera un secreto JWT y sustitúyelo en `.env`:

```powershell
$jwtSecret = node -e "console.log(require('crypto').randomBytes(64).toString('base64'))"
(Get-Content .env) -replace '^JWT_SECRET=.*$', "JWT_SECRET=$jwtSecret" | Set-Content .env
```

Variables principales:

| Variable | Uso |
|---|---|
| `POSTGRES_DB` | Nombre de la base de datos. |
| `POSTGRES_USER` | Usuario de PostgreSQL. |
| `POSTGRES_PASSWORD` | Contraseña de PostgreSQL. |
| `JWT_SECRET` | Secreto usado para firmar tokens JWT. |
| `JWT_EXPIRATION` | Duración del token en milisegundos. |
| `FRONTEND_URL` | Origen permitido por CORS. |
| `VITE_API_URL` | Dirección pública de la API usada por el frontend. |
| `ADMIN_USERNAME` | Usuario administrador inicial. |
| `ADMIN_EMAIL` | Correo del administrador inicial. |
| `ADMIN_PASSWORD` | Contraseña del administrador inicial. |
| `ADMIN_FULL_NAME` | Nombre completo del administrador inicial. |

El archivo `.env` contiene información local y no debe subirse al repositorio.

Para crear el administrador inicial, completa las cuatro variables `ADMIN_*` antes del primer arranque del backend. La contraseña debe tener al menos 12 caracteres. Si el usuario ya existe, el inicializador no lo reemplaza.

## URLs locales

| Servicio | Dirección |
|---|---|
| Aplicación | http://localhost:5173 |
| API REST | http://localhost:8080/api |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/api-docs |
| Salud del backend | http://localhost:8080/actuator/health |

## Comandos Docker

Construir e iniciar todos los servicios:

```powershell
docker compose up -d --build
```

Ver estado:

```powershell
docker compose ps
```

Ver logs:

```powershell
docker compose logs -f
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f database
```

Reconstruir un servicio después de modificarlo:

```powershell
docker compose up -d --build backend
docker compose up -d --build frontend
```

Reiniciar sin eliminar datos:

```powershell
docker compose restart
docker compose down
docker compose up -d
```

Acceder a PostgreSQL:

```powershell
docker compose exec database psql -U postgres -d inventory_db
```

Eliminar contenedores, red y datos persistentes:

```powershell
docker compose down -v
```

No ejecutes `docker compose down -v` si quieres conservar usuarios, productos y movimientos.

## API principal

| Módulo | Endpoints |
|---|---|
| Autenticación | `POST /api/auth/login`, `GET /api/auth/me` |
| Panel | `GET /api/dashboard/summary` |
| Productos | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT /api/products/{id}`, `PATCH /api/products/{id}/status` |
| Categorías | `GET /api/categories`, `GET /api/categories/active`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `PATCH /api/categories/{id}/status` |
| Inventario | `GET /api/inventory`, `GET /api/inventory/low-stock` |
| Movimientos | `POST /api/movements/in`, `POST /api/movements/out`, `GET /api/movements`, `GET /api/movements/{id}` |
| Usuarios | `GET /api/users`, `GET /api/users/{id}`, `POST /api/users`, `PUT /api/users/{id}`, `PATCH /api/users/{id}/status` |

El endpoint de login es público. Los demás endpoints requieren autenticación JWT y, según la operación, el rol `ADMIN`.

## Base de datos

Las migraciones Flyway se encuentran en `backend/src/main/resources/db/migration`:

1. `V1__create_users_and_roles.sql`: crea las tablas de usuarios y roles, además de los roles `ADMIN` e `INVENTORY_USER`.
2. `V2__create_categories_and_products.sql`: crea categorías y productos.
3. `V3__create_stock_movements.sql`: crea movimientos y sus líneas.

Hibernate usa `ddl-auto: validate`. Flyway crea y actualiza el esquema.

### Neon para producción

El proyecto Neon `inventory-management-system` usa la base `inventory_db` en la rama `production`. El esquema se crea cuando el backend Spring Boot se conecta por primera vez: Flyway ejecuta automáticamente las migraciones `V1` a `V3`.

En el servicio del backend en Render, configura estas variables con los valores de **Connect** en Neon:

| Variable | Valor |
|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` |
| `PORT` | Render la proporciona automáticamente; la aplicación escucha en ese puerto. |
| `DB_URL` | `jdbc:postgresql://<endpoint-host>/inventory_db?sslmode=require` |
| `DB_USERNAME` | Usuario de la conexión de Neon. |
| `DB_PASSWORD` | Contraseña de ese usuario en Neon. |

Guarda las credenciales únicamente como variables secretas en Render; no las añadas a `.env.example`, al repositorio ni al frontend. No es necesario crear las tablas manualmente en Neon.

## Pruebas

Backend:

```powershell
Set-Location backend
.\mvnw.cmd test
Set-Location ..
```

Frontend:

```powershell
Set-Location frontend
npm test
npm run lint
npm run build
Set-Location ..
```

Docker:

```powershell
docker compose config --quiet
docker compose ps
curl.exe http://localhost:8080/actuator/health
curl.exe --head http://localhost:5173
```

## Seguridad

- Nunca versionar `.env` ni credenciales reales.
- Las variables `VITE_*` quedan visibles en el navegador.
- El secreto JWT debe ser secreto y estar codificado en Base64.
- Las contraseñas se almacenan con BCrypt.
- Los permisos visuales del frontend deben respaldarse siempre en el backend.
- Para producción deben cambiarse las credenciales predeterminadas y las URLs locales.

## Documentación de componentes

- [Backend](backend/README.md)
- [Frontend](frontend/README.md)
