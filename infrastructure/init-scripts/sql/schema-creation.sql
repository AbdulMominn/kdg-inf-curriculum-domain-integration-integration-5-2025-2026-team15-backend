CREATE SCHEMA IF NOT EXISTS player;
CREATE SCHEMA IF NOT EXISTS game;
CREATE SCHEMA IF NOT EXISTS event;

CREATE TABLE event.event_publication (
    id  UUID PRIMARY KEY,
    completion_date TIMESTAMPTZ,
    event_type VARCHAR(255),
    listener_id VARCHAR(255),
    publication_date TIMESTAMPTZ,
    serialized_event VARCHAR(255)
);

CREATE TABLE player.player (
    player_id UUID  PRIMARY KEY,
    username        VARCHAR(64) NOT NULL UNIQUE,
    avatar_url      VARCHAR(255),
    display_name    VARCHAR(128) NOT NULL,
    email           VARCHAR(128) NOT NULL UNIQUE,
    created_at      TIMESTAMP NOT NULL,
    last_seen       TIMESTAMP
);

CREATE TABLE player.player_stats (
    player_id UUID  PRIMARY KEY,
    games_played    INT NOT NULL DEFAULT 0,
    wins            INT NOT NULL DEFAULT 0,
    losses          INT NOT NULL DEFAULT 0,
    draws           INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_player_stats_player
      FOREIGN KEY (player_id)
      REFERENCES player.player (player_id)
);

CREATE TABLE player.player_settings
(
    player_id               UUID PRIMARY KEY,
    preferred_skill_level   VARCHAR(64) NOT NULL,
    notifications_enabled   BOOLEAN     NOT NULL DEFAULT TRUE,
    friend_requests_enabled BOOLEAN     NOT NULL DEFAULT TIME,
    CONSTRAINT fk_player_settings_player
        FOREIGN KEY (player_id)
            REFERENCES player.player (player_id)

);

CREATE TABLE player.friendship (
      friendship_id UUID PRIMARY KEY,
      requester_id  UUID NOT NULL,
      recipient_id  UUID NOT NULL,
      status        VARCHAR(32) NOT NULL,
      created_at    TIMESTAMPTZ NOT NULL,
      responded_at  TIMESTAMPTZ,
    CONSTRAINT fk_friendship_requester
      FOREIGN KEY (requester_id)
      REFERENCES player.player (player_id),
    CONSTRAINT fk_friendship_recipient
      FOREIGN KEY (recipient_id)
      REFERENCES player.player (player_id)
);

CREATE TABLE player.player_favourite_game (
       player_id   UUID NOT NULL,
       game_id     UUID NOT NULL,
       created_at  TIMESTAMPTZ NOT NULL,
       PRIMARY KEY (player_id, game_id),
      CONSTRAINT fk_fav_player
       FOREIGN KEY (player_id)
       REFERENCES player.player (player_id),
     CONSTRAINT fk_fav_game
       FOREIGN KEY (game_id)
       REFERENCES game.game (game_id)
);

CREATE TABLE game.game (
     game_id            UUID PRIMARY KEY,
     name               VARCHAR(128) NOT NULL,
     description        TEXT,
     active             BOOLEAN NOT NULL DEFAULT TRUE,
     thumbnail_url      VARCHAR(255),
     genre              VARCHAR(32)  NOT NULL,
     game_url           VARCHAR(255) NOT NULL,
     min_players        INT NOT NULL,
     max_players        INT NOT NULL,
     estimated_play_time INT,
     created_at         TIMESTAMP NOT NULL,
     updated_at         TIMESTAMP NOT NULL
);

CREATE TABLE game.achievement (
    achievement_id      UUID PRIMARY KEY,
    game_id             UUID NOT NULL,
    name                VARCHAR(128) NOT NULL,
    description         TEXT,
    unlock_condition_json JSONB,
    CONSTRAINT fk_achievement_game
        FOREIGN KEY (game_id)
             REFERENCES game.game (game_id)
);

CREATE TABLE game.player_achievement (
   player_id      UUID NOT NULL,
   achievement_id UUID NOT NULL,
   game_id        UUID NOT NULL,
   unlocked_at    TIMESTAMP NOT NULL,
   PRIMARY KEY (player_id, achievement_id),
   CONSTRAINT fk_pa_player
       FOREIGN KEY (player_id)
           REFERENCES player.player (player_id),
   CONSTRAINT fk_pa_achievement
       FOREIGN KEY (achievement_id)
           REFERENCES game.achievement (achievement_id),
   CONSTRAINT fk_pa_game
       FOREIGN KEY (game_id)
           REFERENCES game.game (game_id)
);

CREATE TABLE game.game_session (
   session_id          UUID PRIMARY KEY,
   game_id             UUID NOT NULL,
   started_at          TIMESTAMP,
   ended_at            TIMESTAMP,
   current_player_id   UUID,
   created_by_player_id UUID,
   winner_player_id    UUID,
   CONSTRAINT fk_session_game
       FOREIGN KEY (game_id)
           REFERENCES game.game (game_id),
   CONSTRAINT fk_session_current_player
       FOREIGN KEY (current_player_id)
           REFERENCES player.player (player_id),
   CONSTRAINT fk_session_creator
       FOREIGN KEY (created_by_player_id)
           REFERENCES player.player (player_id),
   CONSTRAINT fk_session_winner
       FOREIGN KEY (winner_player_id)
           REFERENCES player.player (player_id)
);

CREATE TABLE game.ai_agent (
   ai_agent_id UUID PRIMARY KEY,
   game_id     UUID NOT NULL,
   name        VARCHAR(128) NOT NULL,
   CONSTRAINT fk_aiagent_game
       FOREIGN KEY (game_id)
           REFERENCES game.game (game_id)
);

CREATE TABLE game.gameplay_event (
   event_id        UUID PRIMARY KEY,
   session_id      UUID NOT NULL,
   turn_number     INT  NOT NULL,
   player_id       UUID,
   ai_agent_id     UUID,
   state_json      JSONB NOT NULL,
   legal_actions_json JSONB,
   win_probability NUMERIC,
   created_at      TIMESTAMP NOT NULL,
   move_coordinates TEXT,
   heuristic_value NUMERIC,
   CONSTRAINT fk_event_session
       FOREIGN KEY (session_id)
           REFERENCES game.game_session (session_id),
   CONSTRAINT fk_event_player
       FOREIGN KEY (player_id)
           REFERENCES player.player (player_id),
   CONSTRAINT fk_event_aiagent
       FOREIGN KEY (ai_agent_id)
           REFERENCES game.ai_agent (ai_agent_id),
   CONSTRAINT uq_event_turn UNIQUE (session_id, turn_number)
);