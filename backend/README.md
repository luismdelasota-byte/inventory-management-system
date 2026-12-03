# Backend — API de Stockwise

Servicio REST de inventario implementado con Java y Spring Boot. Administra la autenticación, los usuarios, productos, categorías, existencias, movimientos e indicadores del panel.

## Direcciones

| Entorno | Base URL |
|---|---|
| Producción | <https://inventory-management-backend-auue.onrender.com> |
| Local con Docker Compose | <http://localhost:8080> |

Rutas de documentación y diagnóstico:

- Swagger UI: `/swagger-ui.html` (en algunas versiones puede redirigir a `/swagger-ui/index.html`).
- OpenAPI JSON: `/api-docs`.
- Salud: `/actuator/health`.

## Stack y herramientas

- Java 21.
- Spring Boot 4.1.2: Web MVC, Security, Validation, Data JPA y Actuator.
- Spring Data JPA y Hibernate.
- PostgreSQL y Flyway.
- JWT (`jjwt`) y BCrypt.
- Springdoc OpenAPI / Swagger UI.
- Maven Wrapper (`mvnw` / `mvnw.cmd`).
- Docker multietapa: Maven + Eclipse Temurin 21 para compilar; Temurin JRE 21 Alpine para ejecutar.
- JUnit, Spring Boot Test y H2 para pruebas.

## Módulos

```text
src/main/java/com/inventory/
├── common/       # Errores y respuestas comunes
├── config/       # CORS, seguridad, OpenAPI e inicialización
├── modules/
│   ├── auth/
│   ├── categories/
│   ├── dashboard/
│   ├── inventory/
│   ├── movements/
│   ├── products/
│   └── users/
└── security/     # Filtro JWT y servicio de tokens
```

Los módulos separan controladores, DTO, entidades, mappers, repositorios y servicios.

## API

La API usa JSON y el prefijo `/api`.

| Módulo | Métodos y rutas |
|---|---|
| Auth | `POST /api/auth/login`, `GET /api/auth/me` |
| Dashboard | `GET /api/dashboard/summary` |
| Products | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT /api/products/{id}`, `PATCH /api/products/{id}/status` |
| Categories | `GET /api/categories`, `GET /api/categories/active`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `PATCH /api/categories/{id}/status` |
| Inventory | `GET /api/inventory`, `GET /api/inventory/low-stock` |
| Movements | `POST /api/movements/in`, `POST /api/movements/out`, `GET /api/movements`, `GET /api/movements/{id}` |
| Users | `GET /api/users`, `GET /api/users/{id}`, `POST /api/users`, `PUT /api/users/{id}`, `PATCH /api/users/{id}/status` |

Las rutas de escritura de usuarios, productos y categorías están restringidas al rol `ADMIN`. El resto de rutas protegidas requiere autenticación. La seguridad se aplica en el backend, además de las restricciones visuales del frontend.

## Inicio de sesión y autorización

- `POST /api/auth/login` recibe `identifier` (usuario o correo) y `password`.
- La respuesta correcta contiene un token JWT y la información del usuario.
- El cliente debe enviar el token como `Authorization: Bearer <token>` a las rutas protegidas.
- Las contraseñas se almacenan cifradas con BCrypt; el backend no devuelve la contraseña en DTO.
- Roles existentes: `ADMIN` e `INVENTORY_USER`.
- CORS permite el origen indicado en `FRONTEND_URL`.

No escribas contraseñas, tokens ni respuestas de autenticación con credenciales en documentación o logs compartidos.

## Perfiles de Spring

`application.yml` establece `dev` como perfil predeterminado para desarrollo local. La configuración de producción se activa con `SPRING_PROFILES_ACTIVE=prod`, como está configurado en Render. No hace falta cambiar el YAML a `prod` para desplegar y no conviene hardcodear el perfil de nube para el desarrollo.

| Archivo | Uso |
|---|---|
| `application.yml` | Configuración común, puerto, Flyway, JPA, JWT, CORS y administrador bootstrap |
| `application-dev.yml` | Conexión de desarrollo; permite PostgreSQL local |
| `application-prod.yml` | Conexión de producción a partir de variables de entorno |
| `application-test.yml` | Configuración de pruebas |

## Variables de entorno

| Variable | Requerida | Descripción |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Sí para Render | `prod` en producción; el Compose local también selecciona `prod` para conectarse al servicio `database` |
| `PORT` | En Render la proporciona Render | Puerto HTTP del proceso; valor local predeterminado `8080` |
| `DB_URL` | Sí | URL JDBC de PostgreSQL; en Neon usa SSL (`sslmode=require`) |
| `DB_USERNAME` | Sí | Usuario de la conexión PostgreSQL |
| `DB_PASSWORD` | Sí | Contraseña de la conexión PostgreSQL |
| `JWT_SECRET` | Sí | Clave Base64 que representa al menos 64 bytes; mantenla privada |
| `JWT_EXPIRATION` | No | Duración del token en milisegundos; predeterminado `86400000` |
| `FRONTEND_URL` | Sí para producción | Origen permitido por CORS, sin `/api` ni barra final |
| `ADMIN_USERNAME` | Opcional | Usuario para el bootstrap del primer administrador |
| `ADMIN_EMAIL` | Opcional | Correo para el bootstrap del primer administrador |
| `ADMIN_PASSWORD` | Opcional | Contraseña bootstrap, mínimo 12 caracteres |
| `ADMIN_FULL_NAME` | Opcional | Nombre completo para el bootstrap |

En Render, `FRONTEND_URL` debe ser `https://inventory-management-system-frontend.pages.dev`. Para Neon, Render guarda `DB_URL`, `DB_USERNAME` y `DB_PASSWORD` como variables privadas; no copies sus valores en este README ni en el código.

