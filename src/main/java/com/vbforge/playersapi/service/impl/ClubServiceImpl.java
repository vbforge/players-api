package com.vbforge.playersapi.service.impl;

import com.vbforge.playersapi.dto.ClubDto;
import com.vbforge.playersapi.entity.Club;
import com.vbforge.playersapi.exception.ClubAlreadyExistException;
import com.vbforge.playersapi.exception.ClubDoesNotExistException;
import com.vbforge.playersapi.mapper.ClubMapper;
import com.vbforge.playersapi.repository.ClubRepository;
import com.vbforge.playersapi.service.ClubService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ClubServiceImpl implements ClubService {

    private final ClubRepository clubRepository;
    private final ClubMapper clubMapper;

    @Override
    public ClubDto createClub(ClubDto clubDto) {
        if (clubRepository.findByTitle(clubDto.getTitle()).isPresent()) {
            throw new ClubAlreadyExistException("Club already exist, use another title");
        }
        Club saved = clubRepository.save(clubMapper.toEntity(clubDto));
        return clubMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ClubDto getClubById(Long clubId) {
        return clubMapper.toDto(findClub(clubId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClubDto> getAllClubs() {
        return clubRepository.findAll().stream().map(clubMapper::toDto).toList();
    }

    @Override
    public ClubDto updateClub(Long clubId, String newTitle) {
        Club club = findClub(clubId);
        clubRepository.findByTitle(newTitle)
                .filter(other -> !other.getClubId().equals(clubId))
                .ifPresent(other -> {
                    throw new ClubAlreadyExistException("Club already exist, use another title");
                });
        club.setTitle(newTitle);
        return clubMapper.toDto(clubRepository.save(club));
    }

    /** Also deletes all players of the club (cascade). */
    @Override
    public void deleteClub(Long clubId) {
        clubRepository.delete(findClub(clubId));
    }

    private Club findClub(Long clubId) {
        return clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubDoesNotExistException(
                        "Club not exist, use another id; current id is: " + clubId));
    }
}
