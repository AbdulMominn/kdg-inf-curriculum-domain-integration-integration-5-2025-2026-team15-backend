package com.banditgames.platform.lobby.port.in;

import com.banditgames.platform.lobby.domain.GameResult;

import java.util.UUID;

public record HandleGameEndedCommand(
    String externalGameId,
    String endReason,
    String winner,
    int totalMoves
) {
    public boolean isDraw() {
        return "DRAW".equalsIgnoreCase(winner);
    }

    public String getWinningTeam() {
        return winner;
    }
}