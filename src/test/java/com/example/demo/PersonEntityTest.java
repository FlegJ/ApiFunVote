package com.example.demo.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class PersonEntityTest {

    private PersonEntity person;

    @BeforeEach
    void setUp() {
        person = new PersonEntity();
    }

    @Test
    void testPersonEntityCreation() {
        person.setFirstName("Jules");
        person.setLastName("Dupont");

        assertEquals("Jules", person.getFirstName());
        assertEquals("Dupont", person.getLastName());
    }

    @Test
    void testPersonEntityBuilder() {
        PersonEntity built = PersonEntity.builder()
                .firstName("Alice")
                .lastName("Martin")
                .build();

        assertEquals("Alice", built.getFirstName());
        assertEquals("Martin", built.getLastName());
    }

    @Test
    void testPrePersist() {
        person.setFirstName("Bob");
        person.setLastName("Smith");
        person.prePersist();

        assertNotNull(person.getCreatedAt());
        assertTrue(person.getCreatedAt().isBefore(Instant.now().plusSeconds(1)));
    }

    @Test
    void testPersonEntityWithId() {
        PersonEntity entity = PersonEntity.builder()
                .id(1L)
                .firstName("Charlie")
                .lastName("Brown")
                .build();

        assertEquals(1L, entity.getId());
        assertEquals("Charlie", entity.getFirstName());
        assertEquals("Brown", entity.getLastName());
    }

    @Test
    void testPersonEntityNoArgsConstructor() {
        PersonEntity entity = new PersonEntity();
        assertNull(entity.getFirstName());
        assertNull(entity.getLastName());
    }

    @Test
    void testPersonEntityAllArgsConstructor() {
        Instant now = Instant.now();
        PersonEntity entity = new PersonEntity(2L, "Diana", "Prince", now);

        assertEquals(2L, entity.getId());
        assertEquals("Diana", entity.getFirstName());
        assertEquals("Prince", entity.getLastName());
        assertEquals(now, entity.getCreatedAt());
    }
}