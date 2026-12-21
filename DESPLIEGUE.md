# Despliegue en Render

1. Sube el repositorio a GitHub.
2. En Render: **New > Blueprint**, elige este repositorio. Render lee `render.yaml` y crea:
   - `incidencias-db`: PostgreSQL gratuito.
   - `incidencias`: servicio web Docker (usa el `Dockerfile`).
3. Espera a que termine el build y abre la URL `https://incidencias-xxxx.onrender.com`.

## Variables de entorno (Render > incidencias > Environment)

| Variable | Valor | Para qué |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | `prod` | Activa `application-prod.properties` (PostgreSQL, sin consola H2) |
| `JWT_SECRET` | generada por Render | Clave de firma de los JWT (mínimo 32 caracteres) |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | sacadas de `incidencias-db` | Conexión a PostgreSQL |
| `PORT` | la pone Render | Puerto HTTP (`server.port=${PORT:8080}`) |

Sin Blueprint (servicio creado a mano): **New > Web Service**, runtime Docker, y añade esas variables
copiando los datos de la pestaña *Info* de la base de datos.

## En local

Sin variables arranca con H2 en fichero (`./data`) en el puerto 8080: `./gradlew bootRun`.
