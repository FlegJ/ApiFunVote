package com.example.demo.controller;

import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.dto.PersonDTO;
import com.example.demo.dto.PersonRequestDTO;
import com.example.demo.service.PersonService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HelloController.class)
class HelloControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PersonService personService;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGetHello() throws Exception {
        mockMvc.perform(get("/api/hello")
                .param("name", "Jules"))
                .andExpect(status().isOk())
                .andExpect(content().string("Bonjour, Jules !"));
    }

    @Test
    void testGetHelloDefaultName() throws Exception {
        mockMvc.perform(get("/api/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Bonjour, Monde !"));
    }

    @Test
    void testCreatePersonSuccess() throws Exception {
        PersonRequestDTO req = new PersonRequestDTO("Jules", "Dupont");
        MessageResponseDTO respDto = new MessageResponseDTO("Personne reçue: Jules Dupont (id=1)");

        when(personService.createPerson(any(PersonRequestDTO.class))).thenReturn(respDto);

        mockMvc.perform(post("/api/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Personne reçue: Jules Dupont (id=1)"));
    }

    @Test
    void testCreatePersonFirstNameOnly() throws Exception {
        PersonRequestDTO req = new PersonRequestDTO("Jules", null);
        MessageResponseDTO respDto = new MessageResponseDTO("Personne reçue: Jules (id=2)");

        when(personService.createPerson(any(PersonRequestDTO.class))).thenReturn(respDto);

        mockMvc.perform(post("/api/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Personne reçue: Jules (id=2)"));
    }

    @Test
    void testCreatePersonLastNameOnly() throws Exception {
        PersonRequestDTO req = new PersonRequestDTO(null, "Dupont");
        MessageResponseDTO respDto = new MessageResponseDTO("Personne reçue: Dupont (id=3)");

        when(personService.createPerson(any(PersonRequestDTO.class))).thenReturn(respDto);

        mockMvc.perform(post("/api/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Personne reçue: Dupont (id=3)"));
    }

    @Test
    void testCreatePersonEmptyFields() throws Exception {
        PersonRequestDTO req = new PersonRequestDTO(null, null);
        MessageResponseDTO respDto = new MessageResponseDTO("Aucun champ renseigné : ni firstName ni lastName");

        when(personService.createPerson(any(PersonRequestDTO.class))).thenReturn(respDto);

        mockMvc.perform(post("/api/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isPartialContent())
                .andExpect(jsonPath("$.message").value("Aucun champ renseigné : ni firstName ni lastName"));
    }

    @Test
    void testCreatePersonEmptyBody() throws Exception {
        MessageResponseDTO respDto = new MessageResponseDTO("Aucun champ renseigné : ni firstName ni lastName");

        when(personService.createPerson(any())).thenReturn(respDto);

        mockMvc.perform(post("/api/person")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
                .andExpect(status().isPartialContent())
                .andExpect(jsonPath("$.message").value("Aucun champ renseigné : ni firstName ni lastName"));
    }

    @Test
    void testListPersons() throws Exception {
        PersonDTO p1 = PersonDTO.builder().id(1L).firstName("Jules").lastName("Dupont").build();
        PersonDTO p2 = PersonDTO.builder().id(2L).firstName("Alice").lastName("Martin").build();
        List<PersonDTO> persons = Arrays.asList(p1, p2);

        when(personService.getAllPersons()).thenReturn(persons);

        mockMvc.perform(get("/api/persons"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].firstName").value("Jules"))
                .andExpect(jsonPath("$[1].firstName").value("Alice"));
    }

    @Test
    void testGetPersonById() throws Exception {
        PersonDTO dto = PersonDTO.builder().id(1L).firstName("Jules").lastName("Dupont").build();

        when(personService.getPersonById(1L)).thenReturn(Optional.of(dto));

        mockMvc.perform(get("/api/persons/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jules"))
                .andExpect(jsonPath("$.lastName").value("Dupont"));
    }

    @Test
    void testGetPersonByIdNotFound() throws Exception {
        when(personService.getPersonById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/persons/999"))
                .andExpect(status().isNotFound());
    }
}