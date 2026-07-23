package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.UpdateUserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookResponse;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.entity.UserBook;
import dev.akbayin.readinglistapp.repository.BookRepository;
import dev.akbayin.readinglistapp.repository.UserBookRepository;
import dev.akbayin.readinglistapp.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserBookService {

    private final UserRepository userRepository;
    private final UserBookRepository userBookRepository;
    private final BookRepository bookRepository;

    public List<UserBookResponse> getBookList(String username) {
        return userBookRepository.findByUserUsername(username)
            .stream().map(UserBookResponse::of)
            .toList();
    }

    @Transactional
    public UserBookResponse addBook(String username, UserBookRequest request) {
        User user = userRepository
            .findByUsername(username)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found: " + username));
        BookEntity book = bookRepository
            .findByIsbn13(request.isbn13())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found: " + request.isbn13()));
        UserBook userBook = UserBook.of(user, book, request);
        try {
            var created = userBookRepository.save(userBook);
            return UserBookResponse.of(created);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Book already in reading list: " + request.isbn13());
        }
    }

    @Transactional
    public void removeBook(String name, String isbn) {
        userBookRepository.deleteByUserUsernameAndBookIsbn13(name, isbn);
    }

    @Transactional
    public void clearList(String username) {
        userBookRepository.deleteByUserUsername(username);
    }

    @Transactional
    public void updateBook(String username, String isbn, UpdateUserBookRequest request) {
        var userBook = userBookRepository.findByUserUsernameAndBookIsbn13(username, isbn)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found in reading list: " + isbn));

        userBook.setRating(request.rating());
        userBook.setStatus(request.readingStatus());

        userBookRepository.save(userBook);
    }
}
