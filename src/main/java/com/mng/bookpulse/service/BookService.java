package com.mng.bookpulse.service;

import com.mng.bookpulse.dto.BookPlatformLikesDTO;
import com.mng.bookpulse.dto.BookRequestDTO;
import com.mng.bookpulse.dto.BookResponseDTO;
import com.mng.bookpulse.repository.BookPlatformLikesRepository;
import com.mng.bookpulse.repository.BookRepository;
import com.mng.bookpulse.repository.entity.Book;
import com.mng.bookpulse.repository.entity.BookPlatformLikes;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookService {

    private final BookRepository bookRepository;
    private final BookPlatformLikesRepository bookPlatformLikesRepository;

    @Transactional
    public BookResponseDTO addBook(BookRequestDTO bookRequestDTO) {
        // Vérifier si le livre existe déjà par nom et auteur
        Optional<Book> existingBook = bookRepository.findByNameAndAuthor(bookRequestDTO.getName(), bookRequestDTO.getAuthor());
        if (existingBook.isPresent()) {
            // Vous pouvez choisir de lancer une exception, de mettre à jour, ou de retourner l'existant.
            // Pour l'instant, on lance une exception pour éviter les doublons.
            throw new IllegalArgumentException("Book with name '" + bookRequestDTO.getName() + "' by author '" + bookRequestDTO.getAuthor() + "' already exists.");
        }

        Book book = new Book();
        book.setName(bookRequestDTO.getName());
        book.setDescription(bookRequestDTO.getDescription());
        book.setType(bookRequestDTO.getType());
        book.setAuthor(bookRequestDTO.getAuthor());
        // totalLikes et rank sont initialisés à 0 par défaut dans l'entité

        Book savedBook = bookRepository.save(book);
        log.info("Book added: {}", savedBook.getName());
        return mapToBookResponseDTO(savedBook);
    }

    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Book not found with id: " + id));
        return mapToBookResponseDTO(book);
    }

    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(this::mapToBookResponseDTO)
                .collect(Collectors.toList());
    }

    // Méthode utilitaire pour mapper l'entité Book au DTO de réponse
    private BookResponseDTO mapToBookResponseDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setName(book.getName());
        dto.setDescription(book.getDescription());
        dto.setType(book.getType());
        dto.setTotalLikes(book.getTotalLikes());
        dto.setRank(book.getRank());
        dto.setAuthor(book.getAuthor());
        dto.setPlatformLikes(book.getPlatformLikes().stream()
                .map(this::mapToBookPlatformLikesDTO)
                .collect(Collectors.toList()));
        return dto;
    }

    private BookPlatformLikesDTO mapToBookPlatformLikesDTO(BookPlatformLikes platformLikes) {
        BookPlatformLikesDTO dto = new BookPlatformLikesDTO();
        dto.setPlatformName(platformLikes.getPlatformName());
        dto.setLikesCount(platformLikes.getLikesCount());
        return dto;
    }
}
