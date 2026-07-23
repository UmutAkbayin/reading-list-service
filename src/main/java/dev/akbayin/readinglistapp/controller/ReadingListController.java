package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.UpdateUserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.dto.UserBookResponse;
import dev.akbayin.readinglistapp.service.UserBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/reading-list")
@RequiredArgsConstructor
public class ReadingListController {

    private final UserBookService userBookService;

    @Operation(summary = "Get the authenticated user's reading list")
    @GetMapping
    public ResponseEntity<List<UserBookResponse>> getBookList(Authentication auth) {
        var bookList = userBookService.getBookList(auth.getName());
        return ResponseEntity.ok(bookList);
    }

    @Operation(
        summary = "Add a book to the authenticated user's reading list",
        description = "The book must already exist in the catalog — add it via POST /api/books first if needed."
    )
    @ApiResponse(responseCode = "404", description = "Book not found in the catalog")
    @ApiResponse(responseCode = "409", description = "Book already in the user's reading list")
    @PostMapping
    public ResponseEntity<UserBookResponse> addBook(Authentication auth, @Valid @RequestBody UserBookRequest request) {
        UserBookResponse created = userBookService.addBook(auth.getName(), request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
            .path("/{isbn}")
            .buildAndExpand(created.book().isbn13())
            .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Update a book's reading status and rating in the authenticated user's reading list")
    @ApiResponse(responseCode = "404", description = "Book not found in the user's reading list")
    @PutMapping("{isbn}")
    public ResponseEntity<Void> updateBook(Authentication auth, @PathVariable String isbn, @Valid @RequestBody UpdateUserBookRequest request) {
        userBookService.updateBook(auth.getName(), isbn, request);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Remove a book from the authenticated user's reading list")
    @DeleteMapping("{isbn}")
    public ResponseEntity<Void> removeBook(Authentication auth, @PathVariable String isbn) {
        userBookService.removeBook(auth.getName(), isbn);
        return ResponseEntity.noContent().build();
    }

    @Operation(
        summary = "Clear the authenticated user's entire reading list",
        description = "Removes every book from the caller's own reading list. Does not affect other users."
    )
    @DeleteMapping
    public ResponseEntity<Void> clearList(Authentication auth) {
        userBookService.clearList(auth.getName());
        return ResponseEntity.noContent().build();
    }
}
