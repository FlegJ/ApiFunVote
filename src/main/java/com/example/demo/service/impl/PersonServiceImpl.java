package com.example.demo.service.impl;

import com.example.demo.dto.PersonDTO;
import com.example.demo.dto.PersonRequestDTO;
import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.model.PersonEntity;
import com.example.demo.repository.PersonRepository;
import com.example.demo.service.PersonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PersonServiceImpl implements PersonService {

    private final PersonRepository personRepository;

    @Override
    public MessageResponseDTO createPerson(PersonRequestDTO request) {
        boolean firstBlank = (request == null) || (request.getFirstName() == null) || request.getFirstName().trim().isEmpty();
        boolean lastBlank = (request == null) || (request.getLastName() == null) || request.getLastName().trim().isEmpty();

        if (firstBlank && lastBlank) {
            return new MessageResponseDTO("Aucun champ renseigné : ni firstName ni lastName");
        }

        String first = firstBlank ? null : request.getFirstName().trim();
        String last = lastBlank ? null : request.getLastName().trim();

        PersonEntity entity = PersonEntity.builder()
                .firstName(first)
                .lastName(last)
                .build();

        PersonEntity saved = personRepository.save(entity);

        String full = (first == null ? "" : first) + (last == null ? "" : " " + last);
        return new MessageResponseDTO("Personne reçue: " + full.trim() + " (id=" + saved.getId() + ")");
    }

    @Override
    public Optional<PersonDTO> getPersonById(Long id) {
        return personRepository.findById(id)
                .map(this::mapToDTO);
    }

    @Override
    public List<PersonDTO> getAllPersons() {
        return personRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    private PersonDTO mapToDTO(PersonEntity entity) {
        return PersonDTO.builder()
                .id(entity.getId())
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .build();
    }
}