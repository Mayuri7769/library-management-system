package com.example.library.repository;

import com.example.library.domain.Book;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIdAndDeletedFalse(Long id);

    Optional<Book> findByIsbn(String isbn);

    boolean existsByIsbn(String isbn);

    @Query("""
            select b from Book b
            where b.deleted = false
              and (:query is null or :query = ''
                or lower(b.title) like lower(concat('%', :query, '%'))
                or lower(b.author) like lower(concat('%', :query, '%'))
                or lower(b.isbn) like lower(concat('%', :query, '%'))
                or lower(coalesce(b.category, '')) like lower(concat('%', :query, '%')))
            """)
    Page<Book> search(@Param("query") String query, Pageable pageable);
}
