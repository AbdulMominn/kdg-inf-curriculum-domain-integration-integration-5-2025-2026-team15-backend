package com.banditgames.platform.lobby.port.out;

import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyId;
import com.banditgames.platform.players.domain.PlayerId;

import java.util.List;
import java.util.Optional;

public interface LoadLobbyPort {
    Optional<Lobby> loadLobby(LobbyId lobbyId);
    Optional<Lobby> loadLobbyByPlayer(PlayerId playerId);
    List<Lobby> loadPublicLobbiesByGame(GameId gameId);
    Optional<Lobby> loadLobbyByGameSessionId(String gameSessionId);
}
