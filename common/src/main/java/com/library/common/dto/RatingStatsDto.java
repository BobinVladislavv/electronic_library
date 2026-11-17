package com.library.common.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RatingStatsDto {
    private Long editionId;
    private Double averageRating;
    private Long ratingCount;
    private Short myRating;
}