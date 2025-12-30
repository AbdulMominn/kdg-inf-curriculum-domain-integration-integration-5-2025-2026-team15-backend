`# Tic-Tac-Toe Game Integration Guide
`
This document describes how the platform integrates with the Tic-Tac-Toe game service using RabbitMQ for event-driven communication.

## Architecture Overview

The integration uses an event-driven architecture where:
1. Platform publishes `game.start` events to RabbitMQ when a lobby starts
2. Tic-Tac-Toe service consumes these events and creates game sessions
3. Tic-Tac-Toe service publishes `game.started` events with player URLs
4. Platform consumes `game.started` events and stores URLs in lobby
5. Tic-Tac-Toe service publishes `game.ended` events with results
6. Platform consumes `game.ended` events and updates player stats/achievements

## Event Flow

### 1. Game Start Event (Platform → Tic-Tac-Toe)

**Routing Key:** `game.start`

**Payload:**
```json
{
  "game_id": "uuid-v4",
  "X_player_id": "player-uuid",
  "X_player_name": "Player One",
  "O_player_id": "player-uuid",
  "O_player_name": "Player Two",
  "vs_cpu": false,
  "cpu_skill": "EASY|MEDIUM|HARD",
  "player_mark": "X|O"
}
```

**Published by:** `TicTacToeGameStartPublisher`

**Trigger:** When host starts a Tic-Tac-Toe lobby via `StartGameUseCaseImpl`

### 2. Game Started Event (Tic-Tac-Toe → Platform)

**Routing Key:** `game.started`

**Payload:**
```json
{
  "game_id": "uuid-v4",
  "url_x": "http://tictactoe:3001/game/session-id?player=X",
  "url_o": "http://tictactoe:3001/game/session-id?player=O",
  "message_type": "game.started",
  "timestamp": "2025-12-24T10:00:00Z"
}
```

**Consumed by:** `TicTacToeGameStartedListener`

**Actions:**
- Updates lobby status to `IN_GAME`
- Stores player-specific game URLs in `lobby.playerGameUrls`

### 3. Game Ended Event (Tic-Tac-Toe → Platform)

**Routing Key:** `game.ended`

**Payload:**
```json
{
  "game_id": "uuid-v4",
  "result": "WIN|TIE",
  "winner_player_id": "player-uuid",
  "winner_player_name": "Player One",
  "loser_player_id": "player-uuid",
  "loser_player_name": "Player Two",
  "achievements": [
    {
      "player_id": "player-uuid",
      "player_name": "Player One",
      "achievement_type": "WINNER",
      "achievement_description": "Win a game"
    }
  ],
  "message_type": "game.ended",
  "timestamp": "2025-12-24T10:05:00Z"
}
```

**Consumed by:** `TicTacToeGameEndedListener`

**Actions:**
- Updates lobby status to `FINISHED`
- Records `winnerPlayerId` in lobby (NULL for ties)
- Updates player stats (wins/losses/draws)
- Unlocks achievements for players

## Database Schema Changes

### Lobbies Table

New columns added:
- `player_game_urls` (JSONB): Maps player UUIDs to their personalized game URLs
- `winner_player_id` (UUID): Stores the winning player's ID (NULL for ties)
- `game_options` (JSONB): Stores game-specific configuration options

Example `player_game_urls`:
```json
{
  "player-uuid-1": "http://tictactoe:3001/game/session-id?player=X",
  "player-uuid-2": "http://tictactoe:3001/game/session-id?player=O"
}
```

Example `game_options`:
```json
{
  "vsCpu": false,
  "cpuSkill": "MEDIUM",
  "playerMark": "X"
}
```

### New Lobby Status

- `FINISHED`: Game has ended, winner recorded, stats updated

## RabbitMQ Configuration

### Exchange
- **Name:** `gameExchange`
- **Type:** Topic
- **Durability:** Durable

### Queues
- `tictactoe.game.started.queue` → Binds to `game.started` routing key
- `tictactoe.game.ended.queue` → Binds to `game.ended` routing key

## Components

### Publishers
- **TicTacToeGameStartPublisher**: Publishes `game.start` events
  - Located: `lobby.adapter.out.TicTacToeGameStartPublisher`
  - Triggered by: `StartGameUseCaseImpl` when starting Tic-Tac-Toe lobbies

