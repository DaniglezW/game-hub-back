# Game Hub — Backend

API REST en Spring Boot 3 (Java 17) + PostgreSQL. Gestiona sesiones de juego, puntuaciones e historial.

Documentación completa del proyecto: **[../README.md](../README.md)**

## Inicio rápido

Configurar variables de entorno (PostgreSQL; JWT opcional):

```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="5432"
$env:DB_NAME="gamehub"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="tu_password"
# JWT desactivado por defecto — no hace falta JWT_SECRET para los juegos arcade
$env:JWT_ENABLED="false"
```

```bash
mvn spring-boot:run
```

Servidor en **http://localhost:8082**

## APIs de juegos

| Prefijo | Juego |
|---------|-------|
| `/api/blackjack/v1` | Blackjack |
| `/api/pacman/v1` | Pac-Man |
| `/api/asteroids/v1` | Asteroids |
| `/api/pong/v1` | Pong |
| `/api/tron/v1` | Tron |
| `/api/tanks/v1` | Tank Battle |
| `/api/invaders/v1` | Space Invaders |
| `/api/game2048/v1` | 2048 |
| `/api/snake/v1` | Snake |
| `/api/skyjump/v1` | Sky Jump |

Patrón arcade: `POST /start?userId=` y `POST /finish` con body JSON.

**2048** — `POST /finish` acepta `score`, `bestTile`, `moves` y `reason` (`WIN` | `GAME_OVER`).

**Snake** — `POST /finish` acepta `score`, `length`, `foodEaten` y `reason` (`GAME_OVER`).

**Sky Jump** — `POST /finish` acepta `score`, `maxHeight`, `platformsJumped` y `reason` (`GAME_OVER`).

Los endpoints de juego están permitidos sin autenticación (`SecurityConfig`).

## Estructura

```
src/main/java/com/game/core/
├── config/          → Seguridad, CORS
├── game/
│   ├── session/     → GameSession, Game enum, repositorio
│   ├── invaders/
│   ├── game2048/
│   ├── snake/
│   ├── skyjump/
│   └── ...          → Un paquete por juego
└── user/            → Usuarios
```

## Build

```bash
mvn compile
mvn test
mvn package
```

Docker: ver `Dockerfile` en este directorio.

## Despliegue en Render

1. Crea un **Web Service** desde este repo (runtime **Docker**).
2. Health check path: `/health`.
3. Variables de entorno:
   - `DATABASE_URL` — Postgres (Neon/Supabase o Postgres de Render)
   - `CORS_ALLOWED_ORIGINS` — orígenes del front, p. ej. `https://game-hub-lake-two.vercel.app`
   - `JWT_ENABLED=false`
4. En Vercel (front), define `NEXT_PUBLIC_API_URL` con la URL pública del servicio Render (sin `/` final) y vuelve a desplegar.
5. En el plan free, el servicio se duerme: el front muestra un loader al despertarlo.
