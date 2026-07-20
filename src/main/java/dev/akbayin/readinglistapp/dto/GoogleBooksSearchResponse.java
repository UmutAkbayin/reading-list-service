package dev.akbayin.readinglistapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GoogleBooksSearchResponse(
    @JsonProperty("items") List<GoogleBookItem> items
) {

    public GoogleBooksSearchResponse {
        items = items == null ? List.of() : items;
    }

    public record GoogleBookItem(
        VolumeInfo volumeInfo
    ) {

        public record VolumeInfo(
            String title,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            List<IndustryIdentifier> industryIdentifiers,
            ImageLinks imageLinks) {

            public record IndustryIdentifier(

                String type,
                String identifier
            ) { }

            public record ImageLinks(String thumbnail) { }
        }
    }
}
