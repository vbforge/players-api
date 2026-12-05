package com.vbforge.playersapi.service;

import com.vbforge.playersapi.dto.PlayerDto;
import com.vbforge.playersapi.dto.PlayerUpdateDto;

import java.util.List;

public interface PlayerService {

    PlayerDto createPlayer(PlayerDto playerDto);

    PlayerDto getPlayerById(Long playerId);

    List<PlayerDto> getAllPlayers();

    PlayerDto updatePlayer(Long playerId, PlayerUpdateDto updateDto);

    void deletePlayerById(Long playerId);

}
