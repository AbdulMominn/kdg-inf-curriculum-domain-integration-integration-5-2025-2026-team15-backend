package com.banditgames.platform.players.port.out;

import com.banditgames.platform.players.domain.Player;

public interface SavePlayerPort {
    Player savePlayer(Player player);
}