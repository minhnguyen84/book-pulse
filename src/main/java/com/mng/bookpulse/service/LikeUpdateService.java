package com.mng.bookpulse.service;

import com.mng.bookpulse.dto.LikeEvent;
import com.mng.bookpulse.repository.BookPlatformLikesRepository;
import com.mng.bookpulse.repository.BookRepository;
import com.mng.bookpulse.repository.entity.Book;
import com.mng.bookpulse.repository.entity.BookPlatformLikes;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class LikeUpdateService {

    private final BookRepository bookRepository;
    private final BookPlatformLikesRepository bookPlatformLikesRepository;

    @Transactional
    public void processLikeEvent(LikeEvent likeEvent) {
        String bookName = likeEvent.getBookName();
        String authorName = likeEvent.getAuthorName();
        String platformName = likeEvent.getPlatformName();

        // 1. Trouver le livre pour obtenir son ID et valider son existence
        Book book = bookRepository.findByNameAndAuthor(bookName, authorName)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Book not found for name: '" + bookName + "' by author: '" + authorName + "'."));

        // 2. Appeler la méthode atomique pour mettre à jour les likes ET le rang
        bookRepository.incrementLikesAndUpdateRank(book.getId());

        // 3. Mettre à jour les likes par plateforme (logique inchangée)
        BookPlatformLikes platformLikes = bookPlatformLikesRepository
                .findByBookIdAndPlatformName(book.getId(), platformName)
                .orElseGet(() -> {
                    BookPlatformLikes newPlatformLikes = new BookPlatformLikes();
                    newPlatformLikes.setBook(book);
                    newPlatformLikes.setPlatformName(platformName);
                    return newPlatformLikes; // Le compteur sera incrémenté ci-dessous
                });

        platformLikes.setLikesCount(platformLikes.getLikesCount() + 1);
        bookPlatformLikesRepository.save(platformLikes);

        log.debug("Updated likes for book: '{}' by '{}' on platform: {}. New total: {}, platform likes: {}",
                bookName, authorName, platformName, book.getTotalLikes(), platformLikes.getLikesCount());
    }
}