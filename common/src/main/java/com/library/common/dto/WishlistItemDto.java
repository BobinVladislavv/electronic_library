package com.library.common.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class WishlistItemDto {

    private Long id;
    private LocalDateTime addedAt;

    // Данные издания (то, что клиент видит как "книгу")
    private Long editionId;
    private String editionTitle;
    private String publisher;
    private Integer publishYear;
    private String fileFormat;
    private String coverPath;

    // Произведение/автор/жанр — для карточки
    private String authorFullName;
    private String genreName;
    private String description;
}