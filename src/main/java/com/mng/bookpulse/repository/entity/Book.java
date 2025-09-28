package com.mng.bookpulse.repository.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "book")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 50)
    private String type;

    @Column(name = "total_likes", nullable = false)
    private Long totalLikes = 0L;

    @Column(nullable = false)
    private Integer rank = 0;

    @Column(nullable = false)
    private String author;

    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<BookPlatformLikes> platformLikes = new HashSet<>();

    public void addPlatformLike(BookPlatformLikes platformLike) {
        this.platformLikes.add(platformLike);
        platformLike.setBook(this);
    }

    public void removePlatformLike(BookPlatformLikes platformLike) {
        this.platformLikes.remove(platformLike);
        platformLike.setBook(null);
    }
}
