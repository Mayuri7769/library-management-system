package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.dto.PageResponse;
import com.example.library.dto.book.BookRequest;
import com.example.library.dto.book.BookResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final AuditLogService auditLogService;

    public BookService(BookRepository bookRepository, AuditLogService auditLogService) {
        this.bookRepository = bookRepository;
        this.auditLogService = auditLogService;
    }

    @Cacheable(value = "bookSearch", key = "#query + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort")
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> search(String query, Pageable pageable) {
        return PageResponse.from(bookRepository.search(query, pageable).map(this::toResponse));
    }

    @Cacheable(value = "bookDetails", key = "#id")
    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return toResponse(findActiveBook(id));
    }

    @CacheEvict(value = {"bookSearch", "bookDetails"}, allEntries = true)
    @Transactional
    public BookResponse create(BookRequest request) {
        validateCopies(request.totalCopies(), request.availableCopies());
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("ISBN already exists");
        }

        Book book = new Book();
        apply(book, request);
        Book saved = bookRepository.save(book);
        auditLogService.record("BOOK_CREATED", "Book", saved.getId(), "Created book " + saved.getTitle());
        return toResponse(saved);
    }

    @CacheEvict(value = {"bookSearch", "bookDetails"}, allEntries = true)
    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        validateCopies(request.totalCopies(), request.availableCopies());
        Book book = findActiveBook(id);
        bookRepository.findByIsbn(request.isbn())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("ISBN already exists");
                });

        apply(book, request);
        auditLogService.record("BOOK_UPDATED", "Book", book.getId(), "Updated book " + book.getTitle());
        return toResponse(book);
    }

    @CacheEvict(value = {"bookSearch", "bookDetails"}, allEntries = true)
    @Transactional
    public void delete(Long id) {
        Book book = findActiveBook(id);
        book.setDeleted(true);
        auditLogService.record("BOOK_DELETED", "Book", book.getId(), "Soft deleted book " + book.getTitle());
    }

    Book findActiveBook(Long id) {
        return bookRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found"));
    }

    private void apply(Book book, BookRequest request) {
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setIsbn(request.isbn().trim());
        book.setCategory(clean(request.category()));
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.availableCopies());
        book.setShelfLocation(clean(request.shelfLocation()));
    }

    private void validateCopies(Integer totalCopies, Integer availableCopies) {
        if (availableCopies > totalCopies) {
            throw new BusinessRuleException("Available copies cannot exceed total copies");
        }
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getIsbn(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getShelfLocation(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
