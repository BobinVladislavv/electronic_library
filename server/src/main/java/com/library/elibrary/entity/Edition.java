package com.library.elibrary.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Formula;

import java.time.LocalDateTime;

@Entity
@Table(name = "edition")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Edition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "work_id", nullable = false)
    private Work work;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(length = 200)
    private String publisher;

    @Column(name = "publish_year")
    private Integer publishYear;

    @Column(length = 20)
    private String isbn;

    private Integer pages;

    @Formula("(SELECT COALESCE(AVG(r.score), 0) FROM rating r WHERE r.edition_id = id)")
    private Double averageRating;

    @Formula("(SELECT COUNT(*) FROM rating r WHERE r.edition_id = id)")
    private Long ratingCount;
    // ===== Файлы электронного издания =====
    @Column(name = "file_path", length = 500)
    private String filePath;

    @Column(name = "file_format", length = 10)
    private String fileFormat;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "cover_path", length = 500)
    private String coverPath;

    @Column(name = "upload_date", nullable = false)
    private LocalDateTime uploadDate = LocalDateTime.now();
}