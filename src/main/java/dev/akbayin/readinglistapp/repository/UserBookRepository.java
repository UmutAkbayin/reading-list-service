package dev.akbayin.readinglistapp.repository;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    List<UserBook> findByUserId(Long userId);
    List<UserBook> findByUserIdAndStatus(Long userId, ReadingStatus status);
    List<UserBook> findByUserUsername(String username);
    Optional<UserBook> findByUserUsernameAndBookIsbn13(String name, String isbn);
    void deleteByUserUsername(String username);
    void deleteByUserUsernameAndBookIsbn13(String name, String isbn);
}
