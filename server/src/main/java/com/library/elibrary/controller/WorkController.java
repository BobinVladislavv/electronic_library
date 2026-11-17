package com.library.elibrary.controller;

import com.library.common.dto.WorkDto;
import com.library.elibrary.service.WorkService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/works")
@RequiredArgsConstructor
public class WorkController {

    private final WorkService workService;

    @GetMapping
    public List<WorkDto> getAll(@RequestParam(required = false) String title) {
        if (title != null && !title.isBlank()) {
            return workService.searchByTitle(title);
        }
        return workService.findAll();
    }

    @GetMapping("/{id}")
    public WorkDto getById(@PathVariable Long id) {
        return workService.findById(id);
    }
}