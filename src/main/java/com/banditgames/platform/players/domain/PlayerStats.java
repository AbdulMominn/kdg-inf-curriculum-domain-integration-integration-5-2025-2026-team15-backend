package com.banditgames.platform.players.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PlayerStats {
    private int gamesPlayed;
    private int wins;
    private int losses;
    private int draws;

    public static PlayerStats initial() {
        return new PlayerStats(0, 0, 0, 0);
    }

    public PlayerStats recordGame(boolean won, boolean draw) {
        int newGamesPlayed = gamesPlayed + 1;
        int newWins = won ? wins + 1 : wins;
        int newLosses = (!won && !draw) ? losses + 1 : losses;
        int newDraws = draw ? draws + 1 : draws;
        
        return new PlayerStats(newGamesPlayed, newWins, newLosses, newDraws);
    }

    public double getWinRate() {
        return gamesPlayed == 0 ? 0.0 : (double) wins / gamesPlayed;
    }
}