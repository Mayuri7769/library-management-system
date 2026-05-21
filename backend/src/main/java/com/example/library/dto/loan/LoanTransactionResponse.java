package com.example.library.dto.loan;

import com.example.library.domain.enums.LoanStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record LoanTransactionResponse(
        Long id,
        Long bookId,
        String bookTitle,
        String isbn,
        Long memberId,
        String memberName,
        String memberEmail,
        OffsetDateTime issuedAt,
        LocalDate dueDate,
        OffsetDateTime returnedAt,
        LoanStatus status,
        BigDecimal fineAmount
) {
}
