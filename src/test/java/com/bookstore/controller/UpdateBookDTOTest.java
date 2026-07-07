package com.bookstore.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class UpdateBookDTOTest {

    @Test
    void dto_shouldExposeAllProperties() {
        UpdateBookDTO dto = new UpdateBookDTO();

        dto.setId("id-1");
        dto.setQuantity(9);
        dto.setActive(false);

        assertEquals("id-1", dto.getId());
        assertEquals(9, dto.getQuantity());
        assertFalse(dto.isActive());
    }
}