package com.library.elibrary.controller;

import com.library.common.dto.RatingDto;
import com.library.common.dto.RatingRequest;
import com.library.common.dto.RatingStatsDto;
import com.library.elibrary.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
@Tag(name = "Рейтинги", description = "Оценки изданий 1–5 звёзд с отзывами")
public class RatingController {

    private final RatingService ratingService;

    @PostMapping("/{editionId}")
    @Operation(summary = "Поставить или обновить оценку")
    public RatingDto rate(@PathVariable Long editionId,
                          @Valid @RequestBody RatingRequest req) {
        return ratingService.rate(editionId, req);
    }

    @DeleteMapping("/{editionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить свою оценку")
    public void deleteMyRating(@PathVariable Long editionId) {
        ratingService.deleteMyRating(editionId);
    }

    @GetMapping("/edition/{editionId}")
    @Operation(summary = "Все оценки издания")
    public List<RatingDto> getByEdition(@PathVariable Long editionId) {
        return ratingService.getByEdition(editionId);
    }

    @GetMapping("/edition/{editionId}/average")
    @Operation(summary = "Средняя оценка, количество и моя оценка")
    public RatingStatsDto getStats(@PathVariable Long editionId) {
        return ratingService.getStats(editionId);
    }
}