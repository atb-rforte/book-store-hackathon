package com.bookstore.model;

import java.util.Date;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class AuthorModelTest {

    @Test
    void author_shouldExposeAllProperties() {
        Author author = new Author();
        Date birthDate = new Date(0);
        Date createdAt = new Date(1);
        Date updatedAt = new Date(2);

        author.setId("author-1");
        author.setName("Kent Beck");
        author.setBirthDate(birthDate);
        author.setNationality("American");
        author.setEmail("kent@example.com");
        author.setActive(false);
        author.setCreatedAt(createdAt);
        author.setUpdatedAt(updatedAt);

        assertEquals("author-1", author.getId());
        assertEquals("Kent Beck", author.getName());
        assertEquals(birthDate, author.getBirthDate());
        assertEquals("American", author.getNationality());
        assertEquals("kent@example.com", author.getEmail());
        assertFalse(author.isActive());
        assertEquals(createdAt, author.getCreatedAt());
        assertEquals(updatedAt, author.getUpdatedAt());
    }
}
