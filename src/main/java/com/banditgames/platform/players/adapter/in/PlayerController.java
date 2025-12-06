package com.banditgames.platform.players.adapter.in;

import com.banditgames.platform.players.adapter.in.dto.PlayerDto;
import com.banditgames.platform.players.adapter.in.mapper.PlayerDtoMapper;
import com.banditgames.platform.players.adapter.in.request.CreatePlayerRequest;
import com.banditgames.platform.players.adapter.in.request.SendFriendRequestRequest;
import com.banditgames.platform.players.adapter.in.response.FriendRequestResponse;
import com.banditgames.platform.players.adapter.in.response.PlayerIdResponse;
import com.banditgames.platform.players.domain.Player;
import com.banditgames.platform.players.domain.PlayerId;
import com.banditgames.platform.players.domain.PlayerSettings;
import com.banditgames.platform.players.port.in.CreatePlayerCommand;
import com.banditgames.platform.players.port.in.CreatePlayerUseCase;
import com.banditgames.platform.players.port.in.GetPlayerFriendsUseCase;
import com.banditgames.platform.players.port.in.SendFriendRequestCommand;
import com.banditgames.platform.players.port.in.SendFriendRequestUseCase;
import com.banditgames.platform.players.port.out.LoadPlayerPort;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.StandardClaimNames;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final CreatePlayerUseCase createPlayerUseCase;
    private final LoadPlayerPort loadPlayerPort;
    private final GetPlayerFriendsUseCase getPlayerFriendsUseCase;
    private final SendFriendRequestUseCase sendFriendRequestUseCase;
    private final PlayerDtoMapper playerDtoMapper;

    public PlayerController(
            CreatePlayerUseCase createPlayerUseCase,
            LoadPlayerPort loadPlayerPort,
            GetPlayerFriendsUseCase getPlayerFriendsUseCase,
            SendFriendRequestUseCase sendFriendRequestUseCase,
            PlayerDtoMapper playerDtoMapper) {
        this.createPlayerUseCase = createPlayerUseCase;
        this.loadPlayerPort = loadPlayerPort;
        this.getPlayerFriendsUseCase = getPlayerFriendsUseCase;
        this.sendFriendRequestUseCase = sendFriendRequestUseCase;
        this.playerDtoMapper = playerDtoMapper;
    }

    @PostMapping()
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PlayerIdResponse> createPlayer(
            @Valid @RequestBody CreatePlayerRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        String username = jwt.getClaimAsString(StandardClaimNames.PREFERRED_USERNAME);
        String email = jwt.getClaimAsString(StandardClaimNames.EMAIL);

        CreatePlayerCommand command = new CreatePlayerCommand(
                PlayerId.of(userId),
                username,
                email,
                request.displayName(),
                new PlayerSettings(
                        request.notificationSettings().notificationsEnabled(),
                        request.notificationSettings().friendRequestsEnabled()
                )
        );

        PlayerId playerId = createPlayerUseCase.createPlayer(command);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new PlayerIdResponse(playerId.id().toString()));
    }


    @GetMapping
    public ResponseEntity<List<PlayerDto>> getAllPlayers() {
        List<PlayerDto> players = loadPlayerPort.loadAllPlayers().stream()
            .map(playerDtoMapper::toDto)
            .toList();

        return ResponseEntity.ok(players);
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerDto> getPlayer(@PathVariable String playerId) {
        Player player = loadPlayerPort.loadPlayer(PlayerId.of(playerId))
            .orElseThrow(() -> new IllegalArgumentException("Player not found"));

        return ResponseEntity.ok(playerDtoMapper.toDto(player));
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<PlayerDto> getPlayerByUsername(@PathVariable String username) {
        return loadPlayerPort.loadPlayerByUsername(username)
            .map(player -> ResponseEntity.ok(playerDtoMapper.toDto(player)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<PlayerDto> getCurrentPlayer(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        
        return loadPlayerPort.loadPlayer(PlayerId.of(userId))
            .map(player -> ResponseEntity.ok(playerDtoMapper.toDto(player)))
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{playerId}/friends")
    public ResponseEntity<List<PlayerDto>> getPlayerFriends(@PathVariable String playerId) {
        List<Player> friends = getPlayerFriendsUseCase.getPlayerFriends(PlayerId.of(playerId));
        
        List<PlayerDto> friendDtos = friends.stream()
            .map(playerDtoMapper::toDto)
            .toList();
        
        return ResponseEntity.ok(friendDtos);
    }

    @PostMapping("/friends/request")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<FriendRequestResponse> sendFriendRequest(
            @Valid @RequestBody SendFriendRequestRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        
        String userId = jwt.getClaimAsString(StandardClaimNames.SUB);
        
        SendFriendRequestCommand command = new SendFriendRequestCommand(
            PlayerId.of(userId),
            PlayerId.of(request.recipientId())
        );
        
        var friendshipId = sendFriendRequestUseCase.sendFriendRequest(command);
        
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(new FriendRequestResponse(friendshipId.toString()));
    }

}