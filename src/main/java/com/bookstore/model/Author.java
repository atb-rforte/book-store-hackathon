package com.bookstore.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Author entity managed independently from books")
public class Author {
    @Schema(description = "MongoDB ObjectId in hex string format", example = "507f1f77bcf86cd799439011")
    private String id;

    @Schema(description = "Author full name", example = "Kent Beck")
    private String name;

    @Schema(description = "Author birth date", nullable = true)
    private Date birthDate;

    @Schema(description = "Author nationality", example = "American", nullable = true)
    private String nationality;

    @Schema(description = "Author contact email", example = "kent@example.com", nullable = true)
    private String email;

    @Schema(description = "Whether author is active", example = "true")
    private boolean active = true;

    @Schema(description = "Author creation timestamp")
    private Date createdAt;

    @Schema(description = "Author last update timestamp")
    private Date updatedAt;

    public Author() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(Date birthDate) {
        this.birthDate = birthDate;
    }

    public String getNationality() {
        return nationality;
    }

    public void setNationality(String nationality) {
        this.nationality = nationality;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}
