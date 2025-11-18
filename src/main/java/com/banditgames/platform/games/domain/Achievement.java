package com.banditgames.platform.games.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Achievement {
    private AchievementId id;
    private String achievementName;
    private String achievementDescription;
    private String imageUrl;
    private int points;

    public Achievement(String achievementName, String achievementDescription, String imageUrl, int points) {
        this.id = new AchievementId();
        this.achievementName = achievementName;
        this.achievementDescription = achievementDescription;
        this.imageUrl = imageUrl;
        this.points = points;
    }

    public void updateDetails(String name, String description, String imageUrl, int points) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Achievement name cannot be empty");
        }
        this.achievementName = name;
        this.achievementDescription = description;
        this.imageUrl = imageUrl;
        this.points = points;
    }
}