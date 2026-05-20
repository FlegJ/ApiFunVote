package com.example.demo.dto;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageResponseDTO {
    @Schema(example = "Personne reçue: Jules Dupont (id=1)")
    private String message;
}