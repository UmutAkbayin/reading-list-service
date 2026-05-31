package dev.akbayin.readinglistapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record GoogleBooksSearchResponse(
    @JsonProperty("items") List<GoogleBookItem> items
) {

    public record GoogleBookItem(
        VolumeInfo volumeInfo
    ) {

        public record VolumeInfo(
            String title,
            List<String> authors,
            String publisher,
            String publishedDate,
            String description,
            List<IndustryIdentifier> industryIdentifiers) {

            public record IndustryIdentifier(

                String type,
                String identifier
            ) { }
        }
    }
}
