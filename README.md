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
- **Lobby** - Matchmaking, lobby management, and game session coordination
- **Common** - Shared configurations and utilities

## Key Features

- **Event Sourcing** - Domain events published via Spring Application Event Bus for eventual consistency
- **Anti-Corruption Layer** - External game service integration with flexible player mapping strategies
- **JWT Authentication** - Keycloak OAuth2 integration with role-based access control
- **Modular Architecture** - Clean separation of concerns with hexagonal architecture

## Prerequisites

- Java 21+
- Docker & Docker Compose
- Gradle

## Getting Started

### 1. Start Infrastructure

The infrastructure uses Docker Compose with a modular structure. All compose files are located in the `infrastructure/` directory.

#### Infrastructure Structure

```
infrastructure/
├── compose.yaml                          # Main compose file (includes all modules)
├── .env                                  # Environment configuration
├── platform-backend/
│   └── compose.yaml                      # Backend services (PostgreSQL, RabbitMQ)
├── platform-idp/
│   └── compose.yaml                      # Identity Provider (Keycloak, MySQL)
├── platform-frontend/
│   └── compose.yaml                      # Frontend services
└── games/
    ├── chessgame/
    │   └── compose.yaml                  # Chess game services
    └── tictactoe/
        └── compose.yaml                  # Tic-tac-toe game services
```


#### Docker Compose Profiles

The infrastructure uses Docker Compose profiles to control which services are started:

- **`all`** - Starts all platform services (PostgreSQL, RabbitMQ, Keycloak) and all game services
- **`banditgames`** - Starts only platform services (PostgreSQL, RabbitMQ, Keycloak)
- **`keycloak`** - Starts only Keycloak and its MySQL database
- **`chessgame`** - Starts chess game services (frontend, backend, PostgreSQL)

Configure which profiles to use in `infrastructure/.env`:

All environment variables for all services are centralized in the main .env file

```bash
COMPOSE_PROFILES="all"  # or "banditgames,chessgame"
```

#### Starting Services

```bash
cd infrastructure

# Start all services (as configured in .env)
docker compose up -d

# Start specific profile without editing the env
docker compose --profile banditgames up -d

```

#### Platform Services

When started, the following platform services will be available:

- **PostgreSQL** (Bandit Games): `localhost:5443`
  - Username: `user`
  - Password: `password`
  - Database: `postgres`

- **RabbitMQ**: `localhost:5672` (AMQP), `localhost:15672` (Management UI)
  - Username: `user`
  - Password: `password`

- **Keycloak**: `http://localhost:8180`
  - Admin username: `admin`
  - Admin password: `admin`

#### Game Services (when chessgame profile is active)

- **Chess Game Frontend**: `http://localhost:3333`
- **Chess Game Backend**: `http://localhost:8080`
- **Chess Game PostgreSQL**: `localhost:5444`

## We run the platform backend on port 8091 and the chessgame backend on port 8080 because the chessgame frontend expects it to be on localhost:8080  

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

   Add a first and last name as well.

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
- `lobby.http` - Lobby creation, joining, and game session management

#### IntelliJ IDEA
- Update variables if needed using the env.json file
- Open the `.http` files
- Set the environment to dev in the top left bar
- Click the "Run" icon next to each request or click run all

## Currently Implemented API Endpoints

### Players
- `POST /api/players` - Create player (authenticated)
- `GET /api/players` - Get all players
- `GET /api/players/{playerId}` - Get player by ID
- `GET /api/players/username/{username}` - Get player by username
- `GET /api/players/me` - Get current authenticated player (authenticated)
- `GET /api/players/me/friend-requests` - Get friend requests for current authenticated player (authenticated)
- `GET /api/players/{playerId}/friends` - Get player's friends list
- `POST /api/players/friends/request` - Send friend request (authenticated)
- `POST /api/players/friends/request/{friendshipId}/accept` - Accept friend request (authenticated)
- `POST /api/players/friends/request/{friendshipId}/reject` - Reject friend request (authenticated)
- `DELETE /api/players/me/friends/{friendId}` - Remove friend (authenticated)

### Games
- `POST /api/games/register` - Register game
- `POST /api/games` - Create game
- `GET /api/games` - Get all games
- `GET /api/games/{gameId}` - Get game by ID
- `GET /api/games/active` - Get active games
- `GET /api/games/genre/{genre}` - Get games by genre
- `PUT /api/games/{gameId}` - Update game
- `POST /api/games/{gameId}/achievements` - Add achievement to game
- `PUT /api/games/{gameId}/activate` - Activate game
- `PUT /api/games/{gameId}/deactivate` - Deactivate game

### Lobbies
- `POST /api/lobbies` - Create lobby (authenticated)
- `GET /api/lobbies/{lobbyId}` - Get lobby by ID
- `POST /api/lobbies/{lobbyId}/join` - Join lobby (authenticated)
- `POST /api/lobbies/{lobbyId}/invite` - Invite player to lobby (authenticated, host only)
- `POST /api/lobbies/{lobbyId}/leave` - Leave lobby (authenticated)
- `POST /api/lobbies/{lobbyId}/ready` - Toggle ready status (authenticated)
- `POST /api/lobbies/{lobbyId}/start` - Start game (authenticated, host only)

### Notifications
- `GET /api/notifications` - Get all notifications for current user (authenticated)
- `GET /api/notifications/unread` - Get unread notifications for current user (authenticated)
- `POST /api/notifications/{notificationId}/accept` - Accept notification (authenticated, triggers auto-accept for friend requests and auto-join for lobby invites)
- `POST /api/notifications/{notificationId}/reject` - Reject notification (authenticated)
- `POST /api/notifications/{notificationId}/dismiss` - Dismiss notification (authenticated)
- `POST /api/notifications/{notificationId}/read` - Mark notification as read (authenticated)

## Security

- OAuth2 Resource Server with JWT validation
- Keycloak integration for authentication
- Role-based access control (RBAC)
- CORS configured for frontend at `http://localhost:5173`