package com.mng.bookpulse.repository.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "book_platform_likes", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"book_id", "platform_name"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookPlatformLikes {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Column(name = "platform_name", length = 50, nullable = false)
    private String platformName;

    @Column(name = "likes_count", nullable = false)
    private Long likesCount = 0L;
}
