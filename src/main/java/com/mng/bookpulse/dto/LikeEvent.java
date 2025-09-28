package com.mng.bookpulse.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class LikeEvent {
    private String bookName;
    private String authorName;
    private String platformName;
    private LocalDateTime timestamp;
}
