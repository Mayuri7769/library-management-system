package com.example.library.controller;

import com.example.library.dto.PageResponse;
import com.example.library.dto.loan.IssueBookRequest;
import com.example.library.dto.loan.LoanTransactionResponse;
import com.example.library.service.LoanService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/issue")
    public ResponseEntity<LoanTransactionResponse> issue(@Valid @RequestBody IssueBookRequest request) {
        LoanTransactionResponse created = loanService.issue(request);
        return ResponseEntity.created(URI.create("/api/loans/" + created.id())).body(created);
    }

    @PatchMapping("/{id}/return")
    public LoanTransactionResponse returnBook(@PathVariable Long id) {
        return loanService.returnBook(id);
    }

    @GetMapping
    public PageResponse<LoanTransactionResponse> history(
            @RequestParam(required = false) Long memberId,
            @RequestParam(required = false) Long bookId,
            @PageableDefault(size = 10, sort = "issuedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return loanService.history(memberId, bookId, pageable);
    }
}
