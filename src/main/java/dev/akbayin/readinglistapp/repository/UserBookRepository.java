package dev.akbayin.readinglistapp.repository;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    List<UserBook> findByUserId(Long userId);
    List<UserBook> findByUserIdAndStatus(Long userId, ReadingStatus status);
    List<UserBook> findByUserUsername(String username);
    void deleteByUserUsername(String username);
    void deleteByUserUsernameAndBookIsbn13(String name, String isbn);
}
