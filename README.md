# Bandit Games Platform - Backend

A Spring Boot gaming platform backend built with hexagonal architecture, featuring player management, game catalog, and achievement tracking.

## Tech Stack

- **Java 21** with Spring Boot 3.5.7
- **PostgreSQL** for data persistence
- **Keycloak** for authentication & authorization
- **RabbitMQ** for async messaging
- **Spring Modulith** for modular architecture
- **Gradle** for build management

## Architecture

The project follows hexagonal architecture with two main bounded contexts so far:

- **Players** - User profiles, statistics, friendships, and achievements
- **Games** - Game catalog, configuration, and achievements
- **Common** - Shared configurations and utilities

## Prerequisites

- Java 21+
- Docker & Docker Compose
- Gradle

## Getting Started

### 1. Start Infrastructure

Start PostgreSQL, Keycloak, and RabbitMQ using Docker Compose:

```bash
cd infrastructure
docker compose up -d
```

Services will be available at:
- PostgreSQL: `localhost:5443`
- Keycloak: `http://localhost:8180`
- RabbitMQ Management: `http://localhost:15672`

### 2. Configure Keycloak

#### Initial Setup

1. Access Keycloak admin console at `http://localhost:8180`
   - Username: `admin`
   - Password: `admin`

2. Create a new realm:
   - Click the dropdown next to "master" realm
   - Click "Create Realm"
   - Name: `banditgames`
   - Enable the realm

#### Configure Client

3. Create a client for the backend:
   - Go to **Clients** → **Create client**
   - Client ID: `backend-client`
   - Client authentication: **ON**
   - Authentication flow:
     - ✅ Standard flow
     - ✅ Direct access grants
     - ✅ Service accounts roles
   - Valid redirect URIs: `http://localhost:8080/*`
   - Web origins: `http://localhost:5173`

4. Get client secret:
   - Go to **Clients** → `backend-client` → **Credentials** tab
   - Copy the **Client Secret**
   - Update `game.http` and `player.http` test files with this secret

#### Create Test Users

5. Create test users:
   - Go to **Users** → **Add user**
   
   **Admin User:** 
   - Username: `banditadmin`
   - Email: `admin@banditgames.com`
   - Go to **Credentials** tab → Set password: `admin`
   - Disable "Temporary" toggle
   
   **Player Users:**
   - Username: `player_one`
   - Email: `player1@example.com`
   - Password: `password123`
   
   - Username: `player_two`
   - Email: `player2@example.com`
   - Password: `password123`

#### Configure Roles (Optional)

6. Create roles:
   - Go to **Realm roles** → **Create role**
   - Create roles: `admin`, `player`
   - Assign roles to users in **Users** → [user] → **Role mapping**

### 3. Run Application

```bash
./gradlew bootRun
```

Application will start at `http://localhost:8080`

## Testing

### Using HTTP Files (Rest Extension)

Test files are located in `src/test/http/`:

- `game.http` - Game and achievement management endpoints
- `player.http` - Player management endpoints

#### IntelliJ IDEA / VS Code
- Open the `.http` files
- Update variables if needed (client secret, tokens)
- Click the "Run" icon next to each request

### Manual Testing Flow

1. **Authenticate** (get access token)
2. **Create players** using test users
3. **Create games** with achievements
4. **Test game operations** (update, activate/deactivate)
5. **Test player operations** (profile, stats)

## Currently Implemented API Endpoints

### Players
- `POST /api/players` - Create player
- `GET /api/players` - Get all players
- `GET /api/players/{id}` - Get player by ID
- `GET /api/players/username/{username}` - Get player by username
- `GET /api/players/me` - Get current authenticated player

### Games
- `POST /api/games` - Create game
- `GET /api/games` - Get all games
- `GET /api/games/{id}` - Get game by ID
- `GET /api/games/active` - Get active games
- `GET /api/games/genre/{genre}` - Get games by genre
- `PUT /api/games/{id}` - Update game
- `POST /api/games/{id}/achievements` - Add achievement to game
- `PUT /api/games/{id}/activate` - Activate game
- `PUT /api/games/{id}/deactivate` - Deactivate game

## Security

- OAuth2 Resource Server with JWT validation
- Keycloak integration for authentication
- Role-based access control (RBAC)
- CORS configured for frontend at `http://localhost:5173`