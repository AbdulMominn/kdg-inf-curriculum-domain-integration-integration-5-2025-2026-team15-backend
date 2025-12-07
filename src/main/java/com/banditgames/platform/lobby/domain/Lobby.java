package com.banditgames.platform.lobby.domain;

import com.banditgames.platform.common.events.DomainEvent;
import com.banditgames.platform.common.events.LobbyInviteSentEvent;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.exceptions.*;
import com.banditgames.platform.players.domain.PlayerId;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Getter
public class Lobby {
    private final LobbyId id;
    private final GameId gameId;
    private final PlayerId hostPlayerId;
    private final LobbySettings settings;
    private final List<LobbyParticipant> participants;
    private final Instant createdAt;
    private final Instant expiresAt;
    private LobbyStatus status;
    private String gameSessionId;
    
    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();
    
    private Lobby(LobbyId id, GameId gameId, PlayerId hostPlayerId, LobbySettings settings,
                  Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.gameId = gameId;
        this.hostPlayerId = hostPlayerId;
        this.settings = settings;
        this.participants = new ArrayList<>();
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.status = LobbyStatus.WAITING;
    }
    
    public static Lobby create(GameId gameId, PlayerId hostPlayerId, String hostDisplayName,
                               LobbySettings settings, int expirationMinutes) {
        LobbyId lobbyId = new LobbyId();
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationMinutes * 60L);
        
        Lobby lobby = new Lobby(lobbyId, gameId, hostPlayerId, settings, now, expiresAt);
        
        lobby.addParticipant(hostPlayerId, hostDisplayName, null);
        
