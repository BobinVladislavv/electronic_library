package com.library.elibrary.service;

import com.library.common.dto.RatingDto;
import com.library.common.dto.RatingRequest;
import com.library.common.dto.RatingStatsDto;
import com.library.elibrary.entity.Edition;
import com.library.elibrary.entity.Rating;
import com.library.elibrary.entity.User;
import com.library.elibrary.exception.BadRequestException;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.EditionRepository;
import com.library.elibrary.repository.RatingRepository;
import com.library.elibrary.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RatingService {

    private final RatingRepository ratingRepository;
    private final EditionRepository editionRepository;
    private final CurrentUserService currentUserService;

    /** Поставить или обновить оценку */
    @Transactional
    public RatingDto rate(Long editionId, RatingRequest req) {
        User user = currentUserService.getCurrentUser();
        Edition edition = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        Rating rating = ratingRepository.findByUserIdAndEditionId(user.getId(), editionId)
                .orElse(null);

        if (rating == null) {
            rating = new Rating();
            rating.setUser(user);
            rating.setEdition(edition);
            rating.setCreatedAt(LocalDateTime.now());
        } else {
            rating.setUpdatedAt(LocalDateTime.now());
        }

        rating.setScore(req.getScore());
        rating.setComment(req.getComment());

        rating = ratingRepository.save(rating);
        return toDto(rating);
    }

    /** Удалить свою оценку */
    @Transactional
    public void deleteMyRating(Long editionId) {
        User user = currentUserService.getCurrentUser();
        if (!ratingRepository.existsByUserIdAndEditionId(user.getId(), editionId)) {
            throw new BadRequestException("Оценки нет");
        }
        ratingRepository.deleteByUserIdAndEditionId(user.getId(), editionId);
    }

    /** Все оценки издания */
    public List<RatingDto> getByEdition(Long editionId) {
        return ratingRepository.findByEditionIdWithUser(editionId).stream()
                .map(this::toDto)
                .toList();
    }

    /** Средняя оценка + количество + моя оценка */
    public RatingStatsDto getStats(Long editionId) {
        Double avg = ratingRepository.avgScoreByEdition(editionId);
        long count = ratingRepository.countByEditionId(editionId);

        Short myRating = null;
        User user = currentUserService.getCurrentUserOrNull();
        if (user != null) {
            myRating = ratingRepository.findByUserIdAndEditionId(user.getId(), editionId)
                    .map(Rating::getScore)
                    .orElse(null);
        }

        return new RatingStatsDto(
                editionId,
                avg == null ? 0.0 : Math.round(avg * 10.0) / 10.0,   // округление до 1 знака
                count,
                myRating
        );
    }

    private RatingDto toDto(Rating r) {
        RatingDto dto = new RatingDto();
        dto.setId(r.getId());
        dto.setEditionId(r.getEdition().getId());
        dto.setEditionTitle(r.getEdition().getTitle());
        dto.setScore(r.getScore());
        dto.setComment(r.getComment());
        dto.setCreatedAt(r.getCreatedAt());
        dto.setUpdatedAt(r.getUpdatedAt());

        if (r.getUser() != null) {
            dto.setUserId(r.getUser().getId());
            dto.setUserLogin(r.getUser().getLogin());
            StringBuilder sb = new StringBuilder(r.getUser().getLastName());
            if (r.getUser().getFirstName() != null)
                sb.append(" ").append(r.getUser().getFirstName());
            dto.setUserFullName(sb.toString());
        }
        return dto;
    }
}