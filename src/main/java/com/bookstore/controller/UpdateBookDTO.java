package com.bookstore.controller;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request payload for updating an existing book")
public class UpdateBookDTO {
    @Schema(description = "Book ID to update (required)", example = "507f1f77bcf86cd799439011")
    private String Id;
    
    @Schema(description = "New quantity (only this and active are updatable)", example = "3")
    private int quantity;
    
    @Schema(description = "Whether book is active", example = "true")
    private boolean active;

    public UpdateBookDTO() {}

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
