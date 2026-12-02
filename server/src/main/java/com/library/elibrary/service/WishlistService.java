package com.library.elibrary.service;

import com.library.common.dto.WishlistItemDto;
import com.library.elibrary.entity.Edition;
import com.library.elibrary.entity.User;
import com.library.elibrary.entity.WishlistItem;
import com.library.elibrary.exception.BadRequestException;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.EditionRepository;
import com.library.elibrary.repository.WishlistRepository;
import com.library.elibrary.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final EditionRepository editionRepository;
    private final CurrentUserService currentUserService;

    public List<WishlistItemDto> getMyWishlist() {
        User user = currentUserService.getCurrentUser();
        return wishlistRepository.findByUserIdWithEdition(user.getId()).stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional
    public WishlistItemDto add(Long editionId) {
        User user = currentUserService.getCurrentUser();

        if (wishlistRepository.existsByUserIdAndEditionId(user.getId(), editionId)) {
            throw new BadRequestException("Издание уже в списке желаемого");
        }

        Edition edition = editionRepository.findById(editionId)
                .orElseThrow(() -> new ResourceNotFoundException("Издание не найдено: id=" + editionId));

        WishlistItem item = new WishlistItem();
        item.setUser(user);
        item.setEdition(edition);
        item.setAddedAt(LocalDateTime.now());
        item = wishlistRepository.save(item);

        return toDto(item);
    }

    @Transactional
    public void remove(Long editionId) {
        User user = currentUserService.getCurrentUser();
        if (!wishlistRepository.existsByUserIdAndEditionId(user.getId(), editionId)) {
            throw new BadRequestException("Издания нет в списке желаемого");
        }
        wishlistRepository.deleteByUserIdAndEditionId(user.getId(), editionId);
    }

    public boolean isInWishlist(Long editionId) {
        User user = currentUserService.getCurrentUserOrNull();
        if (user == null) return false;
        return wishlistRepository.existsByUserIdAndEditionId(user.getId(), editionId);
    }

    private WishlistItemDto toDto(WishlistItem w) {
        WishlistItemDto dto = new WishlistItemDto();
        dto.setId(w.getId());
        dto.setAddedAt(w.getAddedAt());

        Edition e = w.getEdition();
        dto.setEditionId(e.getId());
        dto.setEditionTitle(e.getTitle());
        dto.setPublisher(e.getPublisher());
        dto.setPublishYear(e.getPublishYear());
        dto.setFileFormat(e.getFileFormat());
        dto.setCoverPath(e.getCoverPath());

        if (e.getWork() != null) {
            dto.setDescription(e.getWork().getDescription());
            if (e.getWork().getAuthor() != null) {
                var a = e.getWork().getAuthor();
                StringBuilder sb = new StringBuilder(a.getLastName());
                if (a.getFirstName() != null) sb.append(" ").append(a.getFirstName());
                if (a.getMiddleName() != null) sb.append(" ").append(a.getMiddleName());
                dto.setAuthorFullName(sb.toString());
            }
            if (e.getWork().getGenre() != null) {
                dto.setGenreName(e.getWork().getGenre().getName());
            }
        }
        return dto;
    }
}