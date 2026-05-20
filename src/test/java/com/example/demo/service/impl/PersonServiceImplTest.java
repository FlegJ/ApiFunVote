package com.example.demo.service.impl;

import com.example.demo.dto.MessageResponseDTO;
import com.example.demo.dto.PersonDTO;
import com.example.demo.dto.PersonRequestDTO;
import com.example.demo.model.PersonEntity;
import com.example.demo.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PersonServiceImplTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonServiceImpl personService;

    private PersonEntity entity1;
    private PersonEntity entity2;

    @BeforeEach
    void setUp() {
        entity1 = PersonEntity.builder()
                .id(1L)
                .firstName("Jules")
                .lastName("Dupont")
                .build();

        entity2 = PersonEntity.builder()
                .id(2L)
                .firstName("Alice")
                .lastName("Martin")
                .build();
    }

    @Test
    void createPerson_whenBothFieldsBlank_shouldReturnPartialMessageAndNotSave() {
        PersonRequestDTO req = new PersonRequestDTO(null, null);

        MessageResponseDTO resp = personService.createPerson(req);

        assertThat(resp.getMessage()).startsWith("Aucun champ");
        verify(personRepository, never()).save(any());
    }

    @Test
    void createPerson_whenFirstNameOnly_shouldSaveAndReturnMessageWithId() {
        PersonRequestDTO req = new PersonRequestDTO("Jules", null);

        PersonEntity saved = PersonEntity.builder()
                .id(10L)
                .firstName("Jules")
                .lastName(null)
                .build();

        when(personRepository.save(any(PersonEntity.class))).thenReturn(saved);

        MessageResponseDTO resp = personService.createPerson(req);

        assertThat(resp.getMessage()).contains("Jules");
        assertThat(resp.getMessage()).contains("(id=10)");

        ArgumentCaptor<PersonEntity> captor = ArgumentCaptor.forClass(PersonEntity.class);
        verify(personRepository, times(1)).save(captor.capture());
        PersonEntity passed = captor.getValue();
        assertThat(passed.getFirstName()).isEqualTo("Jules");
        assertThat(passed.getLastName()).isNull();
    }

    @Test
    void createPerson_shouldTrimFieldsBeforeSaving() {
        PersonRequestDTO req = new PersonRequestDTO("  Jules  ", "  Dupont  ");

        PersonEntity saved = PersonEntity.builder()
                .id(11L)
                .firstName("Jules")
                .lastName("Dupont")
                .build();

        when(personRepository.save(any(PersonEntity.class))).thenReturn(saved);

        MessageResponseDTO resp = personService.createPerson(req);

        assertThat(resp.getMessage()).contains("Jules Dupont");
        assertThat(resp.getMessage()).contains("(id=11)");

        ArgumentCaptor<PersonEntity> captor = ArgumentCaptor.forClass(PersonEntity.class);
        verify(personRepository).save(captor.capture());
        PersonEntity passed = captor.getValue();
        assertThat(passed.getFirstName()).isEqualTo("Jules");
        assertThat(passed.getLastName()).isEqualTo("Dupont");
    }

    @Test
    void getPersonById_found() {
        when(personRepository.findById(1L)).thenReturn(Optional.of(entity1));

        Optional<PersonDTO> dto = personService.getPersonById(1L);

        assertThat(dto).isPresent();
        assertThat(dto.get().getFirstName()).isEqualTo("Jules");
        assertThat(dto.get().getLastName()).isEqualTo("Dupont");
    }

    @Test
    void getPersonById_notFound() {
        when(personRepository.findById(999L)).thenReturn(Optional.empty());

        Optional<PersonDTO> dto = personService.getPersonById(999L);

        assertThat(dto).isNotPresent();
    }

    @Test
    void getAllPersons_shouldReturnMappedList() {
        when(personRepository.findAll()).thenReturn(Arrays.asList(entity1, entity2));

        List<PersonDTO> list = personService.getAllPersons();

        assertThat(list).hasSize(2);
        assertThat(list).extracting(PersonDTO::getFirstName).containsExactly("Jules", "Alice");
    }
}