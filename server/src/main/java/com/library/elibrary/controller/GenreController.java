package com.library.elibrary.controller;

import com.library.common.dto.GenreDto;
import com.library.elibrary.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
@RequiredArgsConstructor
public class GenreController {

    private final GenreService genreService;

    @GetMapping
    public List<GenreDto> getAll() {
        return genreService.findAll();
    }

    @PostMapping
    public GenreDto create(@RequestParam String name) {
        return genreService.create(name);
    }
}