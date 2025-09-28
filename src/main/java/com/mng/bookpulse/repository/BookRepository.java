package com.mng.bookpulse.repository;

import com.mng.bookpulse.repository.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByNameAndAuthor(String name, String author);

    /**
     * Incrémente le total des likes et met à jour le rang d'un livre en une seule opération atomique.
     * La logique de ranking est gérée directement dans la requête pour plus d'efficacité.
     *
     * @param bookId L'ID du livre à mettre à jour.
     */
    @Modifying // Indique que cette requête modifie des données
    @Query("UPDATE Book b SET b.totalLikes = b.totalLikes + 1, " +
            "b.rank = CASE " +
            "  WHEN (b.totalLikes + 1) >= 100000 THEN com.mng.bookpulse.dto.Rank.GOLD " +
            "  WHEN (b.totalLikes + 1) >= 10000 THEN com.mng.bookpulse.dto.Rank.SILVER " +
            "  ELSE com.mng.bookpulse.dto.Rank.BRONZE " +
            "END " +
            "WHERE b.id = :bookId")
    void incrementLikesAndUpdateRank(@Param("bookId") Long bookId);
}
