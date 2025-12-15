package com.banditgames.platform.games.port.in;

import com.banditgames.platform.games.domain.Game;

import java.util.List;

public interface SearchGamesUseCase {
    List<Game> searchGames(String searchQuery);
}
