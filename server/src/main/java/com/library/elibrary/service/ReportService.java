package com.library.elibrary.service;

import com.library.common.dto.LibraryStatsDto;
import com.library.common.dto.PopularBookDto;
import com.library.elibrary.entity.Edition;
import com.library.elibrary.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportService {

    private final EditionRepository editionRepository;
    private final WorkRepository workRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;
    private final UserRepository userRepository;
    private final RatingRepository ratingRepository;
    private final WishlistRepository wishlistRepository;

    /** Топ по средней оценке */
    public List<PopularBookDto> topByRating(int limit, long minRatings) {
        List<Object[]> rows = ratingRepository.topByAverageScore(minRatings);
        return buildFromAggregates(rows, limit, "rating");
    }

    /** Топ по количеству оценок */
    public List<PopularBookDto> topByRatingCount(int limit) {
        List<Object[]> rows = ratingRepository.topByRatingCount();
        return buildFromAggregates(rows, limit, "ratingCount");
    }

    /** Топ по добавлениям в wishlist */
    public List<PopularBookDto> topByWishlist(int limit) {
        List<Object[]> rows = wishlistRepository.topByWishlistCount();
        return buildFromAggregates(rows, limit, "wishlist");
    }

    /** Сводная статистика библиотеки */
    public LibraryStatsDto getLibraryStats() {
        long totalEditions = editionRepository.count();
        long totalWorks = workRepository.count();
        long totalAuthors = authorRepository.count();
        long totalGenres = genreRepository.count();
        long totalUsers = userRepository.count();
        long totalRatings = ratingRepository.count();
        long totalWishlist = wishlistRepository.count();

        // Общая средняя оценка
        Double globalAvg = ratingRepository.findAll().stream()
                .mapToInt(r -> r.getScore())
                .average()
                .orElse(0.0);

        return new LibraryStatsDto(
                totalEditions, totalWorks, totalAuthors, totalGenres,
                totalUsers, totalRatings, totalWishlist,
                Math.round(globalAvg * 10.0) / 10.0
        );
    }

    // ============================================================
    // Внутренний метод: собрать DTO из агрегатов
    // ============================================================
    private List<PopularBookDto> buildFromAggregates(List<Object[]> rows,
                                                     int limit,
                                                     String metric) {
        if (rows.isEmpty()) return Collections.emptyList();

        // Собираем id изданий (первые limit штук)
        List<Long> editionIds = rows.stream()
                .limit(limit)
                .map(r -> ((Number) r[0]).longValue())
                .toList();

        // Подгружаем издания одним запросом
        Map<Long, Edition> editions = editionRepository.findAllById(editionIds).stream()
                .collect(Collectors.toMap(Edition::getId, e -> e));

        List<PopularBookDto> result = new ArrayList<>();
        for (Object[] row : rows) {
            if (result.size() >= limit) break;

            Long editionId = ((Number) row[0]).longValue();
            Edition e = editions.get(editionId);
            if (e == null) continue;

            PopularBookDto dto = toPopularDto(e);

            switch (metric) {
                case "rating" -> {
                    dto.setAverageRating(((Number) row[1]).doubleValue());
                    dto.setMetricValue(((Number) row[1]).doubleValue());
                }
                case "ratingCount" -> {
                    dto.setRatingCount(((Number) row[1]).longValue());
                    dto.setMetricValue(((Number) row[1]).doubleValue());
                }
                case "wishlist" -> {
                    dto.setWishlistCount(((Number) row[1]).longValue());
                    dto.setMetricValue(((Number) row[1]).doubleValue());
                }
            }

            result.add(dto);
        }
        return result;
    }

    private PopularBookDto toPopularDto(Edition e) {
        PopularBookDto dto = new PopularBookDto();
        dto.setEditionId(e.getId());
        dto.setEditionTitle(e.getTitle());
        dto.setPublishYear(e.getPublishYear());
        dto.setCoverPath(e.getCoverPath());

        if (e.getWork() != null) {
            if (e.getWork().getAuthor() != null) {
                var a = e.getWork().getAuthor();
                StringBuilder sb = new StringBuilder(a.getLastName());
                if (a.getFirstName() != null) sb.append(" ").append(a.getFirstName());
                dto.setAuthorFullName(sb.toString());
            }
            if (e.getWork().getGenre() != null) {
                dto.setGenreName(e.getWork().getGenre().getName());
            }
        }

        // Заполняем среднюю оценку и количество, если не задано
        if (dto.getAverageRating() == null) {
            Double avg = ratingRepository.avgScoreByEdition(e.getId());
            dto.setAverageRating(avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0);
        }
        if (dto.getRatingCount() == null) {
            dto.setRatingCount(ratingRepository.countByEditionId(e.getId()));
        }
        if (dto.getWishlistCount() == null) {
            dto.setWishlistCount(wishlistRepository.countByEditionId(e.getId()));
        }
        return dto;
    }
}