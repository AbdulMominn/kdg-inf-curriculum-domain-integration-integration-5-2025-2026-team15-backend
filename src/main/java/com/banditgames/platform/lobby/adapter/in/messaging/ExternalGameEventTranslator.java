package com.banditgames.platform.lobby.adapter.in.messaging;

import com.banditgames.platform.lobby.port.in.HandleGameEndedCommand;

public class ExternalGameEventTranslator {

    private ExternalGameEventTranslator() {
    }

    public static HandleGameEndedCommand toHandleGameEndedCommand(GameEndedEvent event) {
        return new HandleGameEndedCommand(
            event.gameId().toString(),
            event.endReason(),
            event.winner(),
            event.totalMoves()
        );
    }
}