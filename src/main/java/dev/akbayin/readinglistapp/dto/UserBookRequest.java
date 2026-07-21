package dev.akbayin.readinglistapp.dto;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record UserBookRequest(
    @NotBlank @Pattern(regexp = "\\d{13}") String isbn13,
    @NotNull ReadingStatus readingStatus,
    @Min(1) @Max(5) Integer rating
) {}
