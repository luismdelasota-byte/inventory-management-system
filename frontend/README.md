# Frontend — Stockwise

Aplicación web React para el sistema de gestión de inventario. Consume la API REST del backend y presenta las funciones autorizadas para cada sesión.

## Aplicación publicada

- URL: <https://inventory-management-system-frontend.pages.dev>
- API de producción: <https://inventory-management-backend-auue.onrender.com/api>
- El identificador de la cuenta de demostración se documenta en el [README principal](../README.md); su contraseña no se incluye en el repositorio.

## Tecnologías y herramientas

- React 19 y TypeScript 7.
- Vite 8 y `@vitejs/plugin-react`.
- React Router 7 para navegación.
- Axios para HTTP.
- React Hook Form y Zod para formularios y validación.
- Tailwind CSS 4 y Lucide React.
- Vitest para pruebas.
- Oxlint para lint.
- Node.js 22 y npm.
- Docker multietapa: Node 22 Alpine compila; Nginx 1.27 Alpine sirve los archivos estáticos.

## Funcionalidades

- Login y sesión autenticada mediante JWT.
- Panel de resumen, movimientos recientes y avisos de stock bajo.
- Gestión de productos y categorías.
- Consulta de existencias y productos con stock bajo.
- Registro y consulta de movimientos de inventario.
- Perfil del usuario.
- Pantalla de gestión de usuarios para cuentas `ADMIN`.
- Protección de rutas del cliente, complementada con autorización obligatoria en el backend.

Las pantallas principales están en `src/pages`; las llamadas HTTP están organizadas en `src/services`.

## Estructura

```text
src/
├── components/
│   ├── common/
│   └── layout/
├── context/       # Estado de autenticación e inventario
├── hooks/
├── pages/
├── routes/        # Rutas protegidas
├── services/      # Clientes y operaciones API
├── App.tsx
├── main.tsx
├── types.ts
└── index.css
```

`src/services/api.ts` crea el cliente Axios, establece la URL base, adjunta el token y normaliza los errores. `src/services/authService.ts` implementa login, consulta del usuario actual y cierre de sesión.

## Configuración

La variable de entorno de Vite es:

| Variable | Desarrollo local | Cloudflare Pages |
|---|---|---|
| `VITE_API_URL` | `http://localhost:8080/api` | `https://inventory-management-backend-auue.onrender.com/api` |

Para desarrollo directo, copia la plantilla y arranca Vite:

```powershell
Copy-Item .env.example .env
npm ci
npm run dev
```

Vite incorpora `VITE_*` en los archivos JavaScript que se entregan al navegador. **Nunca uses variables `VITE_*` para contraseñas, tokens privados, `DB_PASSWORD` ni cadenas de conexión.**

## Desarrollo local

Requisitos: Node.js 22.x y npm. Desde `frontend/`:

```powershell
npm ci
npm run dev
```

La aplicación de desarrollo queda en <http://localhost:5173>. El backend debe estar disponible en <http://localhost:8080/api> y su CORS debe aceptar `http://localhost:5173`.

## Scripts disponibles

| Comando | Descripción |
|---|---|
| `npm run dev` | Servidor de desarrollo Vite |
| `npm test` | Ejecuta Vitest en modo CI |
| `npm run lint` | Analiza el código con Oxlint |
| `npm run build` | Comprueba TypeScript y genera `dist/` |
| `npm run preview` | Sirve localmente la compilación de producción |

Para validar cambios:

```powershell
npm test
npm run lint
npm run build
```

## Despliegue en Cloudflare Pages

El proyecto Pages `inventory-management-system-frontend` está conectado a `main` del repositorio:

| Opción | Valor |
|---|---|
| Framework | React (Vite) |
| Directorio raíz | `frontend` |
| Comando de compilación | `npm run build` |
| Directorio de salida | `dist` |
| Variable de compilación | `VITE_API_URL=https://inventory-management-backend-auue.onrender.com/api` |

Al publicar un cambio en el frontend, Pages ejecuta el build y sirve el contenido de `dist`. Si cambia la URL del backend, actualiza la variable en Pages y vuelve a desplegar.

En producción, Render debe permitir por CORS el origen exacto `https://inventory-management-system-frontend.pages.dev`. Esa configuración se administra en el backend como `FRONTEND_URL`.

## Docker

Desde la raíz del repositorio:

```powershell
docker compose up -d --build frontend
docker compose ps frontend
docker compose logs -f frontend
```

Compose pasa `VITE_API_URL` durante la compilación de Vite. El contenedor final sirve `dist/` en Nginx:

- Puerto de Nginx: `80`.
- Puerto local publicado: `5173`.
- Configuración de rutas SPA: `nginx.conf` devuelve `index.html` para rutas de React Router.

No edites manualmente `dist/`: se genera con `npm run build`.

## Autenticación y datos

- El token JWT se guarda en `sessionStorage` y se envía en el encabezado `Authorization: Bearer ...`.
- Al recibir `401`, el cliente elimina la sesión y notifica a la aplicación.
- El frontend no toma el lugar de la seguridad del backend; la API verifica cada permiso.
- El navegador solo recibe la URL pública de la API, nunca credenciales de Neon.

## Manejo de secretos

- `.env` y `.env.*` locales se excluyen de Git; solo se versionan las plantillas `.env.example`.
- Las variables `VITE_*` son públicas por diseño.
- No guardes contraseñas, JWT, tokens de Render, credenciales de Neon ni datos privados en el código o configuración de Pages.
- Antes de hacer `git push`, revisa `git status` y el contenido de `git diff`.

## Documentación relacionada

- [README principal](../README.md)
- [README del backend](../backend/README.md)
