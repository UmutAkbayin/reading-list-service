package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.config.SecurityConfig;
import dev.akbayin.readinglistapp.dto.UpdateUserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookResponse;
import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.repository.UserRepository;
import dev.akbayin.readinglistapp.service.UserBookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static dev.akbayin.readinglistapp.testsupport.TestFixtures.ISBN;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultUserBook;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultUserBookRequest;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@WebMvcTest(ReadingListController.class)
@AutoConfigureRestTestClient
@Import(SecurityConfig.class)
class ReadingListControllerTest {

    @Autowired
    RestTestClient restTestClient;

    @MockitoBean
    UserBookService userBookService;
    @MockitoBean
    UserRepository userRepository;
    @MockitoBean
    JwtDecoder jwtDecoder;

    @Test
    @WithMockUser(username = "user", password = "password")
    void getBookList_shouldReturnStatus200() {
        var userBook = defaultUserBook();
        var userBookDto = UserBookResponse.of(userBook);

        when(userBookService.getBookList("user")).thenReturn(List.of(userBookDto));

        restTestClient.get().uri("/api/reading-list")
            .exchange()
            .expectStatus()
            .isOk();
    }

    @Test
    void getBookList_whenUnauthenticated_returnsUnauthorized() {
        restTestClient.get().uri("/api/reading-list")
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }

    @Test
    @WithMockUser(username = "user")
    void addBook_whenAuthenticated_returnsCreated() {
        var request = defaultUserBookRequest();
        var response = UserBookResponse.of(defaultUserBook());

        when(userBookService.addBook("user", request)).thenReturn(response);

        restTestClient.post().uri("/api/reading-list")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isCreated();
    }

    @Test
    @WithMockUser(username = "user")
    void addBook_whenInvalidIsbn_returnsBadRequest() {
        var request = new UserBookRequest("not-an-isbn", ReadingStatus.WANT_TO_READ, 3);

        restTestClient.post().uri("/api/reading-list")
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest();
    }

    @Test
    void addBook_whenUnauthenticated_returnsUnauthorized() {
        restTestClient.post().uri("/api/reading-list")
            .contentType(MediaType.APPLICATION_JSON)
            .body(defaultUserBookRequest())
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }

    @Test
    @WithMockUser(username = "user")
    void updateBook_whenAuthenticated_returnsNoContent() {
        var request = new UpdateUserBookRequest(ReadingStatus.READ, 5);

        restTestClient.put().uri("/api/reading-list/{isbn}", ISBN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isNoContent();

        verify(userBookService).updateBook("user", ISBN, request);
    }

    @Test
    @WithMockUser(username = "user")
    void updateBook_whenInvalidRating_returnsBadRequest() {
        var request = new UpdateUserBookRequest(ReadingStatus.READ, 6);

        restTestClient.put().uri("/api/reading-list/{isbn}", ISBN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isBadRequest();
    }

    @Test
    @WithMockUser(username = "user")
    void updateBook_whenNotInList_returnsNotFound() {
        var request = new UpdateUserBookRequest(ReadingStatus.READ, 5);

        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found in reading list: " + ISBN))
            .when(userBookService).updateBook("user", ISBN, request);

        restTestClient.put().uri("/api/reading-list/{isbn}", ISBN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(request)
            .exchange()
            .expectStatus()
            .isNotFound();
    }

    @Test
    void updateBook_whenUnauthenticated_returnsUnauthorized() {
        restTestClient.put().uri("/api/reading-list/{isbn}", ISBN)
            .contentType(MediaType.APPLICATION_JSON)
            .body(new UpdateUserBookRequest(ReadingStatus.READ, 5))
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }

    @Test
    @WithMockUser(username = "user")
    void removeBook_whenAuthenticated_returnsNoContent() {
        restTestClient.delete().uri("/api/reading-list/{isbn}", ISBN)
            .exchange()
            .expectStatus()
            .isNoContent();

        verify(userBookService).removeBook("user", ISBN);
    }

    @Test
    void removeBook_whenUnauthenticated_returnsUnauthorized() {
        restTestClient.delete().uri("/api/reading-list/{isbn}", ISBN)
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }

    @Test
    @WithMockUser(username = "user")
    void clearList_whenAuthenticated_returnsNoContent() {
        restTestClient.delete().uri("/api/reading-list")
            .exchange()
            .expectStatus()
            .isNoContent();

        verify(userBookService).clearList("user");
    }

    @Test
    void clearList_whenUnauthenticated_returnsUnauthorized() {
        restTestClient.delete().uri("/api/reading-list")
            .exchange()
            .expectStatus()
            .isUnauthorized();
    }
}