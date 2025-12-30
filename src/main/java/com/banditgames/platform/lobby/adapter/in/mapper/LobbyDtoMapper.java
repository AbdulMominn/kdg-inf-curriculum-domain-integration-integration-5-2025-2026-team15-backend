package com.banditgames.platform.lobby.adapter.in.mapper;

import com.banditgames.platform.lobby.adapter.in.dto.LobbyDto;
import com.banditgames.platform.lobby.adapter.in.dto.LobbyParticipantDto;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.GameMetadata;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.port.out.LoadGameMetadataPort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class LobbyDtoMapper {
    
    private final LoadGameMetadataPort loadGameMetadataPort;
    
    public LobbyDtoMapper(LoadGameMetadataPort loadGameMetadataPort) {
        this.loadGameMetadataPort = loadGameMetadataPort;
    }
    
    public LobbyDto toDto(Lobby lobby) {
        GameMetadata gameMetadata = loadGameMetadataPort.loadGameMetadata(lobby.getGameId())
            .orElse(null);
        
        Map<String, String> playerGameUrls = lobby.getPlayerGameUrls() != null
            ? lobby.getPlayerGameUrls().entrySet().stream()
                .collect(Collectors.toMap(
                    e -> e.getKey().id().toString(),
                    Map.Entry::getValue
                ))
            : Map.of();

        return new LobbyDto(
            lobby.getId().id().toString(),
            lobby.getGameId().id().toString(),
            gameMetadata != null ? gameMetadata.getGameName() : "Unknown Game",
            lobby.getHostPlayerId().id().toString(),
            lobby.getStatus().name(),
            lobby.getSettings().isPublic(),
            lobby.getSettings().getMaxPlayers(),
            lobby.getCurrentPlayerCount(),
            lobby.getSettings().isAiOpponentEnabled(),
            lobby.getSettings().getAiDifficulty() != null 
                ? lobby.getSettings().getAiDifficulty().name() 
                : null,
            toParticipantDtos(lobby.getParticipants()),
            lobby.getCreatedAt(),
            lobby.getExpiresAt(),
            lobby.getGameSessionId(),
            playerGameUrls,
            lobby.getWinnerPlayerId() != null ? lobby.getWinnerPlayerId().id().toString() : null
        );
    }
    
    public List<LobbyDto> toDtos(List<Lobby> lobbies) {
        return lobbies.stream()
            .map(this::toDto)
            .collect(Collectors.toList());
    }
    
    private List<LobbyParticipantDto> toParticipantDtos(List<LobbyParticipant> participants) {
        return participants.stream()
            .map(this::toParticipantDto)
            .collect(Collectors.toList());
    }
    
    private LobbyParticipantDto toParticipantDto(LobbyParticipant participant) {
        return new LobbyParticipantDto(
            participant.getPlayerId().id().toString(),
            participant.getDisplayName(),
            participant.isReady(),
            participant.getTeamAssignment(),
            participant.getJoinedAt()
        );
    }
}
