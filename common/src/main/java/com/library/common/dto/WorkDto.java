package com.library.common.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class WorkDto {
    private Long id;
    private String title;
    private Integer writtenYear;
    private String description;
    private Long authorId;
    private String authorFullName;
    private Long genreId;
    private String genreName;
}