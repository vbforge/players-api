package com.vbforge.playersapi.service;

import com.vbforge.playersapi.dto.ClubDto;
import com.vbforge.playersapi.dto.PlayerDto;
import com.vbforge.playersapi.dto.PlayerUpdateDto;
import com.vbforge.playersapi.entity.Club;
import com.vbforge.playersapi.entity.Player;
import com.vbforge.playersapi.exception.ClubDoesNotExistException;
import com.vbforge.playersapi.exception.EmailAlreadyExistException;
import com.vbforge.playersapi.exception.PlayerNotExistException;
import com.vbforge.playersapi.mapper.PlayerMapper;
import com.vbforge.playersapi.repository.ClubRepository;
import com.vbforge.playersapi.repository.PlayerRepository;
import com.vbforge.playersapi.service.impl.PlayerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlayerServiceImplTest {

    @Mock PlayerRepository playerRepository;
    @Mock ClubRepository clubRepository;

    PlayerServiceImpl service;
    Club club;

    @BeforeEach
    void setUp() {
        PlayerMapper playerMapper = Mappers.getMapper(PlayerMapper.class);
        service = new PlayerServiceImpl(playerRepository, clubRepository, playerMapper);
        club = new Club();
        club.setClubId(1L);
        club.setTitle("FC Test");
    }

    private PlayerDto dto() {
        PlayerDto d = new PlayerDto();
        d.setName("John");
        d.setNationality("UA");
        d.setAge(25);
        d.setEmail("john@test.com");
        d.setSalary(1000.0);
        d.setDebutYear("2015");
        ClubDto c = new ClubDto();
        c.setClubId(1L);
        d.setClub(c);
        return d;
    }

    @Test
    void createPlayer_duplicateEmail_throws() {
        when(playerRepository.findByEmail("john@test.com")).thenReturn(Optional.of(new Player()));
        assertThrows(EmailAlreadyExistException.class, () -> service.createPlayer(dto()));
        verify(playerRepository, never()).save(any());
    }

    @Test
    void createPlayer_unknownClub_throws() {
        when(playerRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(clubRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(ClubDoesNotExistException.class, () -> service.createPlayer(dto()));
    }

    @Test
    void updatePlayer_changesOnlyProvidedFields() {
        Player p = new Player();
        p.setPlayerId(5L); p.setName("Old"); p.setAge(20); p.setEmail("a@b.c");
        p.setNationality("UA"); p.setSalary(10); p.setDebutYear("2010"); p.setClub(club);
        when(playerRepository.findById(5L)).thenReturn(Optional.of(p));
        when(playerRepository.save(any(Player.class))).thenAnswer(i -> i.getArgument(0));

        PlayerUpdateDto patch = new PlayerUpdateDto();
        patch.setAge(30);

        service.updatePlayer(5L, patch);

        assertEquals(30, p.getAge());
        assertEquals("Old", p.getName());
        assertEquals(10.0, p.getSalary());
    }

    @Test
    void getPlayer_missing_throwsNotFound() {
        when(playerRepository.findById(9L)).thenReturn(Optional.empty());
        assertThrows(PlayerNotExistException.class, () -> service.getPlayerById(9L));
    }
}
