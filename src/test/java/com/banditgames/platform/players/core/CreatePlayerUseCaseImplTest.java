package com.banditgames.platform.players.core;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.in.CreatePlayerCommand;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class CreatePlayerUseCaseImplTest {
//    @Test
//    void createPlayerShouldThrowWhenUsernameAlreadyExists() {
//        // Arrange
//        LoadPlayerPort loadPlayerPort = mock(LoadPlayerPort.class);
//        SavePlayerPort savePlayerPort1 = mock(SavePlayerPort.class);
//        SavePlayerPort savePlayerPort2 = mock(SavePlayerPort.class);
//        List<SavePlayerPort> savePlayerPorts = List.of(savePlayerPort1, savePlayerPort2);
//
//        CreatePlayerUseCaseImpl useCase = new CreatePlayerUseCaseImplTest(loadPlayerPort, List.of(savePlayerPorts));
//
//        PlayerId playerId = PlayerId.of("11111111-1111-1111-1111-111111111111");
//        CreatePlayerCommand command = new CreatePlayerCommand(
//                playerId,
//                "existingUser",
//                "new@email.com"
//        );
//
//
//        when(loadPlayerPort.loadPlayerByUsername(command.username()))
//                .thenReturn(Optional.of(mock(Player.class)));
//
//        assertThrows(
//                IllegalStateException.class,
//                () -> useCase.createPlayer(command)
//        );
//
//        verify(savePlayerPort1, never()).savePlayer(any(Player.class));
//        verify(savePlayerPort2, never()).savePlayer(any(Player.class));
//    }
}
