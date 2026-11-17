package com.library.common.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RatingDto {
    private Long id;
    private Long editionId;
    private String editionTitle;
    private Long userId;
    private String userLogin;
    private String userFullName;
    private Short score;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}