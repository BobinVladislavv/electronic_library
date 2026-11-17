package com.library.elibrary.controller;

import com.library.common.dto.WishlistItemDto;
import com.library.elibrary.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
@Tag(name = "Список желаемого", description = "Книги, которые пользователь хочет прочитать")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    @Operation(summary = "Мой список желаемого")
    public List<WishlistItemDto> getMyWishlist() {
        return wishlistService.getMyWishlist();
    }

    @PostMapping("/{editionId}")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Добавить издание в список желаемого")
    public WishlistItemDto add(@PathVariable Long editionId) {
        return wishlistService.add(editionId);
    }

    @DeleteMapping("/{editionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Удалить издание из списка желаемого")
    public void remove(@PathVariable Long editionId) {
        wishlistService.remove(editionId);
    }

    @GetMapping("/check/{editionId}")
    @Operation(summary = "Проверить, есть ли издание в списке желаемого")
    public boolean check(@PathVariable Long editionId) {
        return wishlistService.isInWishlist(editionId);
    }
}