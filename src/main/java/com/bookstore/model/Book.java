package com.bookstore.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Book entity representing an inventory item")
public class Book {
    @Schema(description = "MongoDB ObjectId in hex string format", example = "507f1f77bcf86cd799439011")
    private String id;
    
    @Schema(description = "Book title", example = "Test Driven Development")
    private String title;
    
    @Schema(description = "Book author", example = "Kent Beck")
    private String author;

    @Schema(description = "Author ID (Mongo ObjectId hex string) when linked to an Author entity", nullable = true, example = "507f1f77bcf86cd799439011")
    private String authorId;
    
    @Schema(description = "Category ID (1=Fiction, 2=Non-Fiction, 3=Science, 4=Biography, 5=Children, 6=Programming)", example = "6")
    private int categoryId;
    
    @Schema(description = "Number of copies in inventory", example = "3")
    private int quantity;
    
    @Schema(description = "Book description", example = "A book about TDD")
    private String description;
    
    @Schema(description = "Book language", example = "English")
    private String language;

    @Schema(description = "Whether book is currently active in inventory", example = "true")
    private boolean active = true;
    
    @Schema(description = "Date when book was marked inactive (null if active)", nullable = true)
    private Date inactiveDate;

    @Schema(description = "Publisher name", example = "Addison-Wesley")
    private String publisher;
    
    @Schema(description = "Publication date", nullable = true)
    private Date publisherDate;

    public Book() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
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
