package dev.akbayin.readinglistapp.service;

import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.entity.UserBook;
import dev.akbayin.readinglistapp.repository.BookRepository;
import dev.akbayin.readinglistapp.repository.UserBooksRepository;
import dev.akbayin.readinglistapp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserBooksService {

    private final UserRepository userRepository;
    private final UserBooksRepository userBooksRepository;
    private final BookRepository bookRepository;

    public void addBook(String username, UserBookRequest request) {
        User user = userRepository.findByUsername(username).orElseThrow();
        BookEntity book = bookRepository.findByIsbn13(request.isbn13()).orElseThrow();
        UserBook userBook = UserBook.builder()
            .book(book)
            .user(user)
            .status(request.readingStatus())
            .rating(request.rating())
            .build();
        userBooksRepository.save(userBook);
    }
}
