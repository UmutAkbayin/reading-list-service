package dev.akbayin.readinglistapp.dto;

import dev.akbayin.readinglistapp.entity.ReadingStatus;

public record UserBookRequest (
    String isbn13,
    ReadingStatus readingStatus,
    Integer rating
) {
}
