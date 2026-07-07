package com.bookstore.controller;

import com.bookstore.model.Book;
import com.bookstore.service.BookService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@OpenAPIDefinition(
    info = @Info(
        title = "Bookstore API",
        version = "0.1.0-SNAPSHOT",
        description = "Manages book inventory in a bookstore"
    )
)
@Path("/books")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Books", description = "Book inventory operations")
public class BookController {
    private final BookService bookService;

    public BookController() {
        this(new BookService());
    }

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GET
    @Path("/health")
    @Operation(summary = "Health check", description = "Check if service is running")
    @ApiResponse(responseCode = "200", description = "Service is up")
    public Response health() {
        return Response.status(Response.Status.OK).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "List books", description = "Retrieve all books, optionally filtered by category")
    @ApiResponse(responseCode = "200", description = "Books returned successfully", content = @Content(schema = @Schema(type = "array", implementation = Book.class)))
    public Response listBook(
        @QueryParam("category") 
        @Parameter(name = "category", description = "Optional category name filter (Fiction, Non-Fiction, Science, Biography, Children, Programming)") String category,
        @QueryParam("authorId")
        @Parameter(name = "authorId", description = "Optional author filter by Author ID or legacy author name") String authorId) {
        var result = bookService.getBookList(category, authorId);
        return Response.ok(result).build();
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/single")
    @Operation(summary = "Get single book by id or name", description = "Retrieve a single book by ID or title. ID takes precedence over name")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Book returned successfully or null if not found", content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "400", description = "At least one query parameter is required")
    })
    public Response getBook(
        @QueryParam("id") @Parameter(name = "id", description = "Book ID (ObjectId hex string)") String id,
        @QueryParam("name") @Parameter(name = "name", description = "Book title for lookup") String name,
        @QueryParam("author") @Parameter(name = "author", description = "Author filter (Author ID or legacy author name)") String author) {
        var result = bookService.getBook(id, name, author);
        return Response.ok(result).build();
    }

    @PUT
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update book quantity and status", description = "Update existing book by ID. Sets inactiveDate automatically when active becomes false")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Book updated successfully", content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "404", description = "Missing book ID in request")
    })
    public Response updateBook(@io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, description = "Update request with id, quantity, and active status") UpdateBookDTO request) {
        if (request != null && request.getId() != null && !request.getId().isBlank()) {
            Book created = bookService.upsertBook(
                    request.getId(),
                    null,
                    null,
                    null,
                    null,
                    request.getQuantity(),
                    null,
                    null,
                    request.isActive(),
                    null,
                    null,
                    null);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create new book", description = "Create a new book in inventory. Title is required")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Book created successfully", content = @Content(schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "404", description = "Missing title in request")
    })
    public Response createBook(@io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, description = "New book data with required title") CreateBookDTO request) {
        if (request != null && request.getTitle() != null && !request.getTitle().isBlank()) {
            Book created = bookService.upsertBook(
                    null,
                    request.getTitle(),
                    request.getAuthor(),
                    request.getAuthorId(),
                    request.getCategoryId(),
                    request.getQuantity(),
                    request.getDescription(),
                    request.getLanguage(),
                    request.isActive(),
                    request.getInactiveDate(),
                    request.getPublisher(),
                    request.getPublisherDate());
            return Response.status(Response.Status.CREATED).entity(created).build();
        } else {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}
