package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.service.UserBooksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reading-list")
@RequiredArgsConstructor
public class ReadingListController {

    private final UserBooksService userBooksService;

    @PostMapping
    public ResponseEntity<Void> addBook(Authentication auth, @RequestBody UserBookRequest request) {
        userBooksService.addBook(auth.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
