package com.vbforge.playersapi.controller;

import com.vbforge.playersapi.dto.ClubDto;
import com.vbforge.playersapi.dto.ClubTitleRequest;
import com.vbforge.playersapi.service.ClubService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "CRUD REST APIs: Club Resource",
        description = "CRUD REST API: Create Club, Get Club, Get All Clubs, Update Club, Delete Club"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/clubs")
public class ClubController {

    private final ClubService clubService;

    @Operation(summary = "[POST]: create Club", description = "Saves a club. 201 on success, 409 if the title is taken.")
    @PostMapping
    public ResponseEntity<ClubDto> createClub(@RequestBody @Valid ClubDto clubDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clubService.createClub(clubDto));
    }

    @Operation(summary = "[GET]: get Club by id", description = "404 if the club does not exist")
    @GetMapping("/{clubId}")
    public ResponseEntity<ClubDto> getClubById(@PathVariable Long clubId) {
        return ResponseEntity.ok(clubService.getClubById(clubId));
    }

    @Operation(summary = "[GET]: get all Clubs")
    @GetMapping
    public ResponseEntity<List<ClubDto>> getAllClubs() {
        return ResponseEntity.ok(clubService.getAllClubs());
    }

    @Operation(summary = "[PUT]: rename Club", description = "Changes the club title. Body: {\"title\": \"New name\"}")
    @PutMapping("/{clubId}")
    public ResponseEntity<ClubDto> updateClub(@PathVariable Long clubId,
                                              @RequestBody @Valid ClubTitleRequest request) {
        return ResponseEntity.ok(clubService.updateClub(clubId, request.title()));
    }

    @Operation(summary = "[DELETE]: delete Club",
            description = "Deletes the club AND all of its players (cascade). 204 on success.")
    @DeleteMapping("/{clubId}")
    public ResponseEntity<Void> deleteClub(@PathVariable Long clubId) {
        clubService.deleteClub(clubId);
        return ResponseEntity.noContent().build();
    }

}
