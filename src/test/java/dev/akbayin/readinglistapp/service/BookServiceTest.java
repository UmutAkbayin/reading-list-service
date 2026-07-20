package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.BookRequest;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    private final static String ISBN = "9780132350884";

    @Mock
    BookRepository bookRepository;

    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    RestClient openLibraryRestClient;

    @InjectMocks
    BookService bookService;

    private static BookEntity defaultBookEntity() {
        return BookEntity.builder()
            .id(1L)
            .title("Clean Code")
            .authors(List.of("Robert C. Martin"))
            .publisher("Pearson")
            .publishedDate("2008-08-01")
            .description("A handbook of agile software craftsmanship")
            .isbn13(ISBN)
            .imageLink("https://example.com/cover.jpg")
            .build();
    }

    @Test
    void getBooks_withNoBooks_shouldReturnEmptyListByIsbn() {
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
        when(openLibraryRestClient.get()
            .uri(any(Function.class))
            .retrieve()
            .body(GoogleBooksSearchResponse.class))
            .thenReturn(new GoogleBooksSearchResponse(List.of()));

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEmpty();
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
        var industryIdentifier = new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo.IndustryIdentifier(
            "ISBN_13",
            ISBN
        );
        var volumeInfo = new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo(
            "Clean Code",
            List.of("Robert C. Martin"),
            "Pearson",
            "2008-08-01",
            "A handbook of agile software craftsmanship",
            List.of(industryIdentifier),
            new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo.ImageLinks("https://example.com/cover.jpg")
        );
        var googleBookItem = new GoogleBooksSearchResponse.GoogleBookItem(volumeInfo);

        var book = defaultBookEntity();
        var bookDto = BookResponse.of(book);

        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.empty());
        when(openLibraryRestClient.get()
            .uri(any(Function.class))
            .retrieve()
            .body(GoogleBooksSearchResponse.class))
            .thenReturn(new GoogleBooksSearchResponse(List.of(googleBookItem)));

        var result = bookService.getBookByIsbn(ISBN);

        assertThat(result).isEqualTo(Optional.of(bookDto));
    }

    @Test
    void createBook_whenValidRequest_saveBook() {
        var bookRequest = new BookRequest(
            "Clean Code",
            List.of("Robert C. Martin"),
            "Pearson",
            "2008-08-01",
            "A handbook of agile software craftsmanship",
            ISBN,
            "https://example.com/cover.jpg"
        );
        var result = bookService.createBook(bookRequest);

        assertThat(result).isEqualTo(BookResponse.of(BookEntity.of(bookRequest)));

        var captor = ArgumentCaptor.forClass(BookEntity.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue())
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(BookEntity.of(bookRequest));
    }
}
