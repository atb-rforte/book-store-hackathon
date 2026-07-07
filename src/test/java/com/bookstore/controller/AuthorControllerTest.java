package com.bookstore.controller;

import com.bookstore.model.Author;
import com.bookstore.service.AuthorService;
import jakarta.ws.rs.core.Response;
import java.util.ArrayList;
import java.util.Date;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthorControllerTest {

    @Test
    void listAuthors_shouldDelegateToService() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        ArrayList<Author> authors = new ArrayList<>();
        when(service.listAuthors(true)).thenReturn(authors);

        Response response = controller.listAuthors(true);

        assertEquals(200, response.getStatus());
        assertSame(authors, response.getEntity());
        verify(service).listAuthors(true);
    }

    @Test
    void getAuthor_shouldReturnNotFoundWhenMissing() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        when(service.getAuthor("missing")).thenReturn(null);

        Response response = controller.getAuthor("missing");

        assertEquals(404, response.getStatus());
    }

    @Test
    void getAuthor_shouldReturnEntityWhenFound() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        Author author = new Author();
        when(service.getAuthor("author-1")).thenReturn(author);

        Response response = controller.getAuthor("author-1");

        assertEquals(200, response.getStatus());
        assertSame(author, response.getEntity());
        verify(service).getAuthor("author-1");
    }

    @Test
    void createAuthor_shouldReturnBadRequestForMissingName() {
        AuthorController controller = new AuthorController(Mockito.mock(AuthorService.class));

        Response response = controller.createAuthor(new CreateAuthorDTO());

        assertEquals(400, response.getStatus());
    }

    @Test
    void createAuthor_shouldDelegateToServiceForValidRequest() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        Date birthDate = new Date(0);
        Author created = new Author();

        when(service.createAuthor("Kent Beck", birthDate, "American", "kent@example.com"))
                .thenReturn(created);

        CreateAuthorDTO request = new CreateAuthorDTO();
        request.setName("Kent Beck");
        request.setBirthDate(birthDate);
        request.setNationality("American");
        request.setEmail("kent@example.com");

        Response response = controller.createAuthor(request);

        assertEquals(201, response.getStatus());
        assertSame(created, response.getEntity());
        verify(service).createAuthor("Kent Beck", birthDate, "American", "kent@example.com");
    }

    @Test
    void softDelete_shouldReturnNotFoundWhenAuthorMissing() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        when(service.softDeleteAuthor("missing")).thenReturn(null);

        Response response = controller.softDeleteAuthor("missing");

        assertEquals(404, response.getStatus());
    }

    @Test
    void softDelete_shouldReturnEntityWhenDeleted() {
        AuthorService service = Mockito.mock(AuthorService.class);
        AuthorController controller = new AuthorController(service);
        Author deleted = new Author();
        when(service.softDeleteAuthor("author-1")).thenReturn(deleted);

        Response response = controller.softDeleteAuthor("author-1");

        assertEquals(200, response.getStatus());
        assertSame(deleted, response.getEntity());
        verify(service).softDeleteAuthor("author-1");
    }
}
