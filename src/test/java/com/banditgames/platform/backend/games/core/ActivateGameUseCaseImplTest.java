package com.banditgames.platform.backend.games.core;

import com.banditgames.platform.games.core.ActivateGameUseCaseImpl;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameConfiguration;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ActivateGameUseCaseImplTest {

    @Test
    void activateGameShouldLoadActivateAndSaveGame(){
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);

        ActivateGameUseCaseImpl useCase = new ActivateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));

        GameId gameId = new GameId();

        Game game = new Game(
                gameId,
                "test game",
                "author",
                "rules",
                "description",
                "picture.png",
                List.of(),
                Set.of(),
                30,
                Genre.ACTION,
                new GameConfiguration("url", 1, 4, 30, "INDEXED")
        );

        game.deactivate();

        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(game));

        useCase.activateGame(gameId);

        assertTrue(game.isActive());
        verify(saveGamePort).saveGame(game);
        verify(loadGamePort).loadGame(gameId);
    }

    @Test
    void deactivateGameShouldLoadDeactivateAndSaveGame() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);

        ActivateGameUseCaseImpl useCase =
                new ActivateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));

        GameId gameId = new GameId();

        Game game = new Game(
                gameId,
                "test Game",
                "author",
                "rules",
                "description",
                "picture.png",
                List.of(),
                Set.of(),
                30,
                Genre.ACTION,
                new GameConfiguration("url", 1, 4, 30, "INDEXED")
        );

        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(game));

        useCase.deactivateGame(gameId);

        assertFalse(game.isActive());
        verify(saveGamePort).saveGame(game);
        verify(loadGamePort).loadGame(gameId);
    }

    @Test
    void activateGameShouldThrowWhenGameNotFound() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);

        ActivateGameUseCaseImpl useCase =
                new ActivateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));

        GameId gameId = new GameId();

        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.activateGame(gameId));

        verify(loadGamePort).loadGame(gameId);
        verify(saveGamePort, never()).saveGame(any());
    }

    @Test
    void deactivateGameShouldThrowWhenGameNotFound() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);

        ActivateGameUseCaseImpl useCase =
                new ActivateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));

        GameId gameId = new GameId();

        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> useCase.deactivateGame(gameId));

        verify(loadGamePort).loadGame(gameId);
        verify(saveGamePort, never()).saveGame(any());
    }
}
