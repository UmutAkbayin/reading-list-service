package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.config.SecurityConfig;
import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.repository.UserRepository;
import dev.akbayin.readinglistapp.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.servlet.support.WebContentGenerator;

import java.util.List;
import java.util.Optional;

import static dev.akbayin.readinglistapp.testsupport.TestFixtures.ISBN;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultBookEntity;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaulterBookRequest;
import static org.mockito.Mockito.when;

@WebMvcTest(BookController.class)
@AutoConfigureRestTestClient
@Import(SecurityConfig.class)
class BookControllerTest {

    @Autowired
    RestTestClient restTestClient;

    @MockitoBean
    BookService bookService;
    @MockitoBean
    UserRepository userRepository;
    @MockitoBean
    JwtDecoder jwtDecoder;
    @Autowired
    private WebContentGenerator webContentGenerator;

    @Test
    @WithMockUser(username = "user", password = "password")
    void getBooks_shouldReturnStatus2000() {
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

        when(bookService.getBooks()).thenReturn(List.of(bookDto));

        restTestClient.get().uri("/api/books")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    @WithMockUser
    void createBook_whenNotAdmin_returnsForbidden() {
        restTestClient.post().uri("/api/books")
            .contentType(MediaType.APPLICATION_JSON)
            .body(defaulterBookRequest())
            .exchange()
            .expectStatus()
            .isForbidden();
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void createBook_whenAdmin_returnsCreated() {
        var bookResponse = BookResponse.of(defaultBookEntity());
        when(bookService.createBook(defaulterBookRequest())).thenReturn(bookResponse);

        restTestClient.post().uri("/api/books")
            .contentType(MediaType.APPLICATION_JSON)
            .body(defaulterBookRequest())
            .exchange()
            .expectStatus()
            .isCreated();
    }

    @Test
    void getBookByIsbn_whenFound_returnsOkAnonymously() {
        var bookResponse = BookResponse.of(defaultBookEntity());
        when(bookService.getBookByIsbn(ISBN)).thenReturn(Optional.of(bookResponse));

        restTestClient.get().uri("/api/books/{isbn}", ISBN)
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void getBookByIsbn_whenNotFound_returnsNotFoundAnonymously() {
        when(bookService.getBookByIsbn(ISBN)).thenReturn(Optional.empty());

        restTestClient.get().uri("/api/books/{isbn}", ISBN)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void getBookByIsbn_whenIsbnInvalid_returnsBadRequest() {
        restTestClient.get().uri("/api/books/{isbn}", "not-an-isbn")
            .exchange()
            .expectStatus()
            .isBadRequest();
    }
}
