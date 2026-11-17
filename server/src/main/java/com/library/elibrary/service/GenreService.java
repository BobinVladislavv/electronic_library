package com.library.elibrary.service;

import com.library.common.dto.GenreDto;
import com.library.elibrary.entity.Genre;
import com.library.elibrary.repository.GenreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GenreService {

    private final GenreRepository genreRepository;

    public List<GenreDto> findAll() {
        return genreRepository.findAll().stream()
                .map(g -> new GenreDto(g.getId(), g.getName()))
                .toList();
    }

    public GenreDto create(String name) {
        Genre genre = new Genre();
        genre.setName(name);
        genre = genreRepository.save(genre);
        return new GenreDto(genre.getId(), genre.getName());
    }
    @Transactional
    public Genre findOrCreateByName(String name) {
        if (name == null || name.isBlank()) return null;
        return genreRepository.findByNameIgnoreCase(name)
                .orElseGet(() -> {
                    Genre g = new Genre();
                    g.setName(name.trim());
                    return genreRepository.save(g);
                });
    }

    @Transactional(readOnly = true)
    public Genre findById(Long id) {
        if (id == null) return null;
        return genreRepository.findById(id).orElse(null);
    }
}