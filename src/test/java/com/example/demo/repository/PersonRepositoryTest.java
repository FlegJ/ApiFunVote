package com.example.demo.repository;

import com.example.demo.model.PersonEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class PersonRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    private PersonEntity person1;
    private PersonEntity person2;

    @BeforeEach
    void setUp() {
        person1 = PersonEntity.builder()
                .firstName("Jules")
                .lastName("Dupont")
                .build();

        person2 = PersonEntity.builder()
                .firstName("Alice")
                .lastName("Martin")
                .build();

        personRepository.deleteAll();
    }

    @Test
    void testSavePerson() {
        PersonEntity saved = personRepository.save(person1);

        assertNotNull(saved.getId());
        assertEquals("Jules", saved.getFirstName());
        assertEquals("Dupont", saved.getLastName());
    }

    @Test
    void testFindById() {
        PersonEntity saved = personRepository.save(person1);

        Optional<PersonEntity> found = personRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Jules", found.get().getFirstName());
    }

    @Test
    void testFindByIdNotFound() {
        Optional<PersonEntity> found = personRepository.findById(999L);

        assertFalse(found.isPresent());
    }

    @Test
    void testFindAll() {
        personRepository.save(person1);
        personRepository.save(person2);

        List<PersonEntity> all = personRepository.findAll();

        assertEquals(2, all.size());
    }

    @Test
    void testDeleteById() {
        PersonEntity saved = personRepository.save(person1);
        Long id = saved.getId();

        personRepository.deleteById(id);

        Optional<PersonEntity> found = personRepository.findById(id);
        assertFalse(found.isPresent());
    }

    @Test
    void testUpdate() {
        PersonEntity saved = personRepository.save(person1);
        saved.setFirstName("UpdatedName");

        PersonEntity updated = personRepository.save(saved);

        assertEquals("UpdatedName", updated.getFirstName());
        assertEquals("Dupont", updated.getLastName());
    }
}