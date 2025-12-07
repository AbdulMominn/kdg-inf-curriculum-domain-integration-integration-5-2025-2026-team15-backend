package com.banditgames.platform.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    
    public static final String GAME_EXCHANGE = "gameExchange";
    
    public static final String PLAYER_ACHIEVEMENTS_QUEUE = "player.achievements.queue";
    public static final String GAME_REGISTERED_QUEUE = "game.registered.queue";
    
    public static final String ACHIEVEMENT_ACQUIRED_ROUTING_KEY = "achievement.acquired";
    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    
    @Bean
    TopicExchange gameExchange() {
        return ExchangeBuilder
                .topicExchange(GAME_EXCHANGE)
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
    Queue gameRegisteredQueue() {
        return QueueBuilder
                .durable(GAME_REGISTERED_QUEUE)
                .build();
    }
    
    @Bean
    Binding bindPlayerAchievementsToGameExchange() {
        return BindingBuilder
                .bind(playerAchievementsQueue())
                .to(gameExchange())
                .with(ACHIEVEMENT_ACQUIRED_ROUTING_KEY);
    }
    
    @Bean
    Binding bindGameRegisteredToGameExchange() {
        return BindingBuilder
                .bind(gameRegisteredQueue())
                .to(gameExchange())
                .with(GAME_REGISTERED_ROUTING_KEY);
    }
}