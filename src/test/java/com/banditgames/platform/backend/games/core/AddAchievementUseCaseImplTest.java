package com.banditgames.platform.backend.games.core;

import com.banditgames.platform.games.core.AddAchievementUseCaseImpl;
import com.banditgames.platform.games.domain.*;
import com.banditgames.platform.games.port.in.AddAchievementCommand;
import com.banditgames.platform.games.port.in.AddAchievementUseCase;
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
public class AddAchievementUseCaseImplTest{
    @Test
     void addAchievementShouldDelegateToLoadGameAndSaveGamePortsAndShouldReturnCorrectId() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        AddAchievementUseCaseImpl useCase = new AddAchievementUseCaseImpl(loadGamePort, List.of(saveGamePort));
        GameId gameId = GameId.of("b423117f-6210-47fb-9553-8c651630c8c9");
        Game game = new Game(gameId, "name", "author", "rules", "description", "picture.url", List.of(), Set.of(), 30, Genre.ACTION, new GameConfiguration("url", 1, 4, 30, "INDEXED"));
        AddAchievementCommand command = new AddAchievementCommand(gameId,"name", "description", "picture.url", 5);

        when(loadGamePort.loadGame(gameId)).thenReturn(Optional.of(game));
        when(saveGamePort.saveGame(game)).thenReturn(game);

        AchievementId returnId = useCase.addAchievement(command);

        assertTrue(game.getAchievements().size() == 1);
        assertEquals(game.getAchievements().getFirst().getId(), returnId);
        verify(loadGamePort).loadGame(gameId);
        verify(saveGamePort).saveGame(game);

    }

    @Test
     void addAchievementShouldThrowWhenGameNotFound() {
        LoadGamePort loadGamePort = mock(LoadGamePort.class);
        SaveGamePort saveGamePort = mock(SaveGamePort.class);
        AddAchievementUseCaseImpl useCase = new AddAchievementUseCaseImpl(loadGamePort, List.of(saveGamePort));
        AddAchievementCommand command = new AddAchievementCommand(new GameId(),"name", "description", "picture.url", 5);
        assertThrows(IllegalArgumentException.class, () -> useCase.addAchievement(command)
        );
    }
}
