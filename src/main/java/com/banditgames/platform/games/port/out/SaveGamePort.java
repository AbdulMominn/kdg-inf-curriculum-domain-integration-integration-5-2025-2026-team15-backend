package com.banditgames.platform.games.port.out;

import com.banditgames.platform.games.domain.Game;

public interface SaveGamePort {
    Game saveGame(Game game);
}