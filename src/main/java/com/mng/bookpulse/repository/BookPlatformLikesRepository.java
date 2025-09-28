package com.mng.bookpulse.repository;

import com.mng.bookpulse.repository.entity.BookPlatformLikes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookPlatformLikesRepository extends JpaRepository<BookPlatformLikes, Long> {
    Optional<BookPlatformLikes> findByBookIdAndPlatformName(Long bookId, String platformName);
}
