package dev.akbayin.readinglistapp.controller;

import dev.akbayin.readinglistapp.config.GoogleBooksProperties;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final RestClient openLibraryRestClient;
    private final GoogleBooksProperties googleBooksProperties;

    public BookService(RestClient openLibraryRestClient, GoogleBooksProperties googleBooksProperties) {
        this.openLibraryRestClient = openLibraryRestClient;
        this.googleBooksProperties = googleBooksProperties;
    }

    public GoogleBooksSearchResponse searchBookByIsbn(String isbn) {
        log.info("Searching Google Books for ISBN: {}", isbn);
        var response = openLibraryRestClient.get()
            .uri(uriBuilder -> uriBuilder
                .path("/books/v1/volumes")
                .queryParam("q", "isbn:" + isbn)
                .queryParam("key", googleBooksProperties.apiKey())
                .build())
            .retrieve()
            .body(GoogleBooksSearchResponse.class);
        log.info("Found {} result(s) for ISBN: {}", response != null && response.items() != null ?
            response.items().size() : 0, isbn);
        return response;
    }
}
