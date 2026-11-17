package com.library.common.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class PopularBookDto {

    private Long editionId;
    private String editionTitle;
    private String authorFullName;
    private String genreName;
    private Integer publishYear;
    private String coverPath;

    /** Средняя оценка (для отчёта по рейтингу) */
    private Double averageRating;

    /** Количество оценок (для отчёта по популярности) */
    private Long ratingCount;

    /** Количество добавлений в wishlist */
    private Long wishlistCount;

    /** Значение метрики, по которой сортировали */
    private Double metricValue;
}