package com.example.library.repository;

import com.example.library.domain.LoanTransaction;
import com.example.library.domain.enums.LoanStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanTransactionRepository extends JpaRepository<LoanTransaction, Long> {

    boolean existsByBookIdAndMemberIdAndStatusIn(Long bookId, Long memberId, List<LoanStatus> statuses);

    Optional<LoanTransaction> findByIdAndStatusIn(Long id, List<LoanStatus> statuses);

    Page<LoanTransaction> findByMemberId(Long memberId, Pageable pageable);

    Page<LoanTransaction> findByBookId(Long bookId, Pageable pageable);
}
