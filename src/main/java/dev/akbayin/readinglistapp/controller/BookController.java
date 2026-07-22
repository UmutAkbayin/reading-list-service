package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.BookRequest;
import dev.akbayin.readinglistapp.dto.BookResponse;
import dev.akbayin.readinglistapp.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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

    @Operation(summary = "List all books in the catalog")
    @SecurityRequirements
    @GetMapping
    public ResponseEntity<List<BookResponse>> getBooks() {
        var books = bookService.getBooks();
        return ResponseEntity.ok(books);
    }

    @Operation(
        summary = "Get a book by ISBN",
        description = "Looks up the book in the local catalog first. If not found there and a Google Books "
            + "API key is configured, falls back to the Google Books API and caches the result for future "
            + "lookups. If no API key is configured, the external lookup is skipped and a plain not-found "
            + "result is returned."
    )
    @ApiResponse(responseCode = "404", description = "Book not found in the local catalog or Google Books")
    @SecurityRequirements
    @GetMapping("/{isbn}")
    public ResponseEntity<BookResponse> getBookByIsbn(
        @PathVariable @Pattern(regexp = "\\d{13}", message = "ISBN must be exactly 13 digits") String isbn) {
        return bookService.getBookByIsbn(isbn)
            .map(ResponseEntity::ok)
            .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(
        summary = "Add a new book to the catalog",
        description = "Requires the ADMIN role."
    )
    @ApiResponse(responseCode = "403", description = "Caller does not have the ADMIN role")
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

    @Operation(
        summary = "Delete a book from the catalog",
        description = "Requires the ADMIN role. Deleting a book also removes it from every user's reading list."
    )
    @ApiResponse(responseCode = "403", description = "Caller does not have the ADMIN role")
    @DeleteMapping("{isbn}")
    public ResponseEntity<Void> deleteBook(Authentication auth,  @PathVariable String isbn) {
        bookService.deleteBook(auth.getName(), isbn);
        return ResponseEntity.noContent().build();
    }
}
