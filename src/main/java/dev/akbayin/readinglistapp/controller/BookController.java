package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.BookDto;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import dev.akbayin.readinglistapp.service.BookService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<BookDto> searchBookByIsbn(
            @PathVariable String isbn) {
        var result = bookService.searchBookByIsbn13(isbn);
        return result.map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
