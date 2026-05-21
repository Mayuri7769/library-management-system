package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.domain.LoanTransaction;
import com.example.library.domain.Member;
import com.example.library.domain.enums.LoanStatus;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.dto.PageResponse;
import com.example.library.dto.loan.IssueBookRequest;
import com.example.library.dto.loan.LoanTransactionResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.LoanTransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ISSUED, LoanStatus.OVERDUE);
    private static final BigDecimal DAILY_FINE = BigDecimal.valueOf(5);

    private final LoanTransactionRepository loanRepository;
    private final BookService bookService;
    private final MemberService memberService;
    private final AuditLogService auditLogService;

    public LoanService(
            LoanTransactionRepository loanRepository,
            BookService bookService,
            MemberService memberService,
            AuditLogService auditLogService
    ) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.memberService = memberService;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public LoanTransactionResponse issue(IssueBookRequest request) {
        Book book = bookService.findActiveBook(request.bookId());
        Member member = memberService.findMember(request.memberId());

        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new BusinessRuleException("Only active members can issue books");
        }
        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("Book is currently unavailable");
        }
        if (loanRepository.existsByBookIdAndMemberIdAndStatusIn(book.getId(), member.getId(), OPEN_STATUSES)) {
            throw new BusinessRuleException("Member already has an active issue for this book");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);

        LoanTransaction transaction = new LoanTransaction();
        transaction.setBook(book);
        transaction.setMember(member);
        transaction.setIssuedAt(OffsetDateTime.now());
        transaction.setDueDate(request.dueDate());
        transaction.setStatus(statusFor(request.dueDate(), null));
        LoanTransaction saved = loanRepository.save(transaction);
        auditLogService.record("BOOK_ISSUED", "LoanTransaction", saved.getId(), "Issued book " + book.getId() + " to member " + member.getId());
        return toResponse(saved);
    }

    @Transactional
    public LoanTransactionResponse returnBook(Long transactionId) {
        LoanTransaction transaction = loanRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));
        if (transaction.getStatus() == LoanStatus.RETURNED || transaction.getReturnedAt() != null) {
            throw new BusinessRuleException("Book has already been returned");
        }

        Book book = transaction.getBook();
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
        }
        transaction.setReturnedAt(OffsetDateTime.now());
        transaction.setStatus(LoanStatus.RETURNED);
        auditLogService.record("BOOK_RETURNED", "LoanTransaction", transaction.getId(), "Returned book " + book.getId());
        return toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public PageResponse<LoanTransactionResponse> history(Long memberId, Long bookId, Pageable pageable) {
        if (memberId != null) {
            return PageResponse.from(loanRepository.findByMemberId(memberId, pageable).map(this::toResponse));
        }
        if (bookId != null) {
            return PageResponse.from(loanRepository.findByBookId(bookId, pageable).map(this::toResponse));
        }
        return PageResponse.from(loanRepository.findAll(pageable).map(this::toResponse));
    }

    private LoanStatus statusFor(LocalDate dueDate, OffsetDateTime returnedAt) {
        if (returnedAt != null) {
            return LoanStatus.RETURNED;
        }
        return dueDate.isBefore(LocalDate.now()) ? LoanStatus.OVERDUE : LoanStatus.ISSUED;
    }

    private BigDecimal fineFor(LocalDate dueDate, OffsetDateTime returnedAt) {
        LocalDate effectiveDate = returnedAt == null ? LocalDate.now() : returnedAt.toLocalDate();
        long overdueDays = ChronoUnit.DAYS.between(dueDate, effectiveDate);
        if (overdueDays <= 0) {
            return BigDecimal.ZERO;
        }
        return DAILY_FINE.multiply(BigDecimal.valueOf(overdueDays));
    }

    private LoanTransactionResponse toResponse(LoanTransaction transaction) {
        LoanStatus status = statusFor(transaction.getDueDate(), transaction.getReturnedAt());
        return new LoanTransactionResponse(
                transaction.getId(),
                transaction.getBook().getId(),
                transaction.getBook().getTitle(),
                transaction.getBook().getIsbn(),
                transaction.getMember().getId(),
                transaction.getMember().getName(),
                transaction.getMember().getEmail(),
                transaction.getIssuedAt(),
                transaction.getDueDate(),
                transaction.getReturnedAt(),
                status,
                fineFor(transaction.getDueDate(), transaction.getReturnedAt())
        );
    }
}
