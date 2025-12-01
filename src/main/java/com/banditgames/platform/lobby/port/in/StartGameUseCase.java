package com.banditgames.platform.lobby.port.in;

public interface StartGameUseCase {
    StartGameResult startGame(StartGameCommand command);
}