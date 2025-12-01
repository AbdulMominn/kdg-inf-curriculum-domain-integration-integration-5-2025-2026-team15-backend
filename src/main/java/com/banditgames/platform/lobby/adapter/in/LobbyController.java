package com.banditgames.platform.lobby.adapter.in;

import com.banditgames.platform.lobby.adapter.in.dto.LobbyDto;
import com.banditgames.platform.lobby.adapter.in.dto.LobbyListDto;
import com.banditgames.platform.lobby.adapter.in.mapper.LobbyDtoMapper;
import com.banditgames.platform.lobby.adapter.in.request.CreateLobbyRequest;
import com.banditgames.platform.lobby.adapter.in.request.JoinLobbyRequest;
import com.banditgames.platform.lobby.adapter.in.request.SetReadyRequest;
import com.banditgames.platform.lobby.adapter.in.response.GameStartedResponse;
import com.banditgames.platform.lobby.adapter.in.response.LobbyIdResponse;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.*;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {

    private final CreateLobbyUseCase createLobbyUseCase;
    private final GetLobbyUseCase getLobbyUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final LeaveLobbyUseCase leaveLobbyUseCase;
    private final SetPlayerReadyUseCase setPlayerReadyUseCase;
    private final StartGameUseCase startGameUseCase;
    private final InviteToLobbyUseCase inviteToLobbyUseCase;
    private final LobbyDtoMapper mapper;

    public LobbyController(CreateLobbyUseCase createLobbyUseCase,
                           GetLobbyUseCase getLobbyUseCase,
                           JoinLobbyUseCase joinLobbyUseCase,
                           LeaveLobbyUseCase leaveLobbyUseCase,
                           SetPlayerReadyUseCase setPlayerReadyUseCase,
                           StartGameUseCase startGameUseCase,
                           InviteToLobbyUseCase inviteToLobbyUseCase,
                           LobbyDtoMapper mapper) {
        this.createLobbyUseCase = createLobbyUseCase;
        this.getLobbyUseCase = getLobbyUseCase;
        this.joinLobbyUseCase = joinLobbyUseCase;
        this.leaveLobbyUseCase = leaveLobbyUseCase;
        this.setPlayerReadyUseCase = setPlayerReadyUseCase;
        this.startGameUseCase = startGameUseCase;
        this.inviteToLobbyUseCase = inviteToLobbyUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<LobbyIdResponse> createLobby(
            @Valid @RequestBody CreateLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        
        CreateLobbyCommand command = new CreateLobbyCommand(
            playerId,
            request.gameId(),
            request.maxPlayers(),
            request.isPublic(),
            request.password(),
            request.allowSpectators(),
            request.useAiOpponent(),
            request.aiDifficulty()
        );
        
        LobbyId lobbyId = createLobbyUseCase.createLobby(command);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new LobbyIdResponse(lobbyId.id().toString()));
    }

    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDto> getLobby(@PathVariable UUID lobbyId) {
        Lobby lobby = getLobbyUseCase.getLobby(lobbyId)
            .orElseThrow(() -> new LobbyNotFoundException(lobbyId));
        return ResponseEntity.ok(mapper.toDto(lobby));
    }

    @GetMapping("/game/{gameId}")
    public ResponseEntity<LobbyListDto> getPublicLobbiesForGame(@PathVariable UUID gameId) {
        List<Lobby> lobbies = getLobbyUseCase.getPublicLobbiesForGame(gameId);
        return ResponseEntity.ok(mapper.toListDto(lobbies));
    }

    @GetMapping("/my-lobby")
    public ResponseEntity<LobbyDto> getMyCurrentLobby(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        Lobby lobby = getLobbyUseCase.getPlayerCurrentLobby(playerId)
            .orElseThrow(() -> new LobbyNotFoundException(null));
        return ResponseEntity.ok(mapper.toDto(lobby));
    }

    @GetMapping("/history")
    public ResponseEntity<LobbyListDto> getMyLobbyHistory(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        List<Lobby> lobbies = getLobbyUseCase.getPlayerLobbyHistory(playerId);
        return ResponseEntity.ok(mapper.toListDto(lobbies));
    }

    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<Void> joinLobby(
            @PathVariable UUID lobbyId,
            @RequestBody(required = false) JoinLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        String displayName = jwt.getClaimAsString("preferred_username");
        
        JoinLobbyCommand command = new JoinLobbyCommand(
            lobbyId,
            playerId,
            displayName,
            request != null ? request.password() : null
        );
        
        joinLobbyUseCase.joinLobby(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<Void> leaveLobby(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        leaveLobbyUseCase.leaveLobby(lobbyId, playerId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{lobbyId}/ready")
    public ResponseEntity<Void> setReady(
            @PathVariable UUID lobbyId,
            @Valid @RequestBody SetReadyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        
        SetPlayerReadyCommand command = new SetPlayerReadyCommand(
            lobbyId,
            playerId,
            request.ready()
        );
        
        setPlayerReadyUseCase.setPlayerReady(command);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<GameStartedResponse> startGame(
            @PathVariable UUID lobbyId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        
        StartGameCommand command = new StartGameCommand(lobbyId, playerId);
        StartGameResult result = startGameUseCase.startGame(command);
        
        return ResponseEntity.ok(new GameStartedResponse(
            result.lobbyId().toString(),
            result.externalGameId(),
            result.gameUrl()
        ));
    }

    @PostMapping("/{lobbyId}/invite/{invitedPlayerId}")
    public ResponseEntity<Void> invitePlayer(
            @PathVariable UUID lobbyId,
            @PathVariable UUID invitedPlayerId,
            @AuthenticationPrincipal Jwt jwt) {
        UUID invitingPlayerId = UUID.fromString(jwt.getSubject());
        
        InviteToLobbyCommand command = new InviteToLobbyCommand(
            lobbyId,
            invitingPlayerId,
            invitedPlayerId
        );
        
        inviteToLobbyUseCase.inviteToLobby(command);
        return ResponseEntity.ok().build();
    }
}