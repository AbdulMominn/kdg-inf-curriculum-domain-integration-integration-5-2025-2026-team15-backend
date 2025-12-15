package com.banditgames.platform.games.port.out;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;

import java.util.List;
import java.util.Optional;

public interface LoadGamePort {
    Optional<Game> loadGame(GameId gameId);
    Optional<Game> loadGameByName(String name);
    List<Game> loadAllGames();
    List<Game> loadActiveGames();
    List<Game> loadGamesByGenre(String genre);
    List<Game> searchGamesByName(String query);
}