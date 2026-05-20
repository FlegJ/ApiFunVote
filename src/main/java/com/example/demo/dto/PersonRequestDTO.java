package com.example.demo.dto;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PersonRequestDTO {
    @Schema(description = "Prénom", example = "Jules")
    private String firstName;

    @Schema(description = "Nom", example = "Dupont")
    private String lastName;
}