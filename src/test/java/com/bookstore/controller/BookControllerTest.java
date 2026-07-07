package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BookControllerTest {

    @Test
    void health_shouldReturnOk() {
        BookController controller = new BookController(Mockito.mock(BookService.class));

        Response response = controller.health();

        assertEquals(200, response.getStatus());
    }

    @Test
    void listBook_shouldDelegateToService() {
        BookService mockService = Mockito.mock(BookService.class);
        BookController controller = new BookController(mockService);
        ArrayList<Book> books = new ArrayList<>();
        when(mockService.getBookList("Programming")).thenReturn(books);

        Response response = controller.listBook("Programming");

        assertEquals(200, response.getStatus());
        assertSame(books, response.getEntity());
        verify(mockService).getBookList("Programming");
    }

    @Test
    void getBook_shouldRejectAuthorFilter() {
        BookController controller = new BookController(Mockito.mock(BookService.class));

        assertThrows(UnsupportedOperationException.class, () -> controller.getBook(null, null, "Martin Fowler"));
    }

    @Test
    void getBook_shouldDelegateToService() {
        BookService mockService = Mockito.mock(BookService.class);
        BookController controller = new BookController(mockService);
        Book book = new Book();
        when(mockService.getBook("id-1", "Clean Code")).thenReturn(book);

        Response response = controller.getBook("id-1", "Clean Code", null);

        assertEquals(200, response.getStatus());
        assertSame(book, response.getEntity());
        verify(mockService).getBook("id-1", "Clean Code");
    }

    @Test
    void updateBook_shouldReturnNotFoundWithoutId() {
        BookController controller = new BookController(Mockito.mock(BookService.class));

        Response response = controller.updateBook(new UpdateBookDTO());

        assertEquals(404, response.getStatus());
    }

    @Test
    void updateBook_shouldDelegateToServiceWhenIdPresent() {
        BookService mockService = Mockito.mock(BookService.class);
        BookController controller = new BookController(mockService);
        Book updated = new Book();
        when(mockService.upsertBook(
                "id-1",
                null,
                null,
                null,
                8,
                null,
                null,
                false,
                null,
                null,
                null)).thenReturn(updated);

        UpdateBookDTO request = new UpdateBookDTO();
        request.setId("id-1");
        request.setQuantity(8);
        request.setActive(false);

        Response response = controller.updateBook(request);

        assertEquals(201, response.getStatus());
        assertSame(updated, response.getEntity());
        verify(mockService).upsertBook(
                "id-1",
                null,
                null,
                null,
                8,
                null,
                null,
                false,
                null,
                null,
                null);
    }

    @Test
    void createBook_shouldReturnNotFoundWithoutTitle() {
        BookController controller = new BookController(Mockito.mock(BookService.class));

        Response response = controller.createBook(new CreateBookDTO());

        assertEquals(404, response.getStatus());
    }

    @Test
    void createBook_shouldDelegateToServiceWhenTitlePresent() {
        BookService mockService = Mockito.mock(BookService.class);
        BookController controller = new BookController(mockService);
        Date inactiveDate = new Date(0);
        Date publisherDate = new Date(1);
        Book created = new Book();
        when(mockService.upsertBook(
                null,
                "Test Driven Development",
                "Kent Beck",
                "Programming",
                3,
                "A book about TDD",
                "English",
                true,
                inactiveDate,
                "Addison-Wesley",
                publisherDate)).thenReturn(created);

        CreateBookDTO request = new CreateBookDTO();
        request.setTitle("Test Driven Development");
        request.setAuthor("Kent Beck");
        request.setCategoryId("Programming");
        request.setQuantity(3);
        request.setDescription("A book about TDD");
        request.setLanguage("English");
        request.setActive(true);
        request.setInactiveDate(inactiveDate);
        request.setPublisher("Addison-Wesley");
        request.setPublisherDate(publisherDate);

        Response response = controller.createBook(request);

        assertEquals(201, response.getStatus());
        assertSame(created, response.getEntity());
        verify(mockService).upsertBook(
                null,
                "Test Driven Development",
                "Kent Beck",
                "Programming",
                3,
                "A book about TDD",
                "English",
                true,
                inactiveDate,
                "Addison-Wesley",
                publisherDate);
    }
}
