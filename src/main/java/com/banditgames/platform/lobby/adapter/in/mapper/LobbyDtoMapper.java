package com.banditgames.platform.lobby.adapter.in.mapper;

import com.banditgames.platform.lobby.adapter.in.dto.*;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.domain.MatchmakingRequest;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class LobbyDtoMapper {

    public LobbyDto toDto(Lobby lobby) {
        return new LobbyDto(
            lobby.getId().id().toString(),
            lobby.getGameId().toString(),
            lobby.getHostPlayerId().toString(),
            lobby.getMaxPlayers(),
            lobby.getCurrentPlayerCount(),
            lobby.getStatus().name(),
            lobby.getSettings().isPublic(),
            lobby.getSettings().requiresPassword(),
            lobby.getSettings().isAllowSpectators(),
            lobby.getSettings().isUseAiOpponent(),
            lobby.getSettings().getAiDifficulty() != null 
                ? lobby.getSettings().getAiDifficulty().name() 
                : null,
            lobby.getExternalGameId(),
            lobby.getExternalGameUrl(),
            lobby.getParticipants().stream()
                .map(this::toDto)
                .collect(Collectors.toList()),
            lobby.getCreatedAt(),
            lobby.getStartedAt(),
            lobby.getEndedAt(),
            lobby.getWinningPlayerId() != null 
                ? lobby.getWinningPlayerId().toString() 
                : null,
            lobby.canStart()
        );
    }

    public LobbyParticipantDto toDto(LobbyParticipant participant) {
        return new LobbyParticipantDto(
            participant.getId().toString(),
            participant.getPlayerId().toString(),
            participant.getDisplayName(),
            participant.getTeamAssignment(),
            participant.isHost(),
            participant.isReady(),
            participant.getResult() != null ? participant.getResult().name() : null,
            participant.getJoinedAt()
        );
    }

    public LobbyListDto toListDto(List<Lobby> lobbies) {
        List<LobbyDto> lobbyDtos = lobbies.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
        return new LobbyListDto(lobbyDtos, lobbyDtos.size());
    }

    public MatchmakingStatusDto toDto(MatchmakingRequest request) {
        long secondsRemaining = Duration.between(Instant.now(), request.getExpiresAt()).getSeconds();
        if (secondsRemaining < 0) {
            secondsRemaining = 0;
        }
        
        return new MatchmakingStatusDto(
            request.getId().toString(),
            request.getGameId().toString(),
            request.getStatus().name(),
            request.getPreferredSkillLevel().name(),
            request.getMatchedLobbyId() != null 
                ? request.getMatchedLobbyId().toString() 
                : null,
            request.getCreatedAt(),
            request.getExpiresAt(),
            secondsRemaining
        );
    }
}