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

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
public class CreateGameUseCaseImplTest {

    @Test
    void createGameShouldThrowWhenGameNameAlreadyExists() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        CreateGameUseCaseImpl useCase = new CreateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));
        GameId gameId = GameId.of("b423117f-6210-47fb-9553-8c651630c8c9");
        Game game = new Game(gameId, "name", "author", "rules", "description", "picture.url", List.of(), Set.of(), 30, Genre.ACTION, new GameConfiguration("url", 1, 4, 30, "INDEXED"));
        CreateGameCommand command = new CreateGameCommand(
            game.getName(), 
            game.getAuthor(),
            game.getRules(),
            game.getDescription(), 
            game.getThumbnailUrl(),
            game.getImages(),
            game.getTags(),
            game.getEstimatedPlaytimeMinutes(),
            game.getGenre(), 
            game.getConfiguration().getFrontendUrl(), 
            game.getConfiguration().getMinPlayers(), 
            game.getConfiguration().getMaxPlayers(), 
            game.getConfiguration().getEstimatedPlayTime()
        );

        when(loadGamePort.loadGameByName(command.name()))
                .thenReturn(Optional.of(game));

        verify(saveGamePort, never()).saveGame(any(Game.class));
        assertThrows(IllegalStateException.class, () -> useCase.createGame(command));
    }

    @Test
    void createGameShouldSaveGame() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        CreateGameUseCaseImpl useCase = new CreateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));
        GameId gameId = GameId.of("b423117f-6210-47fb-9553-8c651630c8c9");
        Game game = new Game(gameId, "name", "author", "rules", "description", "picture.url", List.of(), Set.of(), 30, Genre.ACTION, new GameConfiguration("url", 1, 4, 30, "INDEXED"));
        CreateGameCommand command = new CreateGameCommand(
            game.getName(), 
            game.getAuthor(),
            game.getRules(),
            game.getDescription(), 
            game.getThumbnailUrl(),
            game.getImages(),
            game.getTags(),
            game.getEstimatedPlaytimeMinutes(),
            game.getGenre(), 
            game.getConfiguration().getFrontendUrl(), 
            game.getConfiguration().getMinPlayers(), 
            game.getConfiguration().getMaxPlayers(), 
            game.getConfiguration().getEstimatedPlayTime()
        );

        when(loadGamePort.loadGameByName(command.name())).thenReturn(Optional.empty());
        GameId gameId1 = useCase.createGame(command);

        assertNotNull(gameId1);
        verify(saveGamePort, times(1)).saveGame(any(Game.class));
        verify(saveGamePort).saveGame(any(Game.class));
    }
}
