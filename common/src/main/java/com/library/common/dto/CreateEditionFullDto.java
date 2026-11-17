package com.library.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class CreateEditionFullDto {

    // ===== Автор =====
    @NotBlank
    @Size(max = 100)
    private String authorLastName;

    @NotBlank
    @Size(max = 100)
    private String authorFirstName;

    @Size(max = 100)
    private String authorMiddleName;

    private Integer authorBirthYear;

    // ===== Произведение =====
    @NotBlank
    @Size(max = 300)
    private String workTitle;

    private Long genreId;          // может быть null

    @Size(max = 100)
    private String genreName;      // если указано — создать/найти жанр

    private Integer writtenYear;

    @Size(max = 5000)
    private String description;

    // ===== Издание =====
    @NotBlank
    @Size(max = 300)
    private String editionTitle;

    @Size(max = 200)
    private String publisher;

    private Integer publishYear;

    @Size(max = 20)
    private String isbn;

    private Integer pages;
}