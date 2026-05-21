package com.example.library.dto.book;

import java.time.OffsetDateTime;

public record BookResponse(
        Long id,
        String title,
        String author,
        String isbn,
        String category,
        Integer totalCopies,
        Integer availableCopies,
        String shelfLocation,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
