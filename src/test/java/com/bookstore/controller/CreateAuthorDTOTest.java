package com.bookstore.controller;

import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateAuthorDTOTest {

    @Test
    void dto_shouldExposeAllProperties() {
        CreateAuthorDTO dto = new CreateAuthorDTO();
        Date birthDate = new Date(0);

        dto.setName("Kent Beck");
        dto.setBirthDate(birthDate);
        dto.setNationality("American");
        dto.setEmail("kent@example.com");

        assertEquals("Kent Beck", dto.getName());
        assertEquals(birthDate, dto.getBirthDate());
        assertEquals("American", dto.getNationality());
        assertEquals("kent@example.com", dto.getEmail());
    }
}
