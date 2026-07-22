package dev.akbayin.readinglistapp.repository;

import dev.akbayin.readinglistapp.entity.BookEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<BookEntity, Long> {
    Optional<BookEntity> findByIsbn13(String isbn13);

    void deleteByIsbn13(String isbn);
}
