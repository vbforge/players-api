package com.vbforge.playersapi.mapper;

import com.vbforge.playersapi.dto.PlayerDto;
import com.vbforge.playersapi.entity.Player;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PlayerMapper {

    PlayerDto toDto(Player player);

    /** Id is generated; the club is resolved from the database by the service. */
    @Mapping(target = "playerId", ignore = true)
    @Mapping(target = "club", ignore = true)
    Player toEntity(PlayerDto playerDto);

}
