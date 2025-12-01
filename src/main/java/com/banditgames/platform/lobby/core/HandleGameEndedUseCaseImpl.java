package com.banditgames.platform.lobby.core;

import com.banditgames.platform.lobby.domain.GameResult;
import com.banditgames.platform.lobby.domain.Lobby;
import com.banditgames.platform.lobby.domain.LobbyParticipant;
import com.banditgames.platform.lobby.domain.LobbyStatus;
import com.banditgames.platform.lobby.domain.exceptions.LobbyNotFoundException;
import com.banditgames.platform.lobby.port.in.HandleGameEndedCommand;
import com.banditgames.platform.lobby.port.in.HandleGameEndedUseCase;
import com.banditgames.platform.lobby.port.out.LobbyEventPublisherPort;
import com.banditgames.platform.lobby.port.out.LoadLobbyPort;
import com.banditgames.platform.lobby.port.out.SaveLobbyPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class HandleGameEndedUseCaseImpl implements HandleGameEndedUseCase {

    private static final Logger log = LoggerFactory.getLogger(HandleGameEndedUseCaseImpl.class);

    private final LoadLobbyPort loadLobbyPort;
    private final SaveLobbyPort saveLobbyPort;
    private final LobbyEventPublisherPort eventPublisherPort;

    public HandleGameEndedUseCaseImpl(LoadLobbyPort loadLobbyPort,
                                       SaveLobbyPort saveLobbyPort,
                                       LobbyEventPublisherPort eventPublisherPort) {
        this.loadLobbyPort = loadLobbyPort;
        this.saveLobbyPort = saveLobbyPort;
        this.eventPublisherPort = eventPublisherPort;
    }

    @Override
    @Transactional
    public void handleGameEnded(HandleGameEndedCommand command) {
        log.info("Handling game ended for external game: {}, winner: {}", 
                 command.externalGameId(), command.winner());

        Lobby lobby = loadLobbyPort.loadLobbyByExternalGameId(command.externalGameId())
            .orElseThrow(() -> new LobbyNotFoundException(
                UUID.fromString("00000000-0000-0000-0000-000000000000")));

        UUID winnerPlayerId = determineWinner(lobby, command);
        updateParticipantResults(lobby, command);

        lobby.endGame(winnerPlayerId, LobbyStatus.COMPLETED);
        saveLobbyPort.saveLobby(lobby);

        eventPublisherPort.publishGameEnded(lobby);
        log.info("Game ended successfully for lobby: {}", lobby.getId().id());
    }

    private UUID determineWinner(Lobby lobby, HandleGameEndedCommand command) {
        if (command.isDraw()) {
            return null;
        }

        String winningTeam = command.getWinningTeam();
        Optional<LobbyParticipant> winner = lobby.getParticipantByTeam(winningTeam);
        
        return winner.map(LobbyParticipant::getPlayerId).orElse(null);
    }

    private void updateParticipantResults(Lobby lobby, HandleGameEndedCommand command) {
        if (command.isDraw()) {
            lobby.getParticipants().forEach(p -> p.setResult(GameResult.DRAW));
        } else {
            String winningTeam = command.getWinningTeam();
            for (LobbyParticipant participant : lobby.getParticipants()) {
                if (winningTeam.equals(participant.getTeamAssignment())) {
                    participant.setResult(GameResult.WIN);
                } else {
                    participant.setResult(GameResult.LOSS);
                }
            }
        }
    }
}