package com.banditgames.platform.lobby.port.in;

public interface StartGameUseCase {
    StartGameResponse startGame(StartGameCommand command);
}
