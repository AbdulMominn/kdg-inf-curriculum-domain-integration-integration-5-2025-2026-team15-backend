package com.banditgames.platform.backend.games.core;

import com.banditgames.platform.games.core.CreateGameUseCaseImpl;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameConfiguration;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;
import com.banditgames.platform.games.port.in.CreateGameCommand;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CreateGameUseCaseImplTest {

    @Test
    void createGameShouldThrowWhenGameNameAlreadyExists() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        CreateGameUseCaseImpl useCase = new CreateGameUseCaseImpl(loadGamePort, saveGamePort);
        GameId gameId = GameId.of("b423117f-6210-47fb-9553-8c651630c8c9");
        Game game = new Game(gameId, "name", "description", "picture.url", Genre.ACTION, new GameConfiguration("url", 1, 4, 30));
        CreateGameCommand command = new CreateGameCommand(game.getName(), game.getDescription(), game.getThumbnailUrl(), game.getGenre(), game.getConfiguration().getGameUrl(), game.getConfiguration().getMinPlayers(), game.getConfiguration().getMaxPlayers(), game.getConfiguration().getEstimatedPlayTime());

        when(loadGamePort.loadGameByName(command.name()))
                .thenReturn(Optional.of(game));

        verify(saveGamePort, never()).saveGame(any(Game.class));
        assertThrows(IllegalStateException.class, () -> useCase.createGame(command));
    }

    @Test
    void createGameShouldSaveGame() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        CreateGameUseCaseImpl useCase = new CreateGameUseCaseImpl(loadGamePort, saveGamePort);
        GameId gameId = GameId.of("b423117f-6210-47fb-9553-8c651630c8c9");
        Game game = new Game(gameId, "name", "description", "picture.url", Genre.ACTION, new GameConfiguration("url", 1, 4, 30));
        CreateGameCommand command = new CreateGameCommand(game.getName(), game.getDescription(), game.getThumbnailUrl(), game.getGenre(), game.getConfiguration().getGameUrl(), game.getConfiguration().getMinPlayers(), game.getConfiguration().getMaxPlayers(), game.getConfiguration().getEstimatedPlayTime());

        when(loadGamePort.loadGameByName(command.name())).thenReturn(Optional.empty());
        GameId gameId1 = useCase.createGame(command);

        assertNotNull(gameId1);
        verify(saveGamePort, times(1)).saveGame(any(Game.class));
        verify(saveGamePort).saveGame(any(Game.class));
    }
}
