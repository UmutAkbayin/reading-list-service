package dev.akbayin.readinglistapp.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import dev.akbayin.readinglistapp.dto.BookRequest;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo;

import java.util.List;
import java.util.Optional;

@Builder(toBuilder = true)
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Table(name = "books", uniqueConstraints = @UniqueConstraint(columnNames = "isbn13"))
public class BookEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @ElementCollection
    @CollectionTable(name = "book_authors", joinColumns = @JoinColumn(name = "book_id"))
    @Column(name = "author")
    private List<String> authors;

    private String publisher;
    private String publishedDate;
    private String description;
    private String isbn13;
    private String imageLink;

    public static BookEntity of(BookRequest request) {
        return BookEntity.builder()
            .title(request.title())
            .authors(request.authors())
            .publisher(request.publisher())
            .publishedDate(request.publishedDate())
            .description(request.description())
            .isbn13(request.isbn13())
            .imageLink(request.imageLink())
            .build();
    }

    public static BookEntity of(VolumeInfo volumeInfo, String isbn13) {
        return BookEntity.builder()
            .title(volumeInfo.title())
            .authors(volumeInfo.authors())
            .publisher(volumeInfo.publisher())
            .publishedDate(volumeInfo.publishedDate())
            .description(volumeInfo.description())
            .isbn13(isbn13)
            .imageLink(Optional.ofNullable(volumeInfo.imageLinks())
                .map(VolumeInfo.ImageLinks::thumbnail)
                .orElse(null))
            .build();
    }
}
