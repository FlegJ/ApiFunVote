package com.example.demo.service;

import com.example.demo.dto.PersonDTO;
import com.example.demo.dto.PersonRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import java.util.List;
import java.util.Optional;

public interface PersonService {
    MessageResponseDTO createPerson(PersonRequestDTO request);
    Optional<PersonDTO> getPersonById(Long id);
    List<PersonDTO> getAllPersons();
}