package com.library.elibrary.controller;

import com.library.common.dto.AuthorDto;
import com.library.elibrary.service.AuthorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/authors")
@RequiredArgsConstructor
public class AuthorController {

    private final AuthorService authorService;

    @GetMapping
    public List<AuthorDto> getAll(@RequestParam(required = false) String query) {
        if (query != null && !query.isBlank()) {
            return authorService.searchByLastName(query);
        }
        return authorService.findAll();
    }

    @GetMapping("/{id}")
    public AuthorDto getById(@PathVariable Long id) {
        return authorService.findById(id);
    }
}