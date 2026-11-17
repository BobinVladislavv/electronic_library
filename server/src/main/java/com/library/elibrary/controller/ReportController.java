package com.library.elibrary.controller;

import com.library.common.dto.LibraryStatsDto;
import com.library.common.dto.PopularBookDto;
import com.library.elibrary.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Отчёты", description = "Отчёты по популярности книг и статистика библиотеки")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/popular/by-rating")
    @Operation(summary = "Топ книг по средней оценке")
    public List<PopularBookDto> topByRating(
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(defaultValue = "1") long minRatings) {
        return reportService.topByRating(limit, minRatings);
    }

    @GetMapping("/popular/by-rating-count")
    @Operation(summary = "Топ книг по количеству оценок")
    public List<PopularBookDto> topByRatingCount(
            @RequestParam(defaultValue = "10") int limit) {
        return reportService.topByRatingCount(limit);
    }

    @GetMapping("/popular/by-wishlist")
    @Operation(summary = "Топ книг по добавлениям в список желаемого")
    public List<PopularBookDto> topByWishlist(
            @RequestParam(defaultValue = "10") int limit) {
        return reportService.topByWishlist(limit);
    }

    @GetMapping("/stats")
    @Operation(summary = "Сводная статистика библиотеки")
    public LibraryStatsDto getLibraryStats() {
        return reportService.getLibraryStats();
    }
}