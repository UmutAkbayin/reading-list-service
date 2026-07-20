package dev.akbayin.readinglistapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record BookRequest(
    @NotBlank String title,
    List<String> authors,
    String publisher,
    String publishedDate,
    String description,
    @NotBlank @Pattern(regexp = "\\d{13}") String isbn13,
    String imageLink
) {}
