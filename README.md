# Stockwise — Sistema de gestión de inventario

Aplicación full-stack para administrar productos, categorías, existencias, movimientos de inventario y usuarios. Está compuesta por una interfaz React, una API REST Spring Boot y PostgreSQL.

## Aplicación publicada

| Componente | Dirección |
|---|---|
| Aplicación web | <https://inventory-management-system-frontend.pages.dev> |
| API REST | <https://inventory-management-backend-auue.onrender.com> |
| Salud de la API | <https://inventory-management-backend-auue.onrender.com/actuator/health> |
| Swagger UI | <https://inventory-management-backend-auue.onrender.com/swagger-ui/index.html> |

La cuenta de administrador de demostración usa el identificador `LDELASOTA`. La contraseña no se incluye en este repositorio ni en esta documentación. Si el repositorio es público, el identificador también será visible públicamente.

Para usar la aplicación publicada basta con abrir la URL web desde un dispositivo con Internet. No es necesario mantener VS Code o la computadora encendidos. Render puede suspender el servicio gratuito cuando está inactivo; la primera solicitud después de la suspensión puede tardar en responder.

## Funcionalidades

- Inicio de sesión con nombre de usuario o correo y token JWT.
- Panel con resumen, movimientos recientes y avisos de stock bajo.
- Gestión de productos y categorías.
- Consulta de existencias y productos con stock bajo.
- Registro de entradas y salidas con actualización del stock.
- Historial de movimientos.
- Gestión de usuarios y roles `ADMIN` e `INVENTORY_USER`.
- Protección de rutas y autorización de operaciones en el backend.

Los movimientos son el mecanismo para aumentar o disminuir existencias; no se cambia el stock directamente al editar un producto.

## Arquitectura

```text
Navegador
   |
   | HTTPS
   v
Cloudflare Pages — React + Vite
   |
   | HTTPS / JSON / JWT
   v
Render — API Spring Boot en Docker
   |
   | JDBC + TLS
   v
Neon — PostgreSQL administrado
```

### Tecnologías

| Área | Tecnologías |
|---|---|
| Frontend | React 19, TypeScript 7, Vite 8, React Router, Axios, Tailwind CSS 4 |
| Formularios y validación | React Hook Form, Zod |
| Backend | Java 21, Spring Boot 4.1.2, Spring MVC, Spring Security |
| Persistencia | Spring Data JPA, Hibernate, PostgreSQL |
| Migraciones | Flyway |
| Autenticación | JWT y BCrypt |
| API | REST, OpenAPI/Swagger, Actuator |
| Pruebas | JUnit, Spring Boot Test, H2, Vitest |
| Despliegue | Docker, Render, Cloudflare Pages, Neon |

## Estructura del repositorio

```text
.
├── backend/                 # API Spring Boot, migraciones y pruebas
│   ├── src/
│   ├── Dockerfile
│   ├── pom.xml
│   └── README.md
├── frontend/                # Interfaz React + Vite
│   ├── src/
│   ├── Dockerfile
│   ├── package.json
│   └── README.md
├── .env.example             # Plantilla local sin credenciales reales
├── docker-compose.yml
└── README.md
```

## Despliegue en la nube

### 1. Neon — PostgreSQL

La base de producción es `inventory_db`, en la rama `production` del proyecto Neon `inventory-management-system`.

- Render se conecta a Neon con JDBC y SSL.
- Las migraciones de Flyway crean y actualizan el esquema cuando inicia el backend.
- No crear las tablas manualmente ni poner la cadena de conexión en el frontend.
- Neon conserva los datos aunque se apague la computadora local.

### 2. Render — backend

El servicio de Render se llama `inventory-management-backend`, usa Docker y está conectado al repositorio de GitHub. La URL pública es `https://inventory-management-backend-auue.onrender.com`.

Variables que el servicio necesita:

| Variable | Propósito |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Perfil `prod` |
| `DB_URL` | URL JDBC de Neon con `sslmode=require` |
| `DB_USERNAME` / `DB_PASSWORD` | Credenciales de la conexión Neon |
| `JWT_SECRET` | Secreto de firma de los JWT |
| `JWT_EXPIRATION` | Duración del token en milisegundos; el valor predeterminado del proyecto es 86400000 |
| `FRONTEND_URL` | Origen autorizado por CORS: `https://inventory-management-system-frontend.pages.dev` |
| `PORT` | Render lo proporciona y la aplicación lo respeta |

Guarda los valores sensibles como variables de entorno en Render, no en archivos del repositorio. Después de cambiar configuración, usa **Save, rebuild, and deploy** y espera a que el despliegue indique **Live**.

Para crear el primer administrador en un entorno nuevo, el backend admite `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` y `ADMIN_FULL_NAME`. Se deben configurar las cuatro antes de iniciar; la contraseña debe tener al menos 12 caracteres. El inicializador no reemplaza una cuenta que ya exista con el mismo usuario o correo. Una vez dentro de la aplicación, crea los administradores y demás cuentas desde **Usuarios**; no hace falta volver a configurar Render para cada usuario.

