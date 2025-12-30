package com.banditgames.platform.players.adapter.in.messaging;

import com.banditgames.platform.lobby.adapter.in.messaging.TicTacToeGameEndedMessage;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerStats;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerAchievementPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static com.banditgames.platform.common.config.RabbitMQTopology.TICTACTOE_GAME_ENDED_PLAYER_QUEUE;

/**
 * Player context listener for game.ended events from Tic-Tac-Toe service.
 * Updates player stats and processes achievements.
 * This maintains separation from the lobby context which only updates lobby status.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TicTacToeGameEndedPlayerListener {
    
    private final LoadPlayerPort loadPlayerPort;
    private final SavePlayerPort savePlayerPort;
    private final SavePlayerAchievementPort savePlayerAchievementPort;
    
    @RabbitListener(queues = TICTACTOE_GAME_ENDED_PLAYER_QUEUE)
    @Transactional
    public void handleGameEnded(TicTacToeGameEndedMessage message) {
        log.info("[Player Context] Received game.ended event for game session: {}, result: {}", 
                 message.game_id(), message.result());
        
        try {
            // Update player stats based on game result
            if ("TIE".equals(message.result())) {
                updatePlayerStatsForTie(message);
            } else if ("WIN".equals(message.result())) {
                updatePlayerStatsForWin(message);
            } else if (message.winner_player_id() != null) {
                // If result string is missing but a winner id is present, treat as WIN
                log.warn("Result field missing for session {} but winner provided; treating as WIN.", message.game_id());
                updatePlayerStatsForWin(message);
            } else {
                log.warn("Unknown or missing result for session {}: {}", message.game_id(), message.result());
            }

            // Process achievements
            if (message.achievements() != null && !message.achievements().isEmpty()) {
                processAchievements(message.achievements(), UUID.fromString(message.game_id()));
            }

            log.info("[Player Context] Successfully processed game.ended event");

        } catch (Exception e) {
            log.error("[Player Context] Error processing game.ended event for session: {}", 
                     message.game_id(), e);
            throw e;
        }
    }
    
    private void updatePlayerStatsForTie(TicTacToeGameEndedMessage message) {
        // Update both players with tie result
        if (message.winner_player_id() != null) {
            updatePlayerStats(new PlayerId(message.winner_player_id()), false, true);
        }
        if (message.loser_player_id() != null) {
            updatePlayerStats(new PlayerId(message.loser_player_id()), false, true);
        }
    }
    
    private void updatePlayerStatsForWin(TicTacToeGameEndedMessage message) {
        // Update winner stats
        if (message.winner_player_id() != null) {
            updatePlayerStats(new PlayerId(message.winner_player_id()), true, false);
            log.info("[Player Context] Updated stats for winner {}", message.winner_player_id());
        }
        
        // Update loser stats
        if (message.loser_player_id() != null) {
            updatePlayerStats(new PlayerId(message.loser_player_id()), false, false);
            log.info("[Player Context] Updated stats for loser {}", message.loser_player_id());
        }
    }
    
    private void updatePlayerStats(PlayerId playerId, boolean won, boolean draw) {
        Player player = loadPlayerPort.loadPlayer(playerId)
            .orElseThrow(() -> new IllegalStateException("Player not found: " + playerId));
        
        // Use domain method to record game
        player.recordGamePlayed(won, draw);
        
        savePlayerPort.savePlayer(player);
        log.info("[Player Context] Updated stats for player {} (won={}, draw={})", 
                 playerId.id(), won, draw);
    }
    
    private void processAchievements(
            List<TicTacToeGameEndedMessage.AchievementUnlocked> achievements,
            UUID gameId) {
        
        for (TicTacToeGameEndedMessage.AchievementUnlocked achievement : achievements) {
            try {
                PlayerId playerId = new PlayerId(achievement.player_id());
                
                // Load player
                Player player = loadPlayerPort.loadPlayer(playerId)
                    .orElseThrow(() -> new IllegalStateException("Player not found: " + playerId));
                
                PlayerAchievement playerAchievement = PlayerAchievement.unlock(
                    playerId,
                    gameId,
                    achievement.achievement_type(),
                    achievement.achievement_description()
                );
                
                // Unlock achievement on player (handles duplicate check)
                player.unlockAchievement(playerAchievement);
                
                // Save both
                savePlayerAchievementPort.savePlayerAchievement(playerAchievement);
                savePlayerPort.savePlayer(player);
                
                log.info("[Player Context] Unlocked achievement {} for player {}", 
                         achievement.achievement_type(), playerId.id());
                
            } catch (Exception e) {
                log.error("[Player Context] Error processing achievement {} for player {}", 
                         achievement.achievement_type(), achievement.player_id(), e);
                // Continue processing other achievements
            }
        }
    }
}
