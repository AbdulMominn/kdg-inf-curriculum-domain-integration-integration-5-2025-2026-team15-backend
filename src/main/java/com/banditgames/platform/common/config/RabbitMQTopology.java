package com.banditgames.platform.common.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQTopology {
    
    public static final String GAME_EXCHANGE = "gameExchange";
    
    public static final String PLAYER_ACHIEVEMENTS_QUEUE = "player.achievements.queue";
    public static final String GAME_REGISTERED_QUEUE = "game.registered.queue";
    public static final String TICTACTOE_GAME_STARTED_QUEUE = "tictactoe.game.started.queue";
    public static final String TICTACTOE_GAME_ENDED_LOBBY_QUEUE = "tictactoe.game.ended.lobby.queue";
    public static final String TICTACTOE_GAME_ENDED_PLAYER_QUEUE = "tictactoe.game.ended.player.queue";
    
    public static final String ACHIEVEMENT_ACQUIRED_ROUTING_KEY = "achievement.acquired";
    public static final String GAME_REGISTERED_ROUTING_KEY = "game.registered";
    public static final String GAME_STARTED_ROUTING_KEY = "game.started";
    public static final String GAME_ENDED_ROUTING_KEY = "game.ended";
    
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
    
    @Bean
    Queue ticTacToeGameStartedQueue() {
        return QueueBuilder
                .durable(TICTACTOE_GAME_STARTED_QUEUE)
                .build();
    }
    
    @Bean
    Queue ticTacToeGameEndedLobbyQueue() {
        return QueueBuilder
                .durable(TICTACTOE_GAME_ENDED_LOBBY_QUEUE)
                .build();
    }
    
    @Bean
    Queue ticTacToeGameEndedPlayerQueue() {
        return QueueBuilder
                .durable(TICTACTOE_GAME_ENDED_PLAYER_QUEUE)
                .build();
    }
    
    @Bean
    Binding bindTicTacToeGameStartedToGameExchange() {
        return BindingBuilder
                .bind(ticTacToeGameStartedQueue())
                .to(gameExchange())
                .with(GAME_STARTED_ROUTING_KEY);
    }
    
    @Bean
    Binding bindTicTacToeGameEndedLobbyToGameExchange() {
        return BindingBuilder
                .bind(ticTacToeGameEndedLobbyQueue())
                .to(gameExchange())
                .with(GAME_ENDED_ROUTING_KEY);
    }
    
    @Bean
    Binding bindTicTacToeGameEndedPlayerToGameExchange() {
        return BindingBuilder
                .bind(ticTacToeGameEndedPlayerQueue())
                .to(gameExchange())
                .with(GAME_ENDED_ROUTING_KEY);
    }
}