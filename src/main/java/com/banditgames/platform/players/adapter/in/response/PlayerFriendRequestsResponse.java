package com.banditgames.platform.players.adapter.in.response;

import java.util.List;

/**
 * Wrapper response for friend requests related to the current authenticated player.
 *
 * The response separates incoming (requests received by the current player) and
 * outgoing (requests sent by the current player) friend requests into two lists.
 */
public record PlayerFriendRequestsResponse(
    List<FriendRequestDto> incoming,
    List<FriendRequestDto> outgoing
) {}
