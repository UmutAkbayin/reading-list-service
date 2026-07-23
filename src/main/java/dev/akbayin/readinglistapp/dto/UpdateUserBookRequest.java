package dev.akbayin.readinglistapp.dto;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateUserBookRequest(
    @NotNull ReadingStatus readingStatus,
    @Min(1) @Max(5) Integer rating
) {}