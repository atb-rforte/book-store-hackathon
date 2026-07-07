package com.bookstore.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookModelTest {

    @Test
    void book_shouldExposeAllProperties() {
        Book book = new Book();
        book.setId("id-1");
        book.setTitle("Clean Architecture");
        book.setAuthor("Robert C. Martin");
        book.setAuthorId("author-1");
        book.setCategoryId(6);
        book.setQuantity(4);
        book.setDescription("Architecture book");
        book.setLanguage("English");
        book.setActive(false);
        book.setPublisher("Pearson");

        assertTrue(book.getId().equals("id-1"));
        assertEquals("Clean Architecture", book.getTitle());
        assertEquals("Robert C. Martin", book.getAuthor());
        assertEquals("author-1", book.getAuthorId());
        assertEquals(6, book.getCategoryId());
        assertEquals(4, book.getQuantity());
        assertEquals("Architecture book", book.getDescription());
        assertEquals("English", book.getLanguage());
        assertFalse(book.isActive());
        assertEquals("Pearson", book.getPublisher());
        assertNotNull(book);
    }
}