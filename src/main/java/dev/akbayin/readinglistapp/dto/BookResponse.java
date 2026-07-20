package dev.akbayin.readinglistapp.dto;


import dev.akbayin.readinglistapp.entity.BookEntity;

import java.util.List;

public record BookResponse(
    String title,
    List<String> authors,
    String publisher,
    String publishedDate,
    String description,
    String isbn13,
    String imageLink
) {

    public static BookResponse of(BookEntity book) {
        return new BookResponse(
            book.getTitle(),
            book.getAuthors(),
            book.getPublisher(),
            book.getPublishedDate(),
            book.getDescription(),
            book.getIsbn13(),
            book.getImageLink()
        );
    }
}