Después de confirmar la creación inicial, puedes eliminar las cuatro variables `ADMIN_*` de Render juntas para no conservar allí la contraseña bootstrap; la cuenta creada permanece en Neon.

### 3. Cloudflare Pages — frontend

El proyecto Pages `inventory-management-system-frontend` se construye desde la rama `main` del repositorio:

| Opción | Valor |
|---|---|
| Directorio raíz | `frontend` |
| Comando de compilación | `npm run build` |
| Directorio de salida | `dist` |
| Variable de compilación | `VITE_API_URL=https://inventory-management-backend-auue.onrender.com/api` |

`VITE_API_URL` no es una credencial: las variables `VITE_*` se incorporan al JavaScript que recibe el navegador. Nunca pongas contraseñas, tokens privados ni cadenas de conexión en ellas.

Los despliegues de Pages y Render se pueden iniciar automáticamente al actualizar `main`, según la opción Auto-Deploy de cada servicio. También se pueden revisar o iniciar desde sus respectivos paneles.

## Ejecución local con Docker Compose

### Requisitos

- Docker Desktop con Docker Compose.
- Git para clonar y versionar el repositorio.

Al usar Docker Compose no hace falta instalar Java, Maven, Node.js ni PostgreSQL en Windows.

Desde PowerShell, en la raíz del proyecto:

```powershell
Copy-Item .env.example .env
```

Edita `.env` para configurar valores locales. Genera un valor aleatorio para `JWT_SECRET` y pégalo solo en tu `.env`; no lo pongas en GitHub. No uses las credenciales de producción en el entorno local.

Para generar una clave Base64 válida de 64 bytes, ejecuta:

```powershell
node -e "console.log(require('crypto').randomBytes(64).toString('base64'))"
```

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Direcciones locales:

| Servicio | Dirección |
|---|---|
| Frontend | <http://localhost:5173> |
| API REST | <http://localhost:8080/api> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |
| OpenAPI | <http://localhost:8080/api-docs> |
| Salud del backend | <http://localhost:8080/actuator/health> |

Comandos útiles:

```powershell
docker compose logs -f backend
docker compose logs -f frontend
docker compose logs -f database
docker compose down
```

`docker compose down` conserva el volumen de PostgreSQL. **No uses `docker compose down -v`** si quieres conservar los datos locales; `-v` elimina también el volumen.

Para inicializar un administrador local, completa las cuatro variables `ADMIN_*` en `.env` antes del primer inicio del backend. Son opcionales si ya existe un administrador. No guardes ese `.env` en Git.

### Usuarios de prueba local

El repositorio no incluye contraseñas compartidas ni usuarios precargados. Para una base local nueva, configura en el archivo `.env`:

```dotenv
ADMIN_USERNAME=ADMIN1
ADMIN_EMAIL=administrator1@admin.com
ADMIN_FULL_NAME=Administrador de prueba
ADMIN_PASSWORD=<elige una contraseña local de al menos 12 caracteres>
```

Al iniciar el backend, el inicializador crea esa cuenta con el rol `ADMIN` (Administrador). La contraseña se define únicamente en el `.env` local; no la publiques ni la envíes a GitHub.

Después de iniciar sesión como `ADMIN1`, crea desde **Usuarios** la cuenta de inventario:

| Usuario | Correo | Rol |
|---|---|---|
| `USUARIO1` | `usuario1@inventory.com` | `INVENTORY_USER` (Usuario de inventario) |

Asigna la contraseña desde la aplicación. Si la base ya tiene un administrador, el inicializador no reemplaza ni modifica cuentas existentes; crea o actualiza las cuentas de prueba desde **Usuarios**.

## API principal

La API usa JSON y el prefijo `/api`. El endpoint de inicio de sesión es público; las demás rutas requieren un token Bearer, y las operaciones administrativas además requieren el rol `ADMIN`.

| Área | Endpoints |
|---|---|
| Autenticación | `POST /api/auth/login`, `GET /api/auth/me` |
| Panel | `GET /api/dashboard/summary` |
| Productos | `GET /api/products`, `GET /api/products/{id}`, `POST /api/products`, `PUT /api/products/{id}`, `PATCH /api/products/{id}/status` |
| Categorías | `GET /api/categories`, `GET /api/categories/active`, `GET /api/categories/{id}`, `POST /api/categories`, `PUT /api/categories/{id}`, `PATCH /api/categories/{id}/status` |
| Inventario | `GET /api/inventory`, `GET /api/inventory/low-stock` |
| Movimientos | `POST /api/movements/in`, `POST /api/movements/out`, `GET /api/movements`, `GET /api/movements/{id}` |
| Usuarios | `GET /api/users`, `GET /api/users/{id}`, `POST /api/users`, `PUT /api/users/{id}`, `PATCH /api/users/{id}/status` |
| Importación de productos | `GET /api/products/import/template`, `POST /api/products/import/preview`, `POST /api/products/import/confirm` |

## Importación masiva de productos