        return lobby;
    }
    
    public Lobby(LobbyId id, GameId gameId, PlayerId hostPlayerId, LobbySettings settings,
                 List<LobbyParticipant> participants, LobbyStatus status,
                 Instant createdAt, Instant expiresAt) {
        this.id = id;
        this.gameId = gameId;
        this.hostPlayerId = hostPlayerId;
        this.settings = settings;
        this.participants = new ArrayList<>(participants);
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.gameSessionId = null;
    }
    
    public Lobby(LobbyId id, GameId gameId, PlayerId hostPlayerId, LobbySettings settings,
                 List<LobbyParticipant> participants, LobbyStatus status,
                 Instant createdAt, Instant expiresAt, String gameSessionId) {
        this.id = id;
        this.gameId = gameId;
        this.hostPlayerId = hostPlayerId;
        this.settings = settings;
        this.participants = new ArrayList<>(participants);
        this.status = status;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.gameSessionId = gameSessionId;
    }
    
    public void addParticipant(PlayerId playerId, String displayName, String teamAssignment) {
        validateLobbyState(LobbyStatus.WAITING, "Cannot join lobby that is not waiting");
        
        if (isParticipant(playerId)) {
            throw new PlayerAlreadyInLobbyException(playerId.id());
        }
        
        if (isFull()) {
            throw new LobbyFullException(id.id());
        }
        
        LobbyParticipant participant = new LobbyParticipant(playerId, displayName, teamAssignment);
        participants.add(participant);
        
        updateReadyStatus();
    }
    
    public void removeParticipant(PlayerId playerId) {
        validateLobbyState(LobbyStatus.WAITING, "Cannot leave lobby that is not waiting");
        
        if (playerId.equals(hostPlayerId) && participants.size() > 1) {
            throw new InvalidLobbyStateException("Host cannot leave lobby with other players. Cancel the lobby instead.");
        }
        
        participants.removeIf(p -> p.getPlayerId().equals(playerId));
        
        if (participants.isEmpty()) {
            cancel();
        } else {
            updateReadyStatus();
        }
    }
    
    public void setPlayerReady(PlayerId playerId, boolean ready) {
        validateLobbyState(LobbyStatus.WAITING, "Cannot change ready state when lobby is not waiting");
        
        LobbyParticipant participant = findParticipant(playerId)
            .orElseThrow(() -> new PlayerNotInLobbyException(playerId.id()));
        
        participant.setReady(ready);
        updateReadyStatus();
    }
    
    public void togglePlayerReady(PlayerId playerId) {
        validateLobbyState(LobbyStatus.WAITING, "Cannot change ready state when lobby is not waiting");
        
        LobbyParticipant participant = findParticipant(playerId)
            .orElseThrow(() -> new PlayerNotInLobbyException(playerId.id()));
        
        participant.toggleReady();
        updateReadyStatus();
    }
    
    public void startGame(PlayerId requesterId) {
        validateHost(requesterId);
        
        if (status != LobbyStatus.READY && status != LobbyStatus.WAITING) {
            throw new LobbyNotReadyException("Lobby must be in READY or WAITING state to start");
        }
        
        if (!areAllPlayersReady()) {
            throw new LobbyNotReadyException("Not all players are ready");
        }
        
        if (participants.size() < 2 && !settings.isAiOpponentEnabled()) {
            throw new LobbyNotReadyException("Not enough players to start game");
        }
        
        this.status = LobbyStatus.STARTING;
    }
    
    public void setGameSessionId(String gameSessionId) {
        if (this.gameSessionId != null) {
            throw new InvalidLobbyStateException("Game session ID already set");
        }
        this.gameSessionId = gameSessionId;
        this.status = LobbyStatus.IN_GAME;
    }
    
    public void markGameStarted() {
        if (this.status != LobbyStatus.STARTING) {
            throw new InvalidLobbyStateException("Can only mark game as started from STARTING state");
        }
        this.status = LobbyStatus.IN_GAME;
    }
    
    public void cancel() {
        if (status == LobbyStatus.STARTING) {
            throw new InvalidLobbyStateException("Cannot cancel lobby that is already starting");
        }
        this.status = LobbyStatus.CANCELLED;
    }
    
    public void expire() {
        if (status == LobbyStatus.WAITING || status == LobbyStatus.READY) {
            this.status = LobbyStatus.EXPIRED;
        }
    }
    
    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt) || status == LobbyStatus.EXPIRED;
    }
    
    public boolean isFull() {
        return participants.size() >= settings.getMaxPlayers();
    }
    
    public boolean isParticipant(PlayerId playerId) {
        return participants.stream()
            .anyMatch(p -> p.getPlayerId().equals(playerId));
    }
    
    public boolean isHost(PlayerId playerId) {
        return hostPlayerId.equals(playerId);
    }
    
    public boolean areAllPlayersReady() {
        if (participants.isEmpty()) {
            return false;
        }
        return participants.stream().allMatch(LobbyParticipant::isReady);
    }
    
    public int getCurrentPlayerCount() {
        return participants.size();
    }
    
    private void updateReadyStatus() {
        if (areAllPlayersReady() && getCurrentPlayerCount() >= 2) {
            this.status = LobbyStatus.READY;
        } else if (this.status == LobbyStatus.READY) {
            this.status = LobbyStatus.WAITING;
        }
    }
    
    private Optional<LobbyParticipant> findParticipant(PlayerId playerId) {
        return participants.stream()
            .filter(p -> p.getPlayerId().equals(playerId))
            .findFirst();
    }
    
    private void validateLobbyState(LobbyStatus expectedStatus, String message) {
        if (this.status != expectedStatus) {
            throw new InvalidLobbyStateException(message + ". Current status: " + this.status);
        }
    }
    
    private void validateHost(PlayerId requesterId) {
        if (!isHost(requesterId)) {
            throw new NotLobbyHostException(requesterId.id(), id.id());
        }
    }
    
    public void invitePlayer(PlayerId inviterId, PlayerId inviteeId) {
        validateHost(inviterId);
        validateLobbyState(LobbyStatus.WAITING, "Cannot invite players when lobby is not waiting");
        
        if (isFull()) {
            throw new LobbyFullException(id.id());
        }
        
        if (isParticipant(inviteeId)) {
            throw new IllegalArgumentException("Player is already in the lobby");
        }
        
        this.uncommittedEvents.add(new LobbyInviteSentEvent(
            id.id(),
            inviterId.id(),
            inviteeId.id()
        ));
    }
    
    public List<DomainEvent> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }
    
    public void commitEvents() {
        uncommittedEvents.clear();
    }
}
