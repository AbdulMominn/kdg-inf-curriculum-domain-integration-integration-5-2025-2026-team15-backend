package com.banditgames.platform.notifications.adapter.in.web;

import com.banditgames.platform.notifications.adapter.in.web.dto.NotificationDto;
import com.banditgames.platform.notifications.adapter.in.web.mapper.NotificationDtoMapper;
import com.banditgames.platform.notifications.adapter.in.web.request.NotificationActionRequest;
import com.banditgames.platform.notifications.domain.Notification;
import com.banditgames.platform.notifications.domain.NotificationId;
import com.banditgames.platform.notifications.port.in.*;
import com.banditgames.platform.players.domain.PlayerId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    private final GetPlayerNotificationsUseCase getPlayerNotificationsUseCase;
    private final AcceptNotificationUseCase acceptNotificationUseCase;
    private final RejectNotificationUseCase rejectNotificationUseCase;
    private final DismissNotificationUseCase dismissNotificationUseCase;
    private final MarkNotificationAsReadUseCase markNotificationAsReadUseCase;
    private final NotificationDtoMapper notificationDtoMapper;
    
    public NotificationController(
            GetPlayerNotificationsUseCase getPlayerNotificationsUseCase,
            AcceptNotificationUseCase acceptNotificationUseCase,
            RejectNotificationUseCase rejectNotificationUseCase,
            DismissNotificationUseCase dismissNotificationUseCase,
            MarkNotificationAsReadUseCase markNotificationAsReadUseCase,
            NotificationDtoMapper notificationDtoMapper) {
        this.getPlayerNotificationsUseCase = getPlayerNotificationsUseCase;
        this.acceptNotificationUseCase = acceptNotificationUseCase;
        this.rejectNotificationUseCase = rejectNotificationUseCase;
        this.dismissNotificationUseCase = dismissNotificationUseCase;
        this.markNotificationAsReadUseCase = markNotificationAsReadUseCase;
        this.notificationDtoMapper = notificationDtoMapper;
    }
    
    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationDto>> getNotifications(@AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        List<Notification> notifications = getPlayerNotificationsUseCase.getPlayerNotifications(playerId);
        return ResponseEntity.ok(notifications.stream()
            .map(notificationDtoMapper::toDto)
            .toList());
    }
    
    @GetMapping("/unread")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationDto>> getUnreadNotifications(@AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        List<Notification> notifications = getPlayerNotificationsUseCase.getUnreadNotifications(playerId);
        return ResponseEntity.ok(notifications.stream()
            .map(notificationDtoMapper::toDto)
            .toList());
    }
    
    @PostMapping("/{notificationId}/accept")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> acceptNotification(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        String displayName = jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME);
        acceptNotificationUseCase.acceptNotification(
            new AcceptNotificationCommand(new NotificationId(notificationId), playerId, displayName)
        );
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{notificationId}/reject")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> rejectNotification(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        rejectNotificationUseCase.rejectNotification(
            new RejectNotificationCommand(new NotificationId(notificationId), playerId)
        );
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{notificationId}/dismiss")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> dismissNotification(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        dismissNotificationUseCase.dismissNotification(
            new DismissNotificationCommand(new NotificationId(notificationId), playerId)
        );
        return ResponseEntity.ok().build();
    }
    
    @PostMapping("/{notificationId}/read")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> markAsRead(
            @PathVariable UUID notificationId,
            @AuthenticationPrincipal Jwt jwt) {
        PlayerId playerId = PlayerId.of(jwt.getClaimAsString(StandardClaimNames.SUB));
        markNotificationAsReadUseCase.markNotificationAsRead(
            new MarkNotificationAsReadCommand(new NotificationId(notificationId), playerId)
        );
        return ResponseEntity.ok().build();
    }
}
