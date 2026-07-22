package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.config.GoogleBooksProperties;
import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import static dev.akbayin.readinglistapp.testsupport.TestFixtures.ISBN;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultBookEntity;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultGoogleBookItem;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaulterBookRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {
    @Mock
    BookRepository bookRepository;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    RestClient restClient;

    @Mock
    GoogleBooksProperties googleBooksProperties;

    @InjectMocks
    BookService bookService;

    @Test
    void getBooks_withNoBooks_shouldReturnEmptyList() {
        when(bookRepository.findAll()).thenReturn(List.of());

        var books = bookService.getBooks();

        assertThat(books).isEmpty();
    }

    @Test
    void getBooks_withBookByIsbnEntries_returnsBooks() {
        var book = defaultBookEntity();
        var bookDto = BookResponse.of(book);

        when(bookRepository.findAll()).thenReturn(List.of(book));

        var books = bookService.getBooks();

        assertThat(books).hasSize(1);
        assertThat(books.getFirst()).isEqualTo(bookDto);
    }

    @Test
    void getBookByIsbn_whenGoogleReturnsNoItems_returnsEmpty() {
        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.empty());
        when(googleBooksProperties.apiKey()).thenReturn("test-api-key");
        when(restClient.get()
            .uri(any(Function.class))
            .retrieve()
            .body(GoogleBooksSearchResponse.class))
            .thenReturn(new GoogleBooksSearchResponse(List.of()));

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEmpty();
    }

    @Test
    void getBookByIsbn_whenApiKeyNotConfigured_returnsEmptyWithoutCallingGoogle() {
        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.empty());
        when(googleBooksProperties.apiKey()).thenReturn("");

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEmpty();
        verifyNoInteractions(restClient);
    }

    @Test
    void getBookByIsbn_whenDatabaseEntry_returnBook() {
        var book = defaultBookEntity();
        var bookDto = BookResponse.of(book);

        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.of(book));

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEqualTo(Optional.of(bookDto));
    }

    @Test
    void getBookByIsbn_whenGoogleApiEntry_returnBook() {
        var googleBookItem = defaultGoogleBookItem();

        var book = defaultBookEntity();
        var bookDto = BookResponse.of(book);

        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.empty());
        when(googleBooksProperties.apiKey()).thenReturn("test-api-key");
        when(restClient.get()
            .uri(any(Function.class))
            .retrieve()
            .body(GoogleBooksSearchResponse.class))
            .thenReturn(new GoogleBooksSearchResponse(List.of(googleBookItem)));

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEqualTo(Optional.of(bookDto));
    }

    @Test
    void createBook_whenValidRequest_saveBook() {
        var bookRequest = defaulterBookRequest();
        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.empty());
        when(bookRepository.save(any(BookEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var result = bookService.createBook(bookRequest);

        assertThat(result).isEqualTo(BookResponse.of(BookEntity.of(bookRequest)));

        var captor = ArgumentCaptor.forClass(BookEntity.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue())
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(BookEntity.of(bookRequest));
    }

    @Test
    void createBook_whenIsbnAlreadyExists_returnsExistingBookWithoutSaving() {
        var bookRequest = defaulterBookRequest();
        var existingBook = defaultBookEntity();
        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.of(existingBook));

        var result = bookService.createBook(bookRequest);

        assertThat(result).isEqualTo(BookResponse.of(existingBook));
        verify(bookRepository, never()).save(any(BookEntity.class));
    }
}
