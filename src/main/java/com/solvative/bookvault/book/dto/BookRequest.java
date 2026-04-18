package com.solvative.bookvault.book.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BookRequest(
        @NotBlank(message = "ISBN is required")
        @Pattern(regexp = "978-\\d{10}", message = "ISBN must match 978-XXXXXXXXXX")
        String isbn,
        @NotBlank(message = "Title is required")
        String title,
        @NotBlank(message = "Author is required")
        String author,
        String genre,
        @Min(value = 1, message = "Total copies must be at least 1")
        int totalCopies,
        @Min(value = 0, message = "Available copies cannot be negative")
        int availableCopies) {
}
