package com.banditgames.platform.lobby.adapter.in.dto;

import java.util.List;

public record LobbyListDto(
    List<LobbyDto> lobbies,
    int totalCount
) {}