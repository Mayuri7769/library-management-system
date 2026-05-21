package com.example.library.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.example.library.domain.Book;
import com.example.library.domain.Member;
import com.example.library.domain.enums.LoanStatus;
import com.example.library.domain.enums.MemberStatus;
import com.example.library.dto.loan.IssueBookRequest;
import com.example.library.exception.BusinessRuleException;
import com.example.library.repository.LoanTransactionRepository;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class LoanServiceTest {

    private final LoanTransactionRepository loanRepository = Mockito.mock(LoanTransactionRepository.class);
    private final BookService bookService = Mockito.mock(BookService.class);
    private final MemberService memberService = Mockito.mock(MemberService.class);
    private final AuditLogService auditLogService = Mockito.mock(AuditLogService.class);
    private final LoanService loanService = new LoanService(loanRepository, bookService, memberService, auditLogService);

    @Test
    void issueRejectsUnavailableBook() throws Exception {
        Book book = new Book();
        setId(book, 1L);
        book.setTitle("Domain-Driven Design");
        book.setIsbn("9780321125217");
        book.setAvailableCopies(0);
        book.setTotalCopies(1);

        Member member = new Member();
        setId(member, 2L);
        member.setStatus(MemberStatus.ACTIVE);

        when(bookService.findActiveBook(1L)).thenReturn(book);
        when(memberService.findMember(2L)).thenReturn(member);

        IssueBookRequest request = new IssueBookRequest(1L, 2L, LocalDate.now().plusDays(7));

        assertThatThrownBy(() -> loanService.issue(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Book is currently unavailable");
    }

    @Test
    void issueRejectsDuplicateActiveIssue() throws Exception {
        Book book = new Book();
        setId(book, 1L);
        book.setAvailableCopies(1);
        book.setTotalCopies(1);

        Member member = new Member();
        setId(member, 2L);
        member.setStatus(MemberStatus.ACTIVE);

        when(bookService.findActiveBook(1L)).thenReturn(book);
        when(memberService.findMember(2L)).thenReturn(member);
        when(loanRepository.existsByBookIdAndMemberIdAndStatusIn(1L, 2L, List.of(LoanStatus.ISSUED, LoanStatus.OVERDUE)))
                .thenReturn(true);

        IssueBookRequest request = new IssueBookRequest(1L, 2L, LocalDate.now().plusDays(7));

        assertThatThrownBy(() -> loanService.issue(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Member already has an active issue for this book");
    }

    private void setId(Object target, Long id) throws Exception {
        Field field = target.getClass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(target, id);
    }
}
