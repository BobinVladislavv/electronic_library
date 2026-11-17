package com.library.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class EditionCreateDto {

    @NotNull
    private Long workId;

    @NotBlank
    @Size(max = 300)
    private String title;

    @Size(max = 200)
    private String publisher;

    private Integer publishYear;

    @Size(max = 20)
    private String isbn;

    private Integer pages;

    /** Путь к файлу на сервере (пока передаём строкой) */
    @Size(max = 500)
    private String filePath;

    @Size(max = 10)
    private String fileFormat;

    private Long fileSize;

    @Size(max = 500)
    private String coverPath;
}