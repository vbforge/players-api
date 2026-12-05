package com.vbforge.playersapi.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Used for creating a player and for responses. */
@Schema(description = "PlayerDto model information")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PlayerDto {

    @JsonProperty("player_id")
    @Schema(description = "Player id (generated, read-only)", accessMode = Schema.AccessMode.READ_ONLY)
    private Long playerId;

    @Schema(description = "Player Nationality")
    @NotBlank(message = "nationality should not be null or empty")
    private String nationality;

    @Schema(description = "Player Name")
    @NotBlank(message = "name should not be null or empty")
    private String name;

    @Schema(description = "Player Age")
    @NotNull(message = "age should not be null")
    @Min(value = 14, message = "age should be at least 14")
    @Max(value = 60, message = "age should be at most 60")
    private Integer age;

    @Schema(description = "Player email (unique)")
    @NotBlank(message = "email should not be null or empty; unique value expected")
    @Email(message = "email should be a valid address")
    private String email;

    @Schema(description = "Player salary")
    @NotNull(message = "salary should not be null")
    @PositiveOrZero(message = "salary should not be negative")
    private Double salary;

    @Schema(description = "Player debut year", example = "2015")
    @NotBlank(message = "debutYear should not be null or empty")
    @Pattern(regexp = "\\d{4}", message = "debutYear should be a 4-digit year")
    private String debutYear;

    @Schema(description = "The club the player belongs to (only club_id is used)")
    @NotNull(message = "club must be specified")
    private ClubDto club;

}