### Listeners
- **TicTacToeGameStartedListener**: Consumes `game.started` events
  - Located: `lobby.adapter.in.messaging.TicTacToeGameStartedListener`
  - Updates lobby with player game URLs

- **TicTacToeGameEndedListener**: Consumes `game.ended` events
  - Located: `lobby.adapter.in.messaging.TicTacToeGameEndedListener`
  - Updates player stats and processes achievements

## Domain Changes

### Lobby Domain
New methods:
- `setPlayerGameUrl(PlayerId, String)`: Sets individual player URL
- `setPlayerGameUrls(Map<PlayerId, String>)`: Sets all player URLs at once
- `getPlayerGameUrl(PlayerId)`: Retrieves player's game URL
- `markGameEnded(PlayerId)`: Marks game as finished with winner
- `markGameEndedAsTie()`: Marks game as finished without winner

### LobbySettings Domain
New field:
- `gameOptions`: Map of game-specific configuration options

## Game Registration

When registering Tic-Tac-Toe, include these achievements:

```json
{
  "achievements": [
    {"code": "WINNER", "name": "Victory", "description": "Win a game"},
    {"code": "LOSER", "name": "Defeat", "description": "Lose a game"},
    {"code": "TIE", "name": "Draw", "description": "End game in a tie"},
    {"code": "PLAY_FOR_X", "name": "X Player", "description": "Play as X"},
    {"code": "PLAY_FOR_O", "name": "O Player", "description": "Play as O"}
  ]
}
```

## Player Assignment Strategy

Players are assigned to X and O based on lobby join order:
- **X Player:** First participant in lobby (usually the host)
- **O Player:** Second participant in lobby

For CPU games:
- Human player gets mark specified in `gameOptions.playerMark` (default: X)
- CPU player gets the opposite mark

## Testing

### Manual Testing
Use the HTTP test file: `src/test/http/tictactoe_integration.http`

### Integration Testing
1. Start RabbitMQ: `docker-compose up rabbitmq`
2. Start Platform Backend: `./gradlew bootRun`
3. Start Tic-Tac-Toe Service: (see tic-tac-toe documentation)
4. Execute HTTP requests in order from test file
5. Verify events in RabbitMQ Management UI (http://localhost:15672)

### Debugging Events
Check RabbitMQ Management UI:
- Queue messages: Verify messages are being published/consumed
- Bindings: Ensure routing keys are correctly bound
- Connections: Check platform and tic-tac-toe service connections

## Error Handling

### Publisher Errors
If `game.start` event fails to publish:
- Exception is logged
- RuntimeException is thrown to rollback transaction
- Lobby status remains `STARTING`

### Listener Errors
If event processing fails:
- Exception is logged
- Transaction is rolled back
- Message is returned to queue for retry (based on RabbitMQ config)

### Idempotency
Both listeners handle duplicate events:
- Stats updates are additive (idempotent)
- Achievement unlocking checks for existing achievements
- Lobby status transitions validate current state

## Configuration

### Application Properties
```properties
# RabbitMQ Configuration
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest

# Game-specific
games.tictactoe.name=Tic-Tac-Toe
games.tictactoe.backend.url=http://localhost:8081
```

## Future Enhancements

1. **Move History Tracking**: Add `move.made` listener to track game moves
2. **Replay System**: Store move history for game replays
3. **Real-time Updates**: Use WebSockets to push game state to frontend
4. **Matchmaking**: Auto-match players for Tic-Tac-Toe games
5. **Rating System**: ELO rating for competitive play
6. **Tournament Mode**: Multi-round tournaments with brackets
7. **Custom Rules**: Configurable board sizes (e.g., 4x4, 5x5)

## Troubleshooting

### Lobby stuck in STARTING state
- Check RabbitMQ logs for errors
- Verify Tic-Tac-Toe service is running and consuming `game.start` events
- Check network connectivity between services

### Player URLs not appearing
- Verify `game.started` event is being published by Tic-Tac-Toe service
- Check queue bindings in RabbitMQ Management UI
- Ensure `TicTacToeGameStartedListener` is processing messages

### Stats not updating
- Verify `game.ended` event payload matches expected format
- Check for errors in `TicTacToeGameEndedListener` logs
- Ensure player IDs in event match lobby participants

### Achievements not unlocking
- Verify achievement codes in event match registered achievements
- Check achievement exists in database
- Look for duplicate achievement errors in logs
