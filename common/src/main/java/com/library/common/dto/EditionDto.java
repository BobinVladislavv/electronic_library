package com.library.common.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class EditionDto {

    private Long id;
    private Long workId;
    private String workTitle;
    private String title;
    private String publisher;
    private Integer publishYear;
    private String isbn;
    private Integer pages;
    private String fileFormat;
    private Long fileSize;
    private String coverPath;
    private LocalDateTime uploadDate;

    // Автор/жанр/описание — для карточки
    private String authorFullName;
    private String genreName;
    private String description;

    // Рейтинг
    private Double averageRating;
    private Long ratingCount;
    private Short myRating;

    // Wishlist
    private Boolean inWishlist;

    private Boolean read;
}