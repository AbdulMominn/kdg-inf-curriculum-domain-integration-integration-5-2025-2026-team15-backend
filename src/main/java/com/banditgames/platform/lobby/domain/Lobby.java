package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.lobby.domain.exceptions.LobbyFullException;
import com.banditgames.platform.lobby.domain.exceptions.InvalidLobbyStateException;
import com.banditgames.platform.lobby.domain.exceptions.PlayerAlreadyInLobbyException;
import com.banditgames.platform.lobby.domain.exceptions.NotLobbyHostException;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Getter
public class Lobby {
    private final LobbyId id;
    private final UUID gameId;
    private final UUID hostPlayerId;
    private final List<LobbyParticipant> participants;
    private final LobbySettings settings;
    private final int maxPlayers;
    private LobbyStatus status;
    private String externalGameId;
    private String externalGameUrl;
    private Instant createdAt;
    private Instant startedAt;
    private Instant endedAt;
    private UUID winningPlayerId;

    private Lobby(LobbyId id, UUID gameId, UUID hostPlayerId, int maxPlayers, LobbySettings settings) {
        this.id = id;
        this.gameId = gameId;
        this.hostPlayerId = hostPlayerId;
        this.maxPlayers = maxPlayers;
        this.settings = settings;
        this.participants = new ArrayList<>();
        this.status = LobbyStatus.WAITING_FOR_PLAYERS;
        this.createdAt = Instant.now();
        
        this.participants.add(LobbyParticipant.createHost(hostPlayerId));
    }

    public Lobby(LobbyId id, UUID gameId, UUID hostPlayerId, int maxPlayers, 
                 LobbySettings settings, List<LobbyParticipant> participants,
                 LobbyStatus status, String externalGameId, String externalGameUrl,
                 Instant createdAt, Instant startedAt, Instant endedAt, UUID winningPlayerId) {
        this.id = id;
        this.gameId = gameId;
        this.hostPlayerId = hostPlayerId;
        this.maxPlayers = maxPlayers;
        this.settings = settings;
        this.participants = new ArrayList<>(participants);
        this.status = status;
        this.externalGameId = externalGameId;
        this.externalGameUrl = externalGameUrl;
        this.createdAt = createdAt;
        this.startedAt = startedAt;
        this.endedAt = endedAt;
        this.winningPlayerId = winningPlayerId;
    }

    public static Lobby create(UUID gameId, UUID hostPlayerId, int maxPlayers, LobbySettings settings) {
        return new Lobby(new LobbyId(), gameId, hostPlayerId, maxPlayers, settings);
    }

    public static Lobby createPublic(UUID gameId, UUID hostPlayerId, int maxPlayers) {
        return new Lobby(new LobbyId(), gameId, hostPlayerId, maxPlayers, LobbySettings.publicLobby());
    }

    public static Lobby createPrivate(UUID gameId, UUID hostPlayerId, int maxPlayers, String password) {
        return new Lobby(new LobbyId(), gameId, hostPlayerId, maxPlayers, LobbySettings.privateLobby(password));
    }

    public void addParticipant(UUID playerId, String displayName) {
        validateCanJoin(playerId);
        
        String teamAssignment = assignTeam();
        LobbyParticipant participant = LobbyParticipant.create(playerId, displayName, teamAssignment);
        this.participants.add(participant);
    }

    public void removeParticipant(UUID playerId) {
        if (status != LobbyStatus.WAITING_FOR_PLAYERS) {
            throw new InvalidLobbyStateException(id.id(), "Cannot leave lobby that is not waiting for players");
        }
        
        if (playerId.equals(hostPlayerId)) {
            // If host leaves, cancel the lobby
            this.status = LobbyStatus.CANCELED;
            return;
        }
        
        participants.removeIf(p -> p.getPlayerId().equals(playerId));
    }

