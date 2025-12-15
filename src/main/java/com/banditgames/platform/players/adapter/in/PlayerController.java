package com.banditgames.platform.players.adapter.in;

import com.banditgames.platform.players.adapter.in.dto.PlayerDto;
import com.banditgames.platform.players.adapter.in.mapper.PlayerDtoMapper;
import com.banditgames.platform.players.adapter.in.request.CreatePlayerRequest;
import com.banditgames.platform.players.adapter.in.request.SendFriendRequestRequest;
import com.banditgames.platform.players.adapter.in.response.FriendRequestDto;
import com.banditgames.platform.players.adapter.in.response.FriendRequestResponse;
import com.banditgames.platform.players.adapter.in.response.PlayerFriendRequestsResponse;
import com.banditgames.platform.players.adapter.in.response.PlayerIdResponse;
import com.banditgames.platform.players.domain.Friendship;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerSettings;
import com.banditgames.platform.players.port.in.*;
import com.banditgames.platform.players.port.in.GetPlayerFriendRequestsUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final CreatePlayerUseCase createPlayerUseCase;
    private final LoadPlayerPort loadPlayerPort;
    private final GetPlayerFriendsUseCase getPlayerFriendsUseCase;
    private final GetPlayerFriendRequestsUseCase getPlayerFriendRequestsUseCase;
    private final SendFriendRequestUseCase sendFriendRequestUseCase;
    private final AcceptFriendRequestUseCase acceptFriendRequestUseCase;
    private final RejectFriendRequestUseCase rejectFriendRequestUseCase;
    private final RemoveFriendUseCase removeFriendUseCase;
    private final AddFavoriteGameUseCase addFavoriteGameUseCase;
    private final RemoveFavoriteGameUseCase removeFavoriteGameUseCase;
    private final PlayerDtoMapper playerDtoMapper;

    public PlayerController(
        CreatePlayerUseCase createPlayerUseCase,
        LoadPlayerPort loadPlayerPort,
        GetPlayerFriendsUseCase getPlayerFriendsUseCase,
        GetPlayerFriendRequestsUseCase getPlayerFriendRequestsUseCase,
        SendFriendRequestUseCase sendFriendRequestUseCase,
        AcceptFriendRequestUseCase acceptFriendRequestUseCase,
        RejectFriendRequestUseCase rejectFriendRequestUseCase,
        RemoveFriendUseCase removeFriendUseCase,
        AddFavoriteGameUseCase addFavoriteGameUseCase,
        RemoveFavoriteGameUseCase removeFavoriteGameUseCase,
        PlayerDtoMapper playerDtoMapper
    ) {
        this.createPlayerUseCase = createPlayerUseCase;
        this.loadPlayerPort = loadPlayerPort;
        this.getPlayerFriendsUseCase = getPlayerFriendsUseCase;
        this.getPlayerFriendRequestsUseCase = getPlayerFriendRequestsUseCase;
        this.sendFriendRequestUseCase = sendFriendRequestUseCase;
        this.acceptFriendRequestUseCase = acceptFriendRequestUseCase;
        this.rejectFriendRequestUseCase = rejectFriendRequestUseCase;
        this.removeFriendUseCase = removeFriendUseCase;
        this.addFavoriteGameUseCase = addFavoriteGameUseCase;
        this.removeFavoriteGameUseCase = removeFavoriteGameUseCase;
        this.playerDtoMapper = playerDtoMapper;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PlayerIdResponse> createPlayer(
        @Valid @RequestBody CreatePlayerRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        String username = jwt.getClaimAsString(
            StandardClaimNames.PREFERRED_USERNAME
        );
        String email = jwt.getClaimAsString(StandardClaimNames.EMAIL);

        boolean notificationsEnabled = request.notificationSettings() != null
            ? request.notificationSettings().notificationsEnabled()
            : true;
        boolean friendRequestsEnabled = request.notificationSettings() != null
            ? request.notificationSettings().friendRequestsEnabled()
            : true;

        CreatePlayerCommand command = new CreatePlayerCommand(
                PlayerId.of(userId),
                username,
                email,
                request.displayName(),
                request.avatarUrl(),
                request.bio(),
                new PlayerSettings(
                        notificationsEnabled,
                        friendRequestsEnabled
                )
        );

        PlayerId playerId = createPlayerUseCase.createPlayer(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            new PlayerIdResponse(playerId.id().toString())
        );
    }

    @GetMapping
    public ResponseEntity<List<PlayerDto>> getAllPlayers() {
        List<PlayerDto> players = loadPlayerPort
            .loadAllPlayers()
            .stream()
            .map(playerDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(players);
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerDto> getPlayer(@PathVariable String playerId) {
        Player player = loadPlayerPort
            .loadPlayer(PlayerId.of(playerId))
            .orElseThrow(() ->
                new IllegalArgumentException("Player not found")
            );

        return ResponseEntity.ok(playerDtoMapper.toDto(player));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<PlayerDto> getPlayerByUsername(
        @PathVariable String username
    ) {
        return loadPlayerPort
            .loadPlayerByUsername(username)
            .map(player -> ResponseEntity.ok(playerDtoMapper.toDto(player)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PlayerDto> getCurrentPlayer(
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        return loadPlayerPort
            .loadPlayer(PlayerId.of(userId))
            .map(player -> ResponseEntity.ok(playerDtoMapper.toDto(player)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me/friend-requests")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<
        PlayerFriendRequestsResponse
    > getCurrentPlayerFriendRequests(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        PlayerId playerId = PlayerId.of(userId);

        List<Friendship> friendships =
            getPlayerFriendRequestsUseCase.getPlayerFriendRequests(playerId);

        List<FriendRequestDto> incoming = new ArrayList<>();
        List<FriendRequestDto> outgoing = new ArrayList<>();

        for (Friendship friendship : friendships) {
            boolean incomingFlag = friendship
                .getRecipientId()
                .equals(playerId.id());
            UUID otherId = incomingFlag
                ? friendship.getRequesterId()
                : friendship.getRecipientId();

            loadPlayerPort
                .loadPlayer(new PlayerId(otherId))
                .ifPresent(other -> {
                    PlayerDto otherDto = playerDtoMapper.toDto(other);
                    FriendRequestDto dto = new FriendRequestDto(
                        friendship.getId().toString(),
                        otherDto,
                        friendship.getCreatedAt(),
                        incomingFlag
                    );
                    if (incomingFlag) {
                        incoming.add(dto);
                    } else {
                        outgoing.add(dto);
                    }
                });
        }

        return ResponseEntity.ok(
            new PlayerFriendRequestsResponse(incoming, outgoing)
        );
    }

    @GetMapping("/{playerId}/friends")
    public ResponseEntity<List<PlayerDto>> getPlayerFriends(
        @PathVariable String playerId
    ) {
        List<Player> friends = getPlayerFriendsUseCase.getPlayerFriends(
            PlayerId.of(playerId)
        );

        List<PlayerDto> friendDtos = friends
            .stream()
            .map(playerDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(friendDtos);
    }

    @PostMapping("/friends/request")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FriendRequestResponse> sendFriendRequest(
        @Valid @RequestBody SendFriendRequestRequest request,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        SendFriendRequestCommand command = new SendFriendRequestCommand(
            PlayerId.of(userId),
            PlayerId.of(request.recipientId())
        );

        var friendshipId = sendFriendRequestUseCase.sendFriendRequest(command);

        return ResponseEntity.status(HttpStatus.CREATED).body(
            new FriendRequestResponse(friendshipId.toString())
        );
    }

    @PostMapping("/friends/request/{friendshipId}/accept")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> acceptFriendRequest(
        @PathVariable UUID friendshipId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        AcceptFriendRequestCommand command = new AcceptFriendRequestCommand(
            friendshipId,
            PlayerId.of(userId)
        );

        acceptFriendRequestUseCase.acceptFriendRequest(command);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/friends/request/{friendshipId}/reject")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> rejectFriendRequest(
        @PathVariable UUID friendshipId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        RejectFriendRequestCommand command = new RejectFriendRequestCommand(
            friendshipId,
            PlayerId.of(userId)
        );

        rejectFriendRequestUseCase.rejectFriendRequest(command);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me/friends/{friendId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> removeFriend(
        @PathVariable String friendId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        RemoveFriendCommand command = new RemoveFriendCommand(
            PlayerId.of(userId),
            PlayerId.of(friendId)
        );

        removeFriendUseCase.removeFriend(command);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/me/favorites/{gameId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> addFavoriteGame(
        @PathVariable UUID gameId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        AddFavoriteGameCommand command = new AddFavoriteGameCommand(
            PlayerId.of(userId),
            gameId
        );

        addFavoriteGameUseCase.addFavoriteGame(command);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @DeleteMapping("/me/favorites/{gameId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> removeFavoriteGame(
        @PathVariable UUID gameId,
        @AuthenticationPrincipal Jwt jwt
    ) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);

        RemoveFavoriteGameCommand command = new RemoveFavoriteGameCommand(
            PlayerId.of(userId),
            gameId
        );

        removeFavoriteGameUseCase.removeFavoriteGame(command);

        return ResponseEntity.noContent().build();
    }
}
