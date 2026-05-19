package com.example.demo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api")
@Tag(name = "Hello", description = "Endpoints de test")
public class HelloController {

    @GetMapping("/hello")
    @Operation(summary = "Dire bonjour", description = "Retourne un message de salutation simple")
    public ResponseEntity<String> hello(@RequestParam(name = "name", required = false, defaultValue = "Monde") String name) {
        return ResponseEntity.ok("Bonjour, " + name + " !");
    }

    public static class Person {
        public String firstName;
        public String lastName;
    }

    @PostMapping("/person")
    @Operation(summary = "Créer une personne (exemple)", description = "Reçoit un JSON et renvoie un message")
    public ResponseEntity<String> createPerson(@RequestBody Person person) {
        String full = (person.firstName == null ? "" : person.firstName) + " " + (person.lastName == null ? "" : person.lastName);
        return ResponseEntity.ok("Personne reçue: " + full.trim());
    }
}