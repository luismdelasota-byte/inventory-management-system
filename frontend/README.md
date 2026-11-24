# Frontend

Aplicación web del sistema de gestión de inventario. Se comunica con la API REST del backend y presenta las funciones disponibles según la sesión y el rol del usuario.

Para ejecutar la solución completa, consulta el [README principal](../README.md).

## Tecnologías

- React 19.
- TypeScript.
- Vite.
- React Router.
- Axios.
- React Hook Form.
- Zod.
- Tailwind CSS.
- Lucide React.
- Vitest.
- Oxlint.
- Nginx para la imagen de producción.

## Funcionalidades implementadas

### Sesión

- Página de inicio de sesión.
- Almacenamiento del token en `sessionStorage`.
- Envío automático del token en solicitudes protegidas.
- Consulta del perfil autenticado.
- Cierre de sesión ante una respuesta `401`.

### Navegación protegida

- Rutas protegidas mediante la sesión del usuario.
- Separación de funciones según el rol.
- Administración de usuarios visible para `ADMIN`.

### Panel

- Resumen de inventario.
- Movimientos recientes.
- Productos con stock bajo.

### Productos

- Consulta y búsqueda.
- Visualización de categorías y existencias.
- Creación y edición.
- Activación o desactivación.

### Categorías

- Consulta y búsqueda.
- Creación y edición.
- Activación o desactivación.

### Inventario

- Consulta de existencias.
- Visualización de disponibilidad y alertas.
- Productos con stock bajo.

### Movimientos

- Registro de entradas.
- Registro de salidas.
- Consulta del historial.
- Consulta individual.

### Usuarios

- Consulta de usuarios.
- Creación y edición.
- Activación o desactivación.
- Restricción visual a cuentas administradoras.

### Perfil

- Consulta y presentación de información del usuario autenticado.

## Organización

```text
src/
├── components/
│   ├── common/
│   └── layout/
├── context/
├── pages/
├── routes/
├── services/
├── App.tsx
├── main.tsx
├── types.ts
└── index.css
```

El cliente HTTP centralizado se encuentra en `src/services/api.ts`. Las páginas realizan solicitudes a través de los servicios específicos de cada dominio.

## Configuración

El valor utilizado por el cliente HTTP es:

```env
VITE_API_URL=http://localhost:8080/api
```

Para desarrollo local directo:

```powershell
Copy-Item .env.example .env
npm install
npm run dev
```

En Docker, la dirección se proporciona como argumento de construcción `VITE_API_URL` y queda incluida en los archivos estáticos generados por Vite.

Las variables `VITE_*` son públicas y no deben contener secretos.

## Ejecución con Docker

Desde la raíz del proyecto:

```powershell
docker compose up -d --build frontend
docker compose ps frontend
docker compose logs -f frontend
```

La imagen compila la aplicación y copia `dist` dentro de Nginx.

- Puerto interno: `80`.
- Puerto local publicado: `5173`.
- Dirección: http://localhost:5173.

## Dockerfile

El Dockerfile usa dos etapas:

1. Construye la aplicación con Node.js 22.
2. Sirve los archivos estáticos con Nginx 1.27.

`nginx.conf` permite que React Router sirva `index.html` al navegar entre rutas.

## Scripts

| Comando | Uso |
|---|---|
| `npm run dev` | Inicia Vite directamente. |
| `npm test` | Ejecuta las pruebas de Vitest. |
| `npm run lint` | Ejecuta Oxlint. |
| `npm run build` | Comprueba TypeScript y genera `dist`. |
| `npm run preview` | Previsualiza una compilación de producción. |

## Pruebas y compilación

```powershell
npm test
npm run lint
npm run build
```

La compilación de producción genera archivos estáticos en `dist`. Estos archivos no se incluyen como fuente de desarrollo ni deben modificarse manualmente.

## Comunicación con la API

`src/services/api.ts`:

- Configura `baseURL` con `VITE_API_URL`.
- Agrega el token JWT como `Authorization: Bearer <token>`.
- Guarda y elimina el token en `sessionStorage`.
- Valida el formato de las respuestas `ApiResponse`.
- Centraliza el tratamiento de errores HTTP.
- Dispara eventos de cierre de sesión ante `401`.

## Consideraciones

- La interfaz no sustituye la autorización del backend.
- Las variables públicas no deben contener contraseñas o secretos.
- Los cambios en `VITE_API_URL` requieren reconstruir la imagen frontend.
- Al cambiar páginas o rutas, la configuración de Nginx evita respuestas `404` de React Router.
