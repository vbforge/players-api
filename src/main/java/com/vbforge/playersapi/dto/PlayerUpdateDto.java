package com.vbforge.playersapi.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** PATCH body: every field is optional; only the provided ones are changed. */
@Schema(description = "Partial update of a player; omit fields you do not want to change")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PlayerUpdateDto {

    @Pattern(regexp = ".*\\S.*", message = "nationality should not be blank")
    private String nationality;

    @Pattern(regexp = ".*\\S.*", message = "name should not be blank")
    private String name;

    @Min(value = 14, message = "age should be at least 14")
    @Max(value = 60, message = "age should be at most 60")
    private Integer age;

    @Email(message = "email should be a valid address")
    private String email;

    @PositiveOrZero(message = "salary should not be negative")
    private Double salary;

    @Pattern(regexp = "\\d{4}", message = "debutYear should be a 4-digit year")
    private String debutYear;

    @Schema(description = "Transfer the player to another club (only club_id is used)")
    private ClubDto club;

}
