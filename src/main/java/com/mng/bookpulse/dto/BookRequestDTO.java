package com.mng.bookpulse.dto;

import lombok.Data;

@Data
public class BookRequestDTO {
    private String name;
    private String description;
    private String type;
    private String author;
}
