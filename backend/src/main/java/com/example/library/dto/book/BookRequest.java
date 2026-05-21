package com.example.library.dto.book;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BookRequest(
        @NotBlank @Size(max = 180) String title,
        @NotBlank @Size(max = 140) String author,
        @NotBlank @Size(max = 32) String isbn,
        @Size(max = 100) String category,
        @NotNull @Min(0) Integer totalCopies,
        @NotNull @Min(0) Integer availableCopies,
        @Size(max = 80) String shelfLocation
) {
}
