package com.example.library.dto.loan;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record IssueBookRequest(
        @NotNull Long bookId,
        @NotNull Long memberId,
        @NotNull @FutureOrPresent LocalDate dueDate
) {
}
