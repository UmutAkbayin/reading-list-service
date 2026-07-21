package dev.akbayin.readinglistapp.testsupport;

import dev.akbayin.readinglistapp.dto.BookRequest;
import dev.akbayin.readinglistapp.dto.GoogleBooksSearchResponse;
import dev.akbayin.readinglistapp.dto.UserBookRequest;
import dev.akbayin.readinglistapp.entity.BookEntity;
import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.User;
import dev.akbayin.readinglistapp.entity.UserBook;
import org.jspecify.annotations.NonNull;

import java.util.List;

public final class TestFixtures {

    public static final String ISBN = "9780132350884";
    public static final String USERNAME = "DummyUser";

    private TestFixtures() {}

    public static BookEntity defaultBookEntity() {
        return BookEntity.builder()
            .id(1L)
            .title("Clean Code")
            .authors(List.of("Robert C. Martin"))
            .publisher("Pearson")
            .publishedDate("2008-08-01")
            .description("A handbook of agile software craftsmanship")
            .isbn13(ISBN)
            .imageLink("https://example.com/cover.jpg")
            .build();
    }

    public static BookRequest defaulterBookRequest() {
        return new BookRequest(
            "Clean Code",
            List.of("Robert C. Martin"),
            "Pearson",
            "2008-08-01",
            "A handbook of agile software craftsmanship",
            ISBN,
            "https://example.com/cover.jpg"
        );
    }

    public static GoogleBooksSearchResponse.@NonNull GoogleBookItem defaultGoogleBookItem() {
        var industryIdentifier = new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo.IndustryIdentifier(
            "ISBN_13",
            ISBN
        );
        var volumeInfo = new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo(
            "Clean Code",
            List.of("Robert C. Martin"),
            "Pearson",
            "2008-08-01",
            "A handbook of agile software craftsmanship",
            List.of(industryIdentifier),
            new GoogleBooksSearchResponse.GoogleBookItem.VolumeInfo.ImageLinks("https://example.com/cover.jpg")
        );
        var googleBookItem = new GoogleBooksSearchResponse.GoogleBookItem(volumeInfo);
        return googleBookItem;
    }

    public static User defaultUser() {
        return User.builder()
            .id(1L)
            .username("John")
            .password("johnny")
            .build();
    }

    public static UserBook defaultUserBook() {
        var bookEntity = defaultBookEntity();
        var user = defaultUser();
        return UserBook.builder()
            .user(user)
            .book(bookEntity)
            .status(ReadingStatus.WANT_TO_READ)
            .rating(3)
            .build();
    }

    public static UserBookRequest defaultUserBookRequest() {
        return new UserBookRequest(
            ISBN,
            ReadingStatus.WANT_TO_READ,
            3
        );
    }
}
