package com.mng.bookpulse.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookResponseDTO {
    private Long id;
    private String name;
    private String description;
    private String type;
    private Long totalLikes;
    private Integer rank;
    private String author;
    private List<BookPlatformLikesDTO> platformLikes;
}
