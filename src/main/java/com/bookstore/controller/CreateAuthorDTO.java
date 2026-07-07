package com.bookstore.controller;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Date;

@Schema(description = "Request payload for creating a new author")
public class CreateAuthorDTO {
    @Schema(description = "Author full name (required)", example = "Kent Beck")
    private String name;

    @Schema(description = "Author birth date", nullable = true)
    private Date birthDate;

    @Schema(description = "Author nationality", example = "American", nullable = true)
    private String nationality;

    @Schema(description = "Author email", example = "kent@example.com", nullable = true)
    private String email;

    public CreateAuthorDTO() {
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
}
