package com.library.elibrary.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "work")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Work {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 300)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "genre_id")
    private Genre genre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private Author author;

    @Column(name = "written_year")
    private Integer writtenYear;

    @Column(columnDefinition = "TEXT")
    private String description;
}