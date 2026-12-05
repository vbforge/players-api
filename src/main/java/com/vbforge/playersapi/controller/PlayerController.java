package com.vbforge.playersapi.controller;

import com.vbforge.playersapi.dto.PlayerDto;
import com.vbforge.playersapi.dto.PlayerUpdateDto;
import com.vbforge.playersapi.service.PlayerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "CRUD REST APIs: Player Resource",
        description = "CRUD REST API: Create Player, Get Player, Get All Players, Update Player, Delete Player"
)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    @Operation(summary = "[POST]: create Player",
            description = "Saves a player. club.club_id must reference an existing club.")
    @PostMapping
    public ResponseEntity<PlayerDto> createPlayer(@RequestBody @Valid PlayerDto playerDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(playerService.createPlayer(playerDto));
    }

    @Operation(summary = "[GET]: get Player by id", description = "404 if the player does not exist")
    @GetMapping("/{playerId}")
    public ResponseEntity<PlayerDto> getPlayerById(@PathVariable Long playerId) {
        return ResponseEntity.ok(playerService.getPlayerById(playerId));
    }

    @Operation(summary = "[GET]: get all Players")
    @GetMapping
    public ResponseEntity<List<PlayerDto>> getAllPlayers() {
        return ResponseEntity.ok(playerService.getAllPlayers());
    }

    @Operation(summary = "[PATCH]: update Player",
            description = "Partial update: only the fields present in the body are changed.")
    @PatchMapping("/{playerId}")
    public ResponseEntity<PlayerDto> updatePlayer(@PathVariable Long playerId,
                                                  @RequestBody @Valid PlayerUpdateDto updateDto) {
        return ResponseEntity.ok(playerService.updatePlayer(playerId, updateDto));
    }

    @Operation(summary = "[DELETE]: delete Player", description = "204 on success")
    @DeleteMapping("/{playerId}")
    public ResponseEntity<Void> deletePlayerById(@PathVariable Long playerId) {
        playerService.deletePlayerById(playerId);
        return ResponseEntity.noContent().build();
    }

}
