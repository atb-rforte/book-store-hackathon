package com.bookstore.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CategoryTest {

    @Test
    void staticCategories_shouldContainExpectedEntries() {
        assertEquals(6, Category.STATIC_CATEGORIES.size());
        assertEquals("Programming", Category.STATIC_CATEGORIES.get(5).getName());
    }

    @Test
    void category_shouldExposeIdAndName() {
        Category category = new Category(7, "History");

        assertEquals(7, category.getId());
        assertEquals("History", category.getName());
    }
}