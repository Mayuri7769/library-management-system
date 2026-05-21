package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.dto.book.BookRequest;
import com.example.library.dto.book.BookResponse;
import com.example.library.exception.BusinessRuleException;
import com.example.library.exception.DuplicateResourceException;
import com.example.library.exception.ResourceNotFoundException;
import com.example.library.repository.BookRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> search(String query) {
        return bookRepository.search(query).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse get(Long id) {
        return toResponse(findActiveBook(id));
    }

    @Transactional
    public BookResponse create(BookRequest request) {
        validateCopies(request.totalCopies(), request.availableCopies());
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new DuplicateResourceException("ISBN already exists");
        }

        Book book = new Book();
        apply(book, request);
        return toResponse(bookRepository.save(book));
    }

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
        return toResponse(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = findActiveBook(id);
        book.setDeleted(true);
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