    public void setParticipantReady(UUID playerId, boolean ready) {
        if (status != LobbyStatus.WAITING_FOR_PLAYERS) {
            throw new InvalidLobbyStateException(id.id(), "Cannot change ready status when lobby is not waiting");
        }
        
        LobbyParticipant participant = findParticipant(playerId)
            .orElseThrow(() -> new InvalidLobbyStateException(id.id(), "Player not in lobby: " + playerId));
        
        participant.setReady(ready);
    }

    public void startGame(UUID requestingPlayerId, String externalGameId, String externalGameUrl) {
        validateCanStart(requestingPlayerId);
        
        this.externalGameId = externalGameId;
        this.externalGameUrl = externalGameUrl;
        this.status = LobbyStatus.IN_PROGRESS;
        this.startedAt = Instant.now();
    }

    public void endGame(UUID winnerPlayerId, LobbyStatus endStatus) {
        if (status != LobbyStatus.IN_PROGRESS) {
            throw new InvalidLobbyStateException(id.id(), "Cannot end game that is not in progress");
        }
        
        this.winningPlayerId = winnerPlayerId;
        this.endedAt = Instant.now();
        this.status = endStatus;
    }

    public void cancel() {
        if (status == LobbyStatus.COMPLETED) {
            throw new InvalidLobbyStateException(id.id(), "Cannot cancel completed lobby");
        }
        this.status = LobbyStatus.CANCELED;
        this.endedAt = Instant.now();
    }

    public boolean isHost(UUID playerId) {
        return hostPlayerId.equals(playerId);
    }

    public boolean hasPlayer(UUID playerId) {
        return participants.stream().anyMatch(p -> p.getPlayerId().equals(playerId));
    }

    public boolean isFull() {
        return participants.size() >= maxPlayers;
    }

    public boolean allPlayersReady() {
        return participants.stream().allMatch(LobbyParticipant::isReady);
    }

    public boolean canStart() {
        return status == LobbyStatus.WAITING_FOR_PLAYERS 
            && participants.size() >= 2 
            && allPlayersReady();
    }

    public int getCurrentPlayerCount() {
        return participants.size();
    }

    public Optional<LobbyParticipant> findParticipant(UUID playerId) {
        return participants.stream()
            .filter(p -> p.getPlayerId().equals(playerId))
            .findFirst();
    }

    public Optional<LobbyParticipant> getParticipantByTeam(String team) {
        return participants.stream()
            .filter(p -> team.equals(p.getTeamAssignment()))
            .findFirst();
    }

    private void validateCanJoin(UUID playerId) {
        if (status != LobbyStatus.WAITING_FOR_PLAYERS) {
            throw new InvalidLobbyStateException(id.id(), "Lobby is not accepting players");
        }
        
        if (isFull()) {
            throw new LobbyFullException(id.id());
        }
        
        if (hasPlayer(playerId)) {
            throw new PlayerAlreadyInLobbyException(playerId, id.id());
        }
    }

    private void validateCanStart(UUID requestingPlayerId) {
        if (!isHost(requestingPlayerId)) {
            throw new NotLobbyHostException(requestingPlayerId, id.id());
        }
        
        if (status != LobbyStatus.WAITING_FOR_PLAYERS) {
            throw new InvalidLobbyStateException(id.id(), "Lobby is not in waiting state");
        }
        
        if (participants.size() < 2) {
            throw new InvalidLobbyStateException(id.id(), "Not enough players to start");
        }
        
        if (!allPlayersReady()) {
            throw new InvalidLobbyStateException(id.id(), "Not all players are ready");
        }
    }

    private String assignTeam() {
        // For 2 player games like chess: first player is WHITE, second is BLACK
        if (maxPlayers == 2) {
            boolean whiteAssigned = participants.stream()
                .anyMatch(p -> "WHITE".equals(p.getTeamAssignment()));
            return whiteAssigned ? "BLACK" : "WHITE";
        }
        // For other games, just assign by order
        return "TEAM_" + (participants.size() + 1);
    }
}
