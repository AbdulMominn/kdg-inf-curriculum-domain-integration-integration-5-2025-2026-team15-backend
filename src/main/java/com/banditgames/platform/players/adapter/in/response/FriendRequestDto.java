package com.banditgames.platform.players.adapter.in.response;

import com.banditgames.platform.players.adapter.in.dto.PlayerDto;
import java.time.Instant;

/**
 * DTO representing a friend request relevant to the current authenticated player.
 *
 * Fields:
 * - friendshipId: the UUID (string) of the friendship record
 * - other: the other player's public details (for incoming requests this is the requester,
 *          for outgoing requests this is the recipient)
 * - createdAt: timestamp when the request was created
 * - incoming: true if the request is incoming to the current player, false if outgoing
 */
public record FriendRequestDto(
    String friendshipId,
    PlayerDto other,
    Instant createdAt,
    boolean incoming
) {}
