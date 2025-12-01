package com.banditgames.platform.lobby.adapter.in;

import com.banditgames.platform.lobby.adapter.in.dto.MatchmakingStatusDto;
import com.banditgames.platform.lobby.adapter.in.mapper.LobbyDtoMapper;
import com.banditgames.platform.lobby.adapter.in.request.StartMatchmakingRequest;
import com.banditgames.platform.lobby.adapter.in.response.MatchmakingRequestIdResponse;
import com.banditgames.platform.lobby.port.in.*;
import com.banditgames.platform.players.domain.SkillLevel;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matchmaking")
public class MatchmakingController {

    private final StartMatchmakingUseCase startMatchmakingUseCase;
    private final CancelMatchmakingUseCase cancelMatchmakingUseCase;
    private final GetMatchmakingStatusUseCase getMatchmakingStatusUseCase;
    private final LobbyDtoMapper mapper;

    public MatchmakingController(StartMatchmakingUseCase startMatchmakingUseCase,
                                  CancelMatchmakingUseCase cancelMatchmakingUseCase,
                                  GetMatchmakingStatusUseCase getMatchmakingStatusUseCase,
                                  LobbyDtoMapper mapper) {
        this.startMatchmakingUseCase = startMatchmakingUseCase;
        this.cancelMatchmakingUseCase = cancelMatchmakingUseCase;
        this.getMatchmakingStatusUseCase = getMatchmakingStatusUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<MatchmakingRequestIdResponse> startMatchmaking(
            @Valid @RequestBody StartMatchmakingRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        
        StartMatchmakingCommand command = new StartMatchmakingCommand(
            playerId,
            request.gameId(),
            request.preferredSkillLevel()
        );
        
        UUID requestId = startMatchmakingUseCase.startMatchmaking(command);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new MatchmakingRequestIdResponse(requestId.toString()));
    }

    @DeleteMapping
    public ResponseEntity<Void> cancelMatchmaking(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        cancelMatchmakingUseCase.cancelMatchmaking(playerId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/status")
    public ResponseEntity<MatchmakingStatusDto> getMatchmakingStatus(@AuthenticationPrincipal Jwt jwt) {
        UUID playerId = UUID.fromString(jwt.getSubject());
        
        return getMatchmakingStatusUseCase.getMatchmakingStatus(playerId)
            .map(mapper::toDto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
}