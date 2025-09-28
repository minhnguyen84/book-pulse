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

        // Trouver le livre par son nom et son auteur
        Book book = bookRepository.findByNameAndAuthor(bookName, authorName)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Book not found for name: '" + bookName + "' by author: '" + authorName + "'. " +
                                "Please add the book via the API before processing likes for it."));

        // Mettre à jour le total_likes du livre
        book.setTotalLikes(book.getTotalLikes() + 1);
        bookRepository.save(book);

        // Mettre à jour les likes par plateforme
        BookPlatformLikes platformLikes = bookPlatformLikesRepository
                .findByBookIdAndPlatformName(book.getId(), platformName) // Utilise l'ID du livre trouvé
                .orElseGet(() -> {
                    // Si aucune entrée n'existe pour cette plateforme pour ce livre, en créer une nouvelle
                    BookPlatformLikes newPlatformLikes = new BookPlatformLikes();
                    newPlatformLikes.setBook(book);
                    newPlatformLikes.setPlatformName(platformName);
                    newPlatformLikes.setLikesCount(0L); // Initialiser à 0 avant d'incrémenter
                    return newPlatformLikes;
                });

        platformLikes.setLikesCount(platformLikes.getLikesCount() + 1);
        bookPlatformLikesRepository.save(platformLikes);

        log.debug("Updated likes for book: '{}' by '{}' on platform: {}. New total: {}, platform likes: {}",
                bookName, authorName, platformName, book.getTotalLikes(), platformLikes.getLikesCount());
    }
}