package com.solvative.bookvault.book;

import com.solvative.bookvault.book.dto.BookRequest;
import com.solvative.bookvault.book.dto.BookResponse;
import com.solvative.bookvault.common.exception.BusinessRuleViolationException;
import com.solvative.bookvault.common.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Cacheable(cacheNames = "books", key = "T(String).format('%s|%s|%s', #genre, #author, #available)")
    @Transactional(readOnly = true)
    public List<BookResponse> getBooks(String genre, String author, Boolean available) {
        Specification<Book> specification = BookSpecifications.withFilters(genre, author, available);
        return bookRepository.findAll(specification).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse getBook(UUID id) {
        return toResponse(getBookEntity(id));
    }

    @Transactional
    @CacheEvict(cacheNames = "books", allEntries = true)
    public BookResponse createBook(BookRequest request) {
        validateRequest(request);
        if (bookRepository.existsByIsbn(request.isbn())) {
            throw new BusinessRuleViolationException("A book with this ISBN already exists");
        }

        Book book = new Book();
        book.setId(UUID.randomUUID());
        updateBookFromRequest(book, request);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    @CacheEvict(cacheNames = "books", allEntries = true)
    public BookResponse updateBook(UUID id, BookRequest request) {
        validateRequest(request);
        if (bookRepository.existsByIsbnAndIdNot(request.isbn(), id)) {
            throw new BusinessRuleViolationException("A book with this ISBN already exists");
        }

        Book book = getBookEntity(id);
        updateBookFromRequest(book, request);
        return toResponse(bookRepository.save(book));
    }

    @Transactional
    @CacheEvict(cacheNames = "books", allEntries = true)
    public void deleteBook(UUID id) {
        bookRepository.delete(getBookEntity(id));
    }

    public Book getBookEntity(UUID id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
    }

    private void validateRequest(BookRequest request) {
        if (request.availableCopies() > request.totalCopies()) {
            throw new BusinessRuleViolationException("Available copies cannot exceed total copies");
        }
    }

    private void updateBookFromRequest(Book book, BookRequest request) {
        book.setIsbn(request.isbn());
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setGenre(request.genre());
        book.setTotalCopies(request.totalCopies());
        book.setAvailableCopies(request.availableCopies());
    }

    private BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getTotalCopies(),
                book.getAvailableCopies());
    }
}
