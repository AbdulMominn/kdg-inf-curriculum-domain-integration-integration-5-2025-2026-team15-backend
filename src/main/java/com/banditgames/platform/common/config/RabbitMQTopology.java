package com.banditgames.platform.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    
    public static final String GAME_EVENTS_EXCHANGE = "game.events";
    
    public static final String PLAYER_ACHIEVEMENTS_QUEUE = "player.achievements.queue";
    
    public static final String ACHIEVEMENT_ACQUIRED_ROUTING_KEY = "achievement.acquired";
    
    @Bean
    TopicExchange gameEventsExchange() {
        return ExchangeBuilder
                .topicExchange(GAME_EVENTS_EXCHANGE)
                .durable(true)
                .build();
    }
    
    @Bean
    Queue playerAchievementsQueue() {
        return QueueBuilder
                .durable(PLAYER_ACHIEVEMENTS_QUEUE)
                .build();
    }
    
    @Bean
    Binding bindPlayerAchievementsToGameEventsExchange() {
        return BindingBuilder
                .bind(playerAchievementsQueue())
                .to(gameEventsExchange())
                .with(ACHIEVEMENT_ACQUIRED_ROUTING_KEY);
    }
}