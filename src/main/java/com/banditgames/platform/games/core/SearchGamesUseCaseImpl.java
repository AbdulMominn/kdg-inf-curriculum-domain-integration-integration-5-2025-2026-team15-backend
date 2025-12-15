package com.banditgames.platform.games.core;

import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.port.in.SearchGamesUseCase;
import com.banditgames.platform.games.port.out.LoadGamePort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SearchGamesUseCaseImpl implements SearchGamesUseCase {
    private final LoadGamePort loadGamePort;

    public SearchGamesUseCaseImpl(LoadGamePort loadGamePort) {
        this.loadGamePort = loadGamePort;
    }

    @Override
    public List<Game> searchGames(String searchQuery) {
        if (searchQuery == null || searchQuery.isBlank()) {
            return List.of();
        }

        return loadGamePort.searchGamesByName(searchQuery);
    }
}
