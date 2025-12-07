package com.banditgames.platform.lobby.adapter.in;

import com.banditgames.platform.common.domain.SkillLevel;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.adapter.in.dto.LobbyDto;
import com.banditgames.platform.lobby.adapter.in.mapper.LobbyDtoMapper;
import com.banditgames.platform.lobby.adapter.in.request.CreateLobbyRequest;
import com.banditgames.platform.lobby.adapter.in.request.InviteToLobbyRequest;
import com.banditgames.platform.lobby.adapter.in.request.JoinLobbyRequest;
import com.banditgames.platform.lobby.adapter.in.response.LobbyIdResponse;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.lobby.port.in.*;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/lobbies")
public class LobbyController {
    
    private final CreateLobbyUseCase createLobbyUseCase;
    private final JoinLobbyUseCase joinLobbyUseCase;
    private final LeaveLobbyUseCase leaveLobbyUseCase;
    private final ToggleReadyUseCase toggleReadyUseCase;
    private final GetLobbyUseCase getLobbyUseCase;
    private final StartGameUseCase startGameUseCase;
    private final InviteToLobbyUseCase inviteToLobbyUseCase;
    private final LobbyDtoMapper lobbyDtoMapper;
    
    public LobbyController(CreateLobbyUseCase createLobbyUseCase,
                          JoinLobbyUseCase joinLobbyUseCase,
                          LeaveLobbyUseCase leaveLobbyUseCase,
                          ToggleReadyUseCase toggleReadyUseCase,
                          GetLobbyUseCase getLobbyUseCase,
                          StartGameUseCase startGameUseCase,
                          InviteToLobbyUseCase inviteToLobbyUseCase,
                          LobbyDtoMapper lobbyDtoMapper) {
        this.createLobbyUseCase = createLobbyUseCase;
        this.joinLobbyUseCase = joinLobbyUseCase;
        this.leaveLobbyUseCase = leaveLobbyUseCase;
        this.toggleReadyUseCase = toggleReadyUseCase;
        this.getLobbyUseCase = getLobbyUseCase;
        this.startGameUseCase = startGameUseCase;
        this.inviteToLobbyUseCase = inviteToLobbyUseCase;
        this.lobbyDtoMapper = lobbyDtoMapper;
    }
    
    @PostMapping
    public ResponseEntity<LobbyIdResponse> createLobby(
            @RequestBody CreateLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        String displayName = jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME);
        
        PlayerId playerId = PlayerId.of(userId);
        
        CreateLobbyCommand command = new CreateLobbyCommand(
            playerId,
            displayName,
            new GameId(UUID.fromString(request.gameId())),
            request.isPublic(),
            request.password(),
            request.maxPlayers(),
            request.aiOpponentEnabled(),
            request.aiDifficulty() != null ? SkillLevel.valueOf(request.aiDifficulty()) : null
        );
        
        LobbyId lobbyId = createLobbyUseCase.createLobby(command);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new LobbyIdResponse(lobbyId.id().toString()));
    }
    
    @GetMapping("/{lobbyId}")
    public ResponseEntity<LobbyDto> getLobby(@PathVariable String lobbyId) {
        Lobby lobby = getLobbyUseCase.getLobby(LobbyId.of(lobbyId));
        return ResponseEntity.ok(lobbyDtoMapper.toDto(lobby));
    }
    
    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<Void> joinLobby(
            @PathVariable String lobbyId,
            @RequestBody(required = false) JoinLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        String displayName = jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME);
        
        PlayerId playerId = PlayerId.of(userId);
        
        JoinLobbyCommand command = new JoinLobbyCommand(
            LobbyId.of(lobbyId),
            playerId,
            displayName,
            request != null ? request.password() : null);
        joinLobbyUseCase.joinLobby(command);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{lobbyId}/invite")
    public ResponseEntity<Void> inviteToLobby(
            @PathVariable String lobbyId,
            @RequestBody InviteToLobbyRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        PlayerId inviterId = PlayerId.of(userId);
        PlayerId inviteeId = PlayerId.of(request.inviteeId());
        
        InviteToLobbyCommand command = new InviteToLobbyCommand(
            LobbyId.of(lobbyId),
            inviterId,
            inviteeId
        );
        inviteToLobbyUseCase.inviteToLobby(command);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<Void> leaveLobby(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        PlayerId playerId = PlayerId.of(userId);
        
        LeaveLobbyCommand command = new LeaveLobbyCommand(
            LobbyId.of(lobbyId),
            playerId
        );
        
        leaveLobbyUseCase.leaveLobby(command);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{lobbyId}/ready")
    public ResponseEntity<Void> toggleReady(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        PlayerId playerId = PlayerId.of(userId);
        
        ToggleReadyCommand command = new ToggleReadyCommand(
            LobbyId.of(lobbyId),
            playerId
        );
        
        toggleReadyUseCase.toggleReady(command);
        
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{lobbyId}/start")
    public ResponseEntity<StartGameResponse> startGame(
            @PathVariable String lobbyId,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        PlayerId playerId = PlayerId.of(userId);
        
        StartGameCommand command = new StartGameCommand(
            LobbyId.of(lobbyId),
            playerId
        );
        
        StartGameResponse response = startGameUseCase.startGame(command);
        
        return ResponseEntity.ok(response);
    }
}