### Bootstrap del primer administrador

`DataInitializer` puede crear un administrador al arrancar (excepto en el perfil `test`) si se proporcionan las cuatro variables `ADMIN_*`. Configúralas juntas; si se configura solo parte del conjunto, la aplicación falla explícitamente al iniciar. La contraseña debe tener al menos 12 caracteres.

Si ya existe un usuario con el mismo username o correo, el inicializador no lo reemplaza ni le cambia la contraseña. Una vez que se puede iniciar sesión, las demás cuentas se crean en la pantalla **Usuarios** de la aplicación o mediante `POST /api/users`, con autorización `ADMIN`. No se necesita modificar Render para cada usuario.

Después de confirmar la creación inicial, puedes eliminar las cuatro variables `ADMIN_*` juntas para no conservar la contraseña bootstrap en la configuración de Render. La cuenta creada permanece en PostgreSQL.

## Base de datos y migraciones

El backend usa PostgreSQL. `spring.jpa.hibernate.ddl-auto=validate` verifica que el esquema exista, pero no lo crea. Flyway ejecuta las migraciones incluidas en `src/main/resources/db/migration`:

| Migración | Esquema |
|---|---|
| `V1__create_users_and_roles.sql` | Roles y usuarios |
| `V2__create_categories_and_products.sql` | Categorías y productos |
| `V3__create_stock_movements.sql` | Movimientos y líneas |

La primera migración crea `ADMIN` e `INVENTORY_USER`, pero no incorpora usuarios ni datos de productos. Los movimientos de entrada y salida actualizan las existencias; una salida superior al stock disponible se rechaza.

## Despliegue

### Render + Neon

1. Render compila el servicio desde el repositorio usando `backend/Dockerfile`.
2. `SPRING_PROFILES_ACTIVE=prod` activa `application-prod.yml`.
3. La aplicación se conecta a Neon por JDBC con SSL.
4. Flyway aplica las migraciones pendientes y Hibernate valida el esquema.
5. Render proporciona `PORT`; el servicio expone `/actuator/health`.
6. La URL del frontend publicada en Pages se configura en `FRONTEND_URL` para CORS.

Después de cambiar variables en Render, guarda con **Save, rebuild, and deploy** y verifica que el despliegue quede **Live**. Los servicios gratuitos pueden suspenderse por inactividad y tardar al despertar.

### Docker local

Ejecuta Docker Compose desde la raíz del repositorio:

```powershell
Copy-Item .env.example .env
docker compose up -d --build backend
docker compose ps backend
docker compose logs -f backend
```

Compose provee PostgreSQL local, `DB_URL`, el perfil Spring `prod` para contenedores, JWT y `FRONTEND_URL`. Ajusta el `.env` para desarrollo; no introduzcas secretos de producción.

## Ejecución directa para desarrollo

Requiere Java 21 y una instancia PostgreSQL local. Configura las variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` y `FRONTEND_URL` en la sesión de PowerShell; después:

```powershell
Set-Location backend
.\mvnw.cmd spring-boot:run
```

Para el entorno integrado de desarrollo se recomienda Docker Compose desde la raíz, que evita tener que instalar PostgreSQL y alinear configuraciones manualmente.

## Pruebas

```powershell
Set-Location backend
.\mvnw.cmd test
```

Las pruebas usan JUnit, Spring Boot Test, H2 y utilidades de Spring Security. Las credenciales necesarias para pruebas deben ser valores ficticios definidos por el test; nunca uses credenciales de producción.

## Higiene de secretos

- Los `.env` reales están ignorados por Git; `.env.example` solo es una plantilla con valores locales o vacíos.
- Las credenciales de Neon, el secreto JWT y las contraseñas de usuarios no pertenecen a GitHub.
- Si una credencial real se publicó alguna vez, rótala en su servicio aunque se elimine del último commit.
- Antes de subir cambios, revisa `git status`, `git diff` y `git diff --cached`.

## Documentación relacionada

- [README principal](../README.md)
- [README del frontend](../frontend/README.md)
