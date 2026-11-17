package com.library.common.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class LibraryStatsDto {
    private Long totalEditions;
    private Long totalWorks;
    private Long totalAuthors;
    private Long totalGenres;
    private Long totalUsers;
    private Long totalRatings;
    private Long totalWishlistItems;
    private Double globalAverageRating;
}