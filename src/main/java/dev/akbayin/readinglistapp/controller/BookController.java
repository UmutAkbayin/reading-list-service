package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.BookDto;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.service.BookService;
import dev.akbayin.readinglistapp.service.UserBooksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDto> searchBookByIsbn(
            @PathVariable String isbn) {
        var result = bookService.searchBookByIsbn13(isbn);
        return result.map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
