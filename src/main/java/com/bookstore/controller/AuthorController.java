package com.bookstore.controller;

import com.bookstore.model.Author;
import com.bookstore.service.AuthorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Authors", description = "Author management operations")
public class AuthorController {
    private final AuthorService authorService;

    public AuthorController() {
        this(new AuthorService());
    }

    public AuthorController(AuthorService authorService) {
        this.authorService = authorService;
    }

    @GET
    @Operation(summary = "List authors", description = "Retrieve all authors, optionally filtering only active entries")
    @ApiResponse(responseCode = "200", description = "Authors returned successfully", content = @Content(schema = @Schema(type = "array", implementation = Author.class)))
    public Response listAuthors(
            @QueryParam("activeOnly")
            @Parameter(name = "activeOnly", description = "When true, returns only active authors") Boolean activeOnly) {
        return Response.ok(authorService.listAuthors(activeOnly)).build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get author", description = "Retrieve a single author by ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Author returned successfully", content = @Content(schema = @Schema(implementation = Author.class))),
        @ApiResponse(responseCode = "404", description = "Author not found")
    })
    public Response getAuthor(@PathParam("id") @Parameter(name = "id", description = "Author ID") String id) {
        Author author = authorService.getAuthor(id);
        if (author == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(author).build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create author", description = "Create a new active author")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Author created successfully", content = @Content(schema = @Schema(implementation = Author.class))),
        @ApiResponse(responseCode = "400", description = "Missing author name")
    })
    public Response createAuthor(@io.swagger.v3.oas.annotations.parameters.RequestBody(required = true, description = "Author data") CreateAuthorDTO request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }

        Author created = authorService.createAuthor(
                request.getName(),
                request.getBirthDate(),
                request.getNationality(),
                request.getEmail());
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(summary = "Soft-delete author", description = "Mark an author as inactive")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Author soft-deleted successfully", content = @Content(schema = @Schema(implementation = Author.class))),
        @ApiResponse(responseCode = "404", description = "Author not found")
    })
    public Response softDeleteAuthor(@PathParam("id") @Parameter(name = "id", description = "Author ID") String id) {
        Author deleted = authorService.softDeleteAuthor(id);
        if (deleted == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }

        return Response.ok(deleted).build();
    }
}
