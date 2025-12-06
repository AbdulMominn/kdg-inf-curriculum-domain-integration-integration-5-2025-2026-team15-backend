package com.banditgames.platform.backend.games.core;

import com.banditgames.platform.games.core.UpdateGameUseCaseImpl;
import com.banditgames.platform.games.domain.Game;
import com.banditgames.platform.games.domain.GameId;
import com.banditgames.platform.games.domain.Genre;
import com.banditgames.platform.games.port.in.UpdateGameCommand;
import com.banditgames.platform.games.port.out.LoadGamePort;
import com.banditgames.platform.games.port.out.SaveGamePort;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@SpringBootTest
public class UpdateGameUseCaseImplTest {

    @Test
    void updateGameShouldThrowWhenGameNotFound() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        UpdateGameUseCaseImpl useCase = new UpdateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));
        GameId id = GameId.of("00000000-0000-0000-0000-000000000000");
        UpdateGameCommand command = new UpdateGameCommand(id, "name", "author", "rules", "desc", "thumb", Genre.ACTION, 30);

        when(loadGamePort.loadGame(id)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> useCase.updateGame(command));

        verify(saveGamePort, never()).saveGame(any());
    }

    @Test
    void updateGameShouldUpdateAndSaveWhenGameExists() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        UpdateGameUseCaseImpl useCase = new UpdateGameUseCaseImpl(loadGamePort, List.of(saveGamePort));

        GameId gameId = GameId.of("11111111-1111-1111-1111-111111111111");
        Game game = mock(Game.class);

        UpdateGameCommand command = new UpdateGameCommand(
                gameId,
                "New name",
                "New author",
                "New rules",
                "New description",
                "new-thumb.png",
                Genre.ACTION,
                45
        );

        when(loadGamePort.loadGame(gameId))
                .thenReturn(Optional.of(game));

        useCase.updateGame(command);

        verify(game).updateDetails(
                command.name(),
                command.author(),
                command.rules(),
                command.description(),
                command.thumbnailUrl(),
                command.genre(),
                command.estimatedPlaytimeMinutes()
        );

        verify(saveGamePort).saveGame(game);
    }
}