Desde **Productos**, un usuario con rol `ADMIN` puede elegir **Importar Excel**. El flujo es:

1. Descargar la plantilla `plantilla_importacion_productos.xlsx`.
2. Completar una hoja llamada `Productos` sin modificar sus encabezados.
3. Seleccionar el archivo `.xlsx` y generar la vista previa.
4. Revisar productos válidos, filas con errores, SKU duplicados y categorías inexistentes.
5. Confirmar únicamente los registros válidos después de la confirmación visual.

La plantilla descargada contiene exactamente estas columnas en la hoja `Productos`:

| Columna | Requerido |
|---|---|
| SKU | Sí |
| Nombre del producto | Sí |
| Categoría | Sí |
| Precio de compra | Sí |
| Precio de venta | Sí |
| Stock inicial | Sí |
| Stock mínimo | Sí |
| Descripción | No |

Las categorías deben existir y estar activas con coincidencia de nombre. El SKU se normaliza a mayúsculas y debe ser único en el archivo y en PostgreSQL. Los precios deben ser números no negativos y los stocks enteros no negativos. El archivo máximo por defecto es 10 MB y acepta hasta 1000 filas. Puede configurarse con `PRODUCT_IMPORT_MAX_FILE_SIZE`, `PRODUCT_IMPORT_MAX_ROWS` y `PRODUCT_IMPORT_EXPIRATION_MINUTES`.

La columna `Categoría` incluye una lista desplegable con las categorías activas existentes cuando se descarga la plantilla; el proveedor debe elegir de esa lista y no inventar nombres. La hoja auxiliar de categorías está oculta. Si la empresa usa subcategorías como `Laptops` o `Tarjetas gráficas`, créalas primero como categorías en **Categorías**. El modelo actual guarda categorías como una lista plana, sin relación padre-hijo.

El archivo de ejemplo versionado [`productos_prueba_importacion.xlsx`](./productos_prueba_importacion.xlsx) contiene diez productos distribuidos entre `Laptops`, `Computadoras de escritorio`, `All in One`, `Mini PC`, `Workstations`, `Procesadores`, `Tarjetas gráficas`, `Memorias RAM`, `Discos SSD` y `Monitores`. Antes de importarlo en una base nueva, crea esas categorías activas desde **Categorías**; no se crean automáticamente.

La vista previa no modifica PostgreSQL. La confirmación usa una referencia temporal vinculada al usuario que inició la vista previa y expira después de 15 minutos por defecto. Una referencia utilizada o expirada no puede confirmarse de nuevo. Los errores de una fila no impiden guardar otras filas válidas.

Ejemplos de errores devueltos:

- `El archivo Excel está malformado o no puede ser leído.`
- `Las columnas del archivo no coinciden con la plantilla.`
- `SKU duplicado dentro del archivo.`
- `El SKU ya existe en PostgreSQL.`
- `Categoría inexistente.`
- `Categoría inactiva.`
- `Precio de compra debe ser un número válido y no negativo.`
- `Stock inicial debe ser un entero válido y no negativo.`

## Base de datos y migraciones

Hibernate valida el esquema (`ddl-auto: validate`); Flyway es responsable de versionarlo:

| Migración | Contenido |
|---|---|
| `V1__create_users_and_roles.sql` | Usuarios y roles `ADMIN` e `INVENTORY_USER` |
| `V2__create_categories_and_products.sql` | Categorías y productos |
| `V3__create_stock_movements.sql` | Movimientos y líneas de movimiento |

Las migraciones crean el esquema, no un catálogo de datos de demostración. Las existencias cambian al registrar movimientos.

## Pruebas, lint y compilación

Backend:

```powershell
Set-Location backend
.\mvnw.cmd test
Set-Location ..
```

Frontend:

```powershell
Set-Location frontend
npm ci
npm test
npm run lint
npm run build
Set-Location ..
```

Validación local de contenedores:

```powershell
docker compose config --quiet
curl.exe http://localhost:8080/actuator/health
curl.exe --head http://localhost:5173
```

## Seguridad y credenciales

- `.gitignore` excluye `.env` y `.env.*`; se permite versionar únicamente `.env.example`.
- En el estado revisado del repositorio solo están rastreadas las plantillas `.env.example` y `frontend/.env.example`, no archivos `.env` locales ni claves privadas.
- Los ejemplos contienen valores locales/placeholders, no credenciales de Neon o Render.
- Las credenciales de producción se administran en Render; no se copian al frontend.
- Las variables `VITE_*` son públicas.
- No incluyas contraseñas, JWT, tokens de acceso, secretos de Neon ni archivos de claves privadas en README, código, commits o tickets públicos.
- Antes de enviar cambios, revisa `git status` y `git diff`; si una credencial real se subió alguna vez, rótala en el proveedor aunque luego se borre del último commit.

Comprobaciones recomendadas en PowerShell:

```powershell
git status --short
git diff --check
git check-ignore -v .env frontend/.env backend/.env
```

## Documentación por componente

- [Backend](backend/README.md)
- [Frontend](frontend/README.md)
