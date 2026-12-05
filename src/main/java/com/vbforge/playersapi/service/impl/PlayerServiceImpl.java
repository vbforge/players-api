package com.vbforge.playersapi.service.impl;

import com.vbforge.playersapi.dto.ClubDto;
import com.vbforge.playersapi.dto.PlayerDto;
import com.vbforge.playersapi.dto.PlayerUpdateDto;
import com.vbforge.playersapi.entity.Club;
import com.vbforge.playersapi.entity.Player;
import com.vbforge.playersapi.exception.ClubDoesNotExistException;
import com.vbforge.playersapi.exception.EmailAlreadyExistException;
import com.vbforge.playersapi.exception.InvalidRequestException;
import com.vbforge.playersapi.exception.PlayerNotExistException;
import com.vbforge.playersapi.mapper.PlayerMapper;
import com.vbforge.playersapi.repository.ClubRepository;
import com.vbforge.playersapi.repository.PlayerRepository;
import com.vbforge.playersapi.service.PlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class PlayerServiceImpl implements PlayerService {

    private final PlayerRepository playerRepository;
    private final ClubRepository clubRepository;
    private final PlayerMapper playerMapper;

    @Override
    public PlayerDto createPlayer(PlayerDto playerDto) {
        if (playerRepository.findByEmail(playerDto.getEmail()).isPresent()) {
            throw new EmailAlreadyExistException("Email already exist, and you trying to save existing player.");
        }
        Player player = playerMapper.toEntity(playerDto);
        player.setClub(resolveClub(playerDto.getClub()));
        return playerMapper.toDto(playerRepository.save(player));
    }

    @Override
    @Transactional(readOnly = true)
    public PlayerDto getPlayerById(Long playerId) {
        return playerMapper.toDto(findPlayer(playerId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlayerDto> getAllPlayers() {
        return playerRepository.findAll().stream().map(playerMapper::toDto).toList();
    }

    @Override
    public PlayerDto updatePlayer(Long playerId, PlayerUpdateDto dto) {
        Player player = findPlayer(playerId);

        if (dto.getNationality() != null) player.setNationality(dto.getNationality());
        if (dto.getName() != null)        player.setName(dto.getName());
        if (dto.getAge() != null)         player.setAge(dto.getAge());
        if (dto.getSalary() != null)      player.setSalary(dto.getSalary());
        if (dto.getDebutYear() != null)   player.setDebutYear(dto.getDebutYear());

        if (dto.getEmail() != null && !dto.getEmail().equals(player.getEmail())) {
            playerRepository.findByEmail(dto.getEmail()).ifPresent(other -> {
                throw new EmailAlreadyExistException("Email already used by another player.");
            });
            player.setEmail(dto.getEmail());
        }
        if (dto.getClub() != null) {
            player.setClub(resolveClub(dto.getClub()));
        }
        return playerMapper.toDto(playerRepository.save(player));
    }

    @Override
    public void deletePlayerById(Long playerId) {
        playerRepository.delete(findPlayer(playerId));
    }

    private Player findPlayer(Long playerId) {
        return playerRepository.findById(playerId)
                .orElseThrow(() -> new PlayerNotExistException(
                        "Player not exist; use another id to search; current id is: " + playerId));
    }

    private Club resolveClub(ClubDto clubRef) {
        if (clubRef == null || clubRef.getClubId() == null) {
            throw new InvalidRequestException("club.club_id must be provided");
        }
        return clubRepository.findById(clubRef.getClubId())
                .orElseThrow(() -> new ClubDoesNotExistException(
                        "Club not found with ID: " + clubRef.getClubId()));
    }
}
