package dev.akbayin.readinglistapp.dto;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.UserBook;

public record UserBookResponse(
    BookResponse book,
    ReadingStatus readingStatus,
    Integer rating
) {
    public static UserBookResponse of(UserBook userBook) {
        return new UserBookResponse(
            BookResponse.of(userBook.getBook()),
            userBook.getStatus(),
            userBook.getRating()
        );
    }
}
