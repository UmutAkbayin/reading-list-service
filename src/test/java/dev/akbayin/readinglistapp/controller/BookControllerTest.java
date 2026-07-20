package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.servlet.support.WebContentGenerator;

import java.util.List;

import static org.mockito.Mockito.when;

@WebMvcTest(BookController.class)
@AutoConfigureRestTestClient
class BookControllerTest {

    @Autowired
    RestTestClient restTestClient;

    @MockitoBean
    BookService bookService;
    @Autowired
    private WebContentGenerator webContentGenerator;

    @Test
    @WithMockUser(username = "user", password = "password")
    void getAll_shouldReturnStatus2000() {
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
}
