package com.banditgames.platform.notifications.domain;

public enum NotificationType {

    FRIEND_REQUEST(NotificationActionType.ACCEPT_REJECT),

    LOBBY_INVITE(NotificationActionType.ACCEPT_REJECT),

    FRIEND_REQUEST_ACCEPTED(NotificationActionType.DISMISS_ONLY),

    PLAYER_JOINED_LOBBY(NotificationActionType.DISMISS_ONLY),

    GAME_STARTED(NotificationActionType.DISMISS_ONLY),

    ACHIEVEMENT_UNLOCKED(NotificationActionType.DISMISS_ONLY);
    
    private final NotificationActionType actionType;
    
    NotificationType(NotificationActionType actionType) {
        this.actionType = actionType;
    }
    
    public NotificationActionType getActionType() {
        return actionType;
    }
    
    public boolean requiresResponse() {
        return actionType == NotificationActionType.ACCEPT_REJECT;
    }
}
