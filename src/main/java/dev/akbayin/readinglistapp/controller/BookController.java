package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.BookRequest;
import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.service.BookService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @SecurityRequirements
    @GetMapping
    public ResponseEntity<List<BookResponse>> getBooks() {
        var books = bookService.getBooks();
        return ResponseEntity.ok(books);
    }

    @SecurityRequirements
    @GetMapping("/{isbn}")
    public ResponseEntity<BookResponse> getBookByIsbn(
        @PathVariable @Pattern(regexp = "\\d{13}", message = "ISBN must be exactly 13 digits") String isbn) {
        return bookService.getBookByIsbn(isbn)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
        @Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.createBook(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{isbn}")
            .buildAndExpand(created.isbn13())
            .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @DeleteMapping("{isbn}")
    public ResponseEntity<Void> deleteBook(Authentication auth,  @PathVariable String isbn) {
        bookService.deleteBook(auth.getName(), isbn);
        return ResponseEntity.noContent().build();
    }
}
