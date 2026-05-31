package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/isbn/{isbn}")
    public ResponseEntity<GoogleBooksSearchResponse> searchBookByIsbn(
            @PathVariable String isbn) {
        var result = bookService.searchBookByIsbn(isbn);
        return ResponseEntity.ok(result);
    }
}
