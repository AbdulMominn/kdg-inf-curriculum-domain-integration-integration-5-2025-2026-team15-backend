package com.banditgames.platform.players.adapter.in.messaging;

import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerAchievement;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import com.banditgames.platform.players.port.out.SavePlayerAchievementPort;
import com.banditgames.platform.players.port.out.SavePlayerPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AchievementMessageListener {
    
    private static final Logger log = LoggerFactory.getLogger(AchievementMessageListener.class);
    
    private final LoadPlayerPort loadPlayerPort;
    private final SavePlayerAchievementPort savePlayerAchievementPort;
    private final SavePlayerPort savePlayerPort;
    
    public AchievementMessageListener(LoadPlayerPort loadPlayerPort,
                                     SavePlayerAchievementPort savePlayerAchievementPort,
                                     SavePlayerPort savePlayerPort) {
        this.loadPlayerPort = loadPlayerPort;
        this.savePlayerAchievementPort = savePlayerAchievementPort;
        this.savePlayerPort = savePlayerPort;
    }
    
    @RabbitListener(queues = "player.achievements.queue")
    @Transactional
    public void handleAchievementAcquired(AchievementAcquiredMessage message) {
        log.info("Received achievement acquired message for player: {}, achievement: {}", 
                 message.playerId(), message.achievementType());
        
        try {
            PlayerId playerId = new PlayerId(message.playerId());
            
            Player player = loadPlayerPort.loadPlayer(playerId)
                .orElseThrow(() -> new IllegalArgumentException("Player not found: " + playerId));
            
            PlayerAchievement achievement = PlayerAchievement.unlock(
                playerId,
                message.gameId(),
                message.achievementType(),
                message.achievementDescription()
            );
            
            savePlayerAchievementPort.savePlayerAchievement(achievement);
            
            player.unlockAchievement(achievement);
            savePlayerPort.savePlayer(player);
            
            log.info("Successfully processed achievement {} for player: {}", 
                     message.achievementType(), message.playerId());
            
        } catch (Exception e) {
            log.error("Error processing achievement message: {}", message, e);
            throw e;
        }
    }
}