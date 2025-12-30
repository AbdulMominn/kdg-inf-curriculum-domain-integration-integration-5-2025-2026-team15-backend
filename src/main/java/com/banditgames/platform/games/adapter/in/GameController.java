package com.banditgames.platform.games.adapter.in;

import com.banditgames.platform.games.adapter.in.dto.GameDto;
import com.banditgames.platform.games.adapter.in.mapper.GameDtoMapper;
import com.banditgames.platform.games.adapter.in.request.AddAchievementRequest;
import com.banditgames.platform.games.adapter.in.request.CreateGameRequest;
import com.banditgames.platform.games.adapter.in.request.RegisterGameNameRequest;
import com.banditgames.platform.games.adapter.in.request.UpdateGameRequest;
import com.banditgames.platform.games.adapter.in.response.AchievementIdResponse;
import com.banditgames.platform.games.adapter.in.response.GameIdResponse;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;
import com.banditgames.platform.games.port.in.*;
import com.banditgames.platform.games.port.out.LoadGamePort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final CreateGameUseCase createGameUseCase;
    private final RegisterGameNameUseCase registerGameNameUseCase;
    private final UpdateGameUseCase updateGameUseCase;
    private final AddAchievementUseCase addAchievementUseCase;
    private final ActivateGameUseCase activateGameUseCase;
    private final LoadGamePort loadGamePort;
    private final SearchGamesUseCase searchGamesUseCase;
    private final GameDtoMapper gameDtoMapper;

    public GameController(
            CreateGameUseCase createGameUseCase,
            RegisterGameNameUseCase registerGameNameUseCase,
            UpdateGameUseCase updateGameUseCase,
            AddAchievementUseCase addAchievementUseCase,
            ActivateGameUseCase activateGameUseCase,
            LoadGamePort loadGamePort,
            SearchGamesUseCase searchGamesUseCase,
            GameDtoMapper gameDtoMapper) {
        this.createGameUseCase = createGameUseCase;
        this.registerGameNameUseCase = registerGameNameUseCase;
        this.updateGameUseCase = updateGameUseCase;
        this.addAchievementUseCase = addAchievementUseCase;
        this.activateGameUseCase = activateGameUseCase;
        this.loadGamePort = loadGamePort;
        this.searchGamesUseCase = searchGamesUseCase;
        this.gameDtoMapper = gameDtoMapper;
    }
    
    @PostMapping("/register")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<GameIdResponse> registerGameName(@Valid @RequestBody RegisterGameNameRequest request, @AuthenticationPrincipal Jwt jwt) {
        RegisterGameNameCommand command = new RegisterGameNameCommand(
            request.name(),
            request.backendUrl(),
            Genre.valueOf(request.genre()),
            jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME),
            request.images(),
            request.minPlayers(),
            request.maxPlayers(),
            request.estimatedPlaytimeMinutes(),
            request.rules(),
            request.description()
        );
        
        GameId gameId = registerGameNameUseCase.registerGameName(command);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new GameIdResponse(gameId.id().toString()));
    }

    @PostMapping
    public ResponseEntity<GameIdResponse> createGame(@Valid @RequestBody CreateGameRequest request) {
        CreateGameCommand command = new CreateGameCommand(
            request.name(),
            request.author(),
            request.rules(),
            request.description(),
            request.thumbnailUrl(),
            request.images(),
            request.tags() != null ? request.tags() : new HashSet<>(),
            request.estimatedPlaytimeMinutes(),
            Genre.valueOf(request.genre()),
            request.gameUrl(),
            request.minPlayers(),
            request.maxPlayers(),
            request.estimatedPlayTime()
        );

        GameId gameId = createGameUseCase.createGame(command);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new GameIdResponse(gameId.id().toString()));
    }

    @PutMapping("/{gameId}")
    public ResponseEntity<Void> updateGame(
            @PathVariable String gameId,
            @Valid @RequestBody UpdateGameRequest request) {
        
        UpdateGameCommand command = new UpdateGameCommand(
            GameId.of(gameId),
            request.name(),
            request.author(),
            request.rules(),
            request.description(),
            request.thumbnailUrl(),
            Genre.valueOf(request.genre()),
            request.estimatedPlaytimeMinutes()
        );

        updateGameUseCase.updateGame(command);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/{gameId}/achievements")
    public ResponseEntity<AchievementIdResponse> addAchievement(
            @PathVariable String gameId,
            @Valid @RequestBody AddAchievementRequest request) {
        
        AddAchievementCommand command = new AddAchievementCommand(
            GameId.of(gameId),
            request.achievementName(),
            request.achievementDescription(),
            request.imageUrl(),
            request.points()
        );

        var achievementId = addAchievementUseCase.addAchievement(command);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new AchievementIdResponse(achievementId.id().toString()));
    }

    @PutMapping("/{gameId}/activate")
    public ResponseEntity<Void> activateGame(@PathVariable String gameId) {
        activateGameUseCase.activateGame(GameId.of(gameId));
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{gameId}/deactivate")
    public ResponseEntity<Void> deactivateGame(@PathVariable String gameId) {
        activateGameUseCase.deactivateGame(GameId.of(gameId));
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        List<GameDto> games = loadGamePort.loadAllGames().stream()
            .map(gameDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(games);
    }

    @GetMapping("/active")
    public ResponseEntity<List<GameDto>> getActiveGames() {
        List<GameDto> games = loadGamePort.loadActiveGames().stream()
            .map(gameDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(games);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable String gameId) {
        Game game = loadGamePort.loadGame(GameId.of(gameId))
            .orElseThrow(() -> new IllegalArgumentException("Game not found"));

        return ResponseEntity.ok(gameDtoMapper.toDto(game));
    }

    @GetMapping("/genre/{genre}")
    public ResponseEntity<List<GameDto>> getGamesByGenre(@PathVariable String genre) {
        List<GameDto> games = loadGamePort.loadGamesByGenre(genre).stream()
            .map(gameDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(games);
    }

    @GetMapping("/search")
    public ResponseEntity<List<GameDto>> searchGames(@RequestParam(name = "query") String query) {
        List<GameDto> games = searchGamesUseCase.searchGames(query).stream()
            .map(gameDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(games);
    }
}