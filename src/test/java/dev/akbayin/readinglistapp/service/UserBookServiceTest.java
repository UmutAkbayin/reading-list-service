package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.UpdateUserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookResponse;
import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.UserBook;
import dev.akbayin.readinglistapp.repository.BookRepository;
import dev.akbayin.readinglistapp.repository.UserBookRepository;
import dev.akbayin.readinglistapp.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static dev.akbayin.readinglistapp.testsupport.TestFixtures.ISBN;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.USERNAME;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultBookEntity;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultUser;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultUserBook;
import static dev.akbayin.readinglistapp.testsupport.TestFixtures.defaultUserBookRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserBookServiceTest {

    @Mock
    UserBookRepository userBookRepository;

    @Mock
    UserRepository userRepository;

    @Mock
    BookRepository bookRepository;

    @InjectMocks
    UserBookService userBookService;

    @Test
    void getBookList_withNoEntries_returnEmptyList() {
        when(userBookRepository.findByUserUsername(USERNAME)).thenReturn(List.of());

        var result = userBookService.getBookList(USERNAME);

        assertThat(result).isEmpty();
    }

    @Test
    void getBookList_withEntries_returnsUserBooks() {
        var userBook = defaultUserBook();

        when(userBookRepository.findByUserUsername(USERNAME)).thenReturn(List.of(userBook));

        var result = userBookService.getBookList(USERNAME);

        assertThat(result).hasSize(1);
        assertThat(result.getFirst()).isEqualTo(UserBookResponse.of(userBook));
    }

    @Test
    void addBook_whenValidRequest_saveUserBook() {
        var user = defaultUser();
        var userBook = defaultUserBook();
        var book = defaultBookEntity();
        var userBookRequest = defaultUserBookRequest();

        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(user));
        when(bookRepository.findByIsbn13(ISBN)).thenReturn(Optional.of(book));
        when(userBookRepository.save(any(UserBook.class))).thenReturn(userBook);

        var result = userBookService.addBook(USERNAME, userBookRequest);

        assertThat(result).isEqualTo(UserBookResponse.of(defaultUserBook()));

        var captor = ArgumentCaptor.forClass(UserBook.class);
        verify(userBookRepository).save(captor.capture());
        assertThat(captor.getValue())
            .usingRecursiveComparison()
            .ignoringFields("id")
            .isEqualTo(UserBook.of(user, defaultBookEntity(), userBookRequest));
    }

    @Test
    void updateBook_whenBookInList_updatesStatusAndRating() {
        var userBook = defaultUserBook();
        var request = new UpdateUserBookRequest(ReadingStatus.READ, 5);

        when(userBookRepository.findByUserUsernameAndBookIsbn13(USERNAME, ISBN)).thenReturn(Optional.of(userBook));

        userBookService.updateBook(USERNAME, ISBN, request);

        var captor = ArgumentCaptor.forClass(UserBook.class);
        verify(userBookRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ReadingStatus.READ);
        assertThat(captor.getValue().getRating()).isEqualTo(5);
    }

    @Test
    void updateBook_whenBookNotInList_throwsNotFound() {
        var request = new UpdateUserBookRequest(ReadingStatus.READ, 5);

        when(userBookRepository.findByUserUsernameAndBookIsbn13(USERNAME, ISBN)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userBookService.updateBook(USERNAME, ISBN, request))
            .isInstanceOf(ResponseStatusException.class)
            .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
    }
}