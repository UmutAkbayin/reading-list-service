package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    BookRepository bookRepository;

    @InjectMocks
    BookService bookService;

    @Test
    void getBooks_withNoBooks_shouldReturnEmptyListByIsbn() {
        when(bookRepository.findAll()).thenReturn(List.of());

        var books = bookService.getBooks();

        assertThat(books).isEmpty();
    }

    @Test
    void getBooks_withBookByIsbnEntries_returnsBooks() {
        var book = BookEntity.builder()
            .id(1L)
            .title("Clean Code")
            .authors(List.of("Robert C. Martin"))
            .publisher("Prentice Hall")
            .publishedDate("2008-08-01")
            .description("A handbook of agile software craftsmanship")
            .isbn13("9780132350884")
            .imageLink("https://example.com/cover.jpg")
            .build();
        var bookDto = BookResponse.of(book);

        when(bookRepository.findAll()).thenReturn(List.of(book));

        var books = bookService.getBooks();

        assertThat(books).hasSize(1);
        assertThat(books.getFirst()).isEqualTo(bookDto);
    }
}
