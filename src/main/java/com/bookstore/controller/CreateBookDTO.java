package com.bookstore.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Request payload for creating a new book")
public class CreateBookDTO {
    @Schema(description = "Book title (required)", example = "Test Driven Development")
    private String title;
    
    @Schema(description = "Book author", example = "Kent Beck")
    private String author;

    @Schema(description = "Author ID (Mongo ObjectId hex string) when linking the book to an existing author", nullable = true, example = "507f1f77bcf86cd799439011")
    private String authorId;
    
    @Schema(description = "Category name (Fiction, Non-Fiction, Science, Biography, Children, Programming)", example = "Programming")
    private String categoryId;
    
    @Schema(description = "Initial quantity in inventory", example = "3")
    private int quantity;
    
    @Schema(description = "Book description", example = "A book about TDD")
    private String description;
    
    @Schema(description = "Book language", example = "English")
    private String language;

    @Schema(description = "Whether book is active on creation (default true)", example = "true")
    private boolean active = true;
    
    @Schema(description = "Inactive date (optional)", nullable = true)
    private Date inactiveDate;

    @Schema(description = "Publisher name", example = "Addison-Wesley")
    private String publisher;
    
    @Schema(description = "Publication date (optional)", nullable = true)
    private Date publisherDate;

    public CreateBookDTO() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Date getInactiveDate() {
        return inactiveDate;
    }

    public void setInactiveDate(Date inactiveDate) {
        this.inactiveDate = inactiveDate;
    }

    public String getPublisher() {
        return publisher;
    }

    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }

    public Date getPublisherDate() {
        return publisherDate;
    }

    public void setPublisherDate(Date publisherDate) {
        this.publisherDate = publisherDate;
    }
}
