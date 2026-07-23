package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.UpdateUserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.entity.UserBook;
import dev.akbayin.readinglistapp.repository.UserBookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@ActiveProfiles("test")
@Import(UserBookService.class)
class UserBookServiceSliceTest {

    @Autowired
    TestEntityManager entityManager;

    @Autowired
    UserBookRepository userBookRepository;

    @Autowired
    UserBookService userBookService;

    @Test
    void removeBook_deletesOnlyMatchingEntry() {
        User user = persistUser("alice");
        BookEntity keep = persistBook("9780132350884");
        BookEntity remove = persistBook("9780000000002");
        entityManager.persist(userBook(user, keep));
        entityManager.persist(userBook(user, remove));
        entityManager.flush();

        userBookService.removeBook("alice", "9780000000002");
        entityManager.flush();
        entityManager.clear();

        List<UserBook> remaining = userBookRepository.findByUserUsername("alice");
        assertThat(remaining).hasSize(1);
        assertThat(remaining.getFirst().getBook().getIsbn13()).isEqualTo("9780132350884");
    }

    @Test
    void removeBook_leavesOtherUsersEntriesUntouched() {
        User alice = persistUser("alice");
        User bob = persistUser("bob");
        BookEntity book = persistBook("9780132350884");
        entityManager.persist(userBook(alice, book));
        entityManager.persist(userBook(bob, book));
        entityManager.flush();

        userBookService.removeBook("alice", "9780132350884");
        entityManager.flush();
        entityManager.clear();

        assertThat(userBookRepository.findByUserUsername("alice")).isEmpty();
        assertThat(userBookRepository.findByUserUsername("bob")).hasSize(1);
    }

    @Test
    void addBook_whenAlreadyInList_throwsConflict() {
        User alice = persistUser("alice");
        BookEntity book = persistBook("9780132350884");
        entityManager.persist(userBook(alice, book));
        entityManager.flush();

        var request = new UserBookRequest("9780132350884", ReadingStatus.WANT_TO_READ, 3);

        assertThatThrownBy(() -> userBookService.addBook("alice", request))
            .isInstanceOf(ResponseStatusException.class)
            .hasFieldOrPropertyWithValue("statusCode", HttpStatus.CONFLICT);
    }

    @Test
    void clearList_deletesAllEntriesForUserOnly() {
        User alice = persistUser("alice");
        User bob = persistUser("bob");
        BookEntity book = persistBook("9780132350884");
        entityManager.persist(userBook(alice, book));
        entityManager.persist(userBook(bob, book));
        entityManager.flush();

        userBookService.clearList("alice");
        entityManager.flush();
        entityManager.clear();

        assertThat(userBookRepository.findByUserUsername("alice")).isEmpty();
        assertThat(userBookRepository.findByUserUsername("bob")).hasSize(1);
    }

    @Test
    void updateBook_whenBookInList_updatesOnlyThatEntry() {
        User alice = persistUser("alice");
        BookEntity book = persistBook("9780132350884");
        BookEntity otherBook = persistBook("9780000000002");
        entityManager.persist(userBook(alice, book));
        entityManager.persist(userBook(alice, otherBook));
        entityManager.flush();

        userBookService.updateBook("alice", "9780132350884", new UpdateUserBookRequest(ReadingStatus.READ, 5));
        entityManager.flush();
        entityManager.clear();

        List<UserBook> alicesBooks = userBookRepository.findByUserUsername("alice");
        var updated = alicesBooks.stream().filter(ub -> ub.getBook().getIsbn13().equals("9780132350884")).findFirst().orElseThrow();
        var untouched = alicesBooks.stream().filter(ub -> ub.getBook().getIsbn13().equals("9780000000002")).findFirst().orElseThrow();

        assertThat(updated.getStatus()).isEqualTo(ReadingStatus.READ);
        assertThat(updated.getRating()).isEqualTo(5);
        assertThat(untouched.getStatus()).isEqualTo(ReadingStatus.WANT_TO_READ);
        assertThat(untouched.getRating()).isEqualTo(3);
    }

    @Test
    void updateBook_whenBookNotInList_throwsNotFound() {
        persistUser("alice");

        var request = new UpdateUserBookRequest(ReadingStatus.READ, 5);

        assertThatThrownBy(() -> userBookService.updateBook("alice", "9780132350884", request))
            .isInstanceOf(ResponseStatusException.class)
            .hasFieldOrPropertyWithValue("statusCode", HttpStatus.NOT_FOUND);
    }

    @Test
    void updateBook_doesNotAffectOtherUsersEntryForSameBook() {
        User alice = persistUser("alice");
        User bob = persistUser("bob");
        BookEntity book = persistBook("9780132350884");
        entityManager.persist(userBook(alice, book));
        entityManager.persist(userBook(bob, book));
        entityManager.flush();

        userBookService.updateBook("alice", "9780132350884", new UpdateUserBookRequest(ReadingStatus.READ, 5));
        entityManager.flush();
        entityManager.clear();

        var bobsBook = userBookRepository.findByUserUsername("bob").getFirst();
        assertThat(bobsBook.getStatus()).isEqualTo(ReadingStatus.WANT_TO_READ);
        assertThat(bobsBook.getRating()).isEqualTo(3);
    }

    private User persistUser(String username) {
        User user = User.builder().username(username).password("secret").build();
        entityManager.persist(user);
        return user;
    }

    private BookEntity persistBook(String isbn13) {
        BookEntity book = BookEntity.builder()
            .title("Clean Code")
            .authors(List.of("Robert C. Martin"))
            .isbn13(isbn13)
            .build();
        entityManager.persist(book);
        return book;
    }

    private UserBook userBook(User user, BookEntity book) {
        return UserBook.builder()
            .user(user)
            .book(book)
            .status(ReadingStatus.WANT_TO_READ)
            .rating(3)
            .build();
    }
}