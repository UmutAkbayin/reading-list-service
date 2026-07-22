package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.config.GoogleBooksProperties;
import dev.akbayin.readinglistapp.dto.BookRequest;
import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.exception.ExternalServiceException;
import dev.akbayin.readinglistapp.repository.BookRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final RestClient openLibraryRestClient;
    private final GoogleBooksProperties googleBooksProperties;
    private final BookRepository bookRepository;

    public List<BookResponse> getBooks() {
        var books = bookRepository
            .findAll()
            .stream()
            .map(bookEntity -> BookResponse.of(bookEntity))
            .collect(Collectors.toList());
        return books;
    }

    public Optional<BookResponse> getBookByIsbn(String isbn) {
        Optional<BookEntity> book = bookRepository.findByIsbn13(isbn);
        if (book.isPresent()) {
            return Optional.of(BookResponse.of(book.get()));
        }
        if (!StringUtils.hasText(googleBooksProperties.apiKey())) {
            log.debug("Google Books API key not configured; skipping external lookup for ISBN: {}", isbn);
            return Optional.empty();
        }
        log.info("Searching Google Books for ISBN: {}", isbn);
        return Optional.ofNullable(fetchFromGoogleBook(isbn))
            .map(GoogleBooksSearchResponse::items)
            .filter(items -> !items.isEmpty())
            .map(List::getFirst)
            .map(googleBook -> {
                var bookEntity = BookEntity.of(googleBook.volumeInfo(), isbn);
                bookRepository.save(bookEntity);
                return BookResponse.of(bookEntity);
            });
    }

    private GoogleBooksSearchResponse fetchFromGoogleBook(String isbn) {
        try {
            return openLibraryRestClient.get()
                .uri(uriBuilder -> uriBuilder
                    .path("/books/v1/volumes")
                    .queryParam("q", "isbn:" + isbn)
                    .queryParam("key", googleBooksProperties.apiKey())
                    .build())
                .retrieve()
                .body(GoogleBooksSearchResponse.class);
        } catch (RestClientException e) {
            throw new ExternalServiceException("Google Books API is not responding", e);
        }
    }

    public BookResponse createBook(@Valid BookRequest request) {
        BookEntity book = bookRepository.findByIsbn13(request.isbn13())
            .orElseGet(() -> bookRepository.save(BookEntity.of(request)));
        return BookResponse.of(book);
    }

    @Transactional
    public void deleteBook(String name, String isbn) {
        bookRepository.deleteByIsbn13(isbn);
    }
}
