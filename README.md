# SaludYa

Aplicación para la gestión de citas médicas.

- `saludfrontend/`: aplicación Angular, apta para desplegarse en Vercel.
- `saludbackend-corregido/`: API Spring Boot que requiere Java 21 y MySQL.
- `SALUD_DB/`: scripts de la base de datos.

## Desarrollo local

1. Crea una base de datos MySQL llamada `saluddb` e importa los scripts de `SALUD_DB/`.
2. Ejecuta el backend desde `saludbackend-corregido/` con `./mvnw spring-boot:run`.
3. Ejecuta el frontend desde `saludfrontend/` con `npm install` y `npm start`.

El frontend publicado consume la API en Railway. Para desarrollo local, cambia temporalmente la constante `API` de `saludfrontend/src/app/app.ts` a `http://localhost:8080/api`.

## Publicación

Vercel debe configurarse con `saludfrontend` como **Root Directory**, `npm run build` como comando de compilación y `dist/saludfrontend/browser` como directorio de salida. El backend y MySQL deben publicarse en un servicio compatible con Java, por ejemplo Render, Railway o un VPS; Vercel solo aloja el frontend estático en este proyecto.

Antes de publicar el backend, configura como variables de entorno `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `ADMIN_PASSWORD` y `APP_CORS_ALLOWED_ORIGINS` (con la URL final de Vercel). Revisa `saludbackend-corregido/.env.example` como referencia; no lo uses como archivo de credenciales.
