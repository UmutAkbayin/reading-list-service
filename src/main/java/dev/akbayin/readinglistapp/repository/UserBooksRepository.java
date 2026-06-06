package dev.akbayin.readinglistapp.repository;

import dev.akbayin.readinglistapp.entity.ReadingStatus;
import dev.akbayin.readinglistapp.entity.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UserBooksRepository extends JpaRepository<UserBook, Long> {
    List<UserBook> findByUserId(Long userId);
    List<UserBook> findByUserIdAndStatus(Long bookId, ReadingStatus status);
}
