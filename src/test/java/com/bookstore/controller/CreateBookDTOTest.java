package com.bookstore.controller;

import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateBookDTOTest {

    @Test
    void dto_shouldExposeAllProperties() {
        CreateBookDTO dto = new CreateBookDTO();
        Date inactiveDate = new Date(0);
        Date publisherDate = new Date(1);

        dto.setTitle("Domain-Driven Design");
        dto.setAuthor("Eric Evans");
        dto.setAuthorId("507f1f77bcf86cd799439011");
        dto.setCategoryId("Programming");
        dto.setQuantity(2);
        dto.setDescription("Strategic design");
        dto.setLanguage("English");
        dto.setActive(false);
        dto.setInactiveDate(inactiveDate);
        dto.setPublisher("Addison-Wesley");
        dto.setPublisherDate(publisherDate);

        assertEquals("Domain-Driven Design", dto.getTitle());
        assertEquals("Eric Evans", dto.getAuthor());
        assertEquals("507f1f77bcf86cd799439011", dto.getAuthorId());
        assertEquals("Programming", dto.getCategoryId());
        assertEquals(2, dto.getQuantity());
        assertEquals("Strategic design", dto.getDescription());
        assertEquals("English", dto.getLanguage());
        assertFalse(dto.isActive());
        assertEquals(inactiveDate, dto.getInactiveDate());
        assertEquals("Addison-Wesley", dto.getPublisher());
        assertEquals(publisherDate, dto.getPublisherDate());
        assertTrue(dto.getPublisher() != null);
    }
}