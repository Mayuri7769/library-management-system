package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.domain.LoanTransaction;
import com.example.library.domain.Member;
import com.example.library.domain.enums.LoanStatus;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.dto.loan.IssueBookRequest;
import com.example.library.dto.loan.LoanTransactionResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.LoanTransactionRepository;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LoanService {

    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ISSUED, LoanStatus.OVERDUE);

    private final LoanTransactionRepository loanRepository;
    private final BookService bookService;
    private final MemberService memberService;

    public LoanService(LoanTransactionRepository loanRepository, BookService bookService, MemberService memberService) {
        this.loanRepository = loanRepository;
        this.bookService = bookService;
        this.memberService = memberService;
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
        return toResponse(loanRepository.save(transaction));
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
        return toResponse(transaction);
    }

    @Transactional(readOnly = true)
    public List<LoanTransactionResponse> history(Long memberId, Long bookId) {
        List<LoanTransaction> transactions;
        if (memberId != null) {
            transactions = loanRepository.findByMemberIdOrderByIssuedAtDesc(memberId);
        } else if (bookId != null) {
            transactions = loanRepository.findByBookIdOrderByIssuedAtDesc(bookId);
        } else {
            transactions = loanRepository.findAllByOrderByIssuedAtDesc();
        }
        return transactions.stream().map(this::toResponse).toList();
    }

    private LoanStatus statusFor(LocalDate dueDate, OffsetDateTime returnedAt) {
        if (returnedAt != null) {
            return LoanStatus.RETURNED;
        }
        return dueDate.isBefore(LocalDate.now()) ? LoanStatus.OVERDUE : LoanStatus.ISSUED;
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
                status
        );
    }
}
