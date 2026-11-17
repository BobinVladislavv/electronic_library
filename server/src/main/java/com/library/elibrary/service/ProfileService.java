package com.library.elibrary.service;

import com.library.common.dto.UpdateProfileDto;
import com.library.common.dto.UserProfileDto;
import com.library.elibrary.entity.User;
import com.library.elibrary.repository.RatingRepository;
import com.library.elibrary.repository.ReadingHistoryRepository;
import com.library.elibrary.repository.UserRepository;
import com.library.elibrary.repository.WishlistRepository;
import com.library.elibrary.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProfileService {

    private final CurrentUserService currentUserService;
    private final UserRepository userRepository;
    private final WishlistRepository wishlistRepository;
    private final RatingRepository ratingRepository;
    private final ReadingHistoryRepository readingHistoryRepository;

    public UserProfileDto getMyProfile() {
        User user = currentUserService.getCurrentUser();
        return toDto(user);
    }

    @Transactional
    public UserProfileDto updateMyProfile(UpdateProfileDto dto) {
        User user = currentUserService.getCurrentUser();
        user.setLastName(dto.getLastName());
        user.setFirstName(dto.getFirstName());
        user.setMiddleName(dto.getMiddleName());
        user.setBirthYear(dto.getBirthYear());
        user.setPhone(dto.getPhone());
        return toDto(userRepository.save(user));
    }

    private UserProfileDto toDto(User u) {
        UserProfileDto dto = new UserProfileDto();
        dto.setId(u.getId());
        dto.setLogin(u.getLogin());
        dto.setRole(u.getRole().name());
        dto.setLastName(u.getLastName());
        dto.setFirstName(u.getFirstName());
        dto.setMiddleName(u.getMiddleName());
        dto.setBirthYear(u.getBirthYear());
        dto.setPhone(u.getPhone());
        dto.setCreatedAt(u.getCreatedAt());

        dto.setWishlistCount(wishlistRepository.countByUserId(u.getId()));
        dto.setRatingsCount(ratingRepository.countByUserId(u.getId()));
        dto.setReadCount(readingHistoryRepository.countByUserId(u.getId()));
        return dto;
    }
}