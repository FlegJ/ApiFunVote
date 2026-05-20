package com.example.demo.controller;

import com.example.demo.dto.PersonRequestDTO;
import com.example.demo.dto.PersonDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.service.PersonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Hello", description = "Endpoints de test")
@RequiredArgsConstructor
public class HelloController {

    private final PersonService personService;

    @GetMapping("/hello")
    @Operation(summary = "Dire bonjour", description = "Retourne un message de salutation simple")
    public ResponseEntity<String> hello(@RequestParam(name = "name", required = false, defaultValue = "Monde") String name) {
        return ResponseEntity.ok("Bonjour, " + name + " !");
    }

    @PostMapping("/person")
    @Operation(summary = "Créer une personne (exemple)", description = "Reçoit un JSON et renvoie un message")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Personne reçue",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponseDTO.class))),
        @ApiResponse(responseCode = "206", description = "Champs incomplets (ni firstName ni lastName fournis)",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponseDTO.class)))
    })
    public ResponseEntity<MessageResponseDTO> createPerson(@RequestBody(required = false) PersonRequestDTO person) {
        MessageResponseDTO response = personService.createPerson(person);

        // Si aucun champ renseigné → 206
        if (response.getMessage().startsWith("Aucun champ")) {
            return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT).body(response);
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/persons")
    @Operation(summary = "Lister toutes les personnes")
    public ResponseEntity<List<PersonDTO>> listPersons() {
        return ResponseEntity.ok(personService.getAllPersons());
    }

    @GetMapping("/persons/{id}")
    @Operation(summary = "Récupérer une personne par id")
    public ResponseEntity<PersonDTO> getPerson(@PathVariable("id") Long id) {
        return personService.getPersonById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}