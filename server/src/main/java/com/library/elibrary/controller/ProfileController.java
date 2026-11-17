package com.library.elibrary.controller;

import com.library.common.dto.UpdateProfileDto;
import com.library.common.dto.UserProfileDto;
import com.library.elibrary.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
@Tag(name = "Профиль", description = "Личный профиль пользователя")
public class ProfileController {

    private final ProfileService profileService;

    @GetMapping("/me")
    @Operation(summary = "Мой профиль",
               description = "Возвращает данные текущего пользователя + статистику")
    public UserProfileDto getMyProfile() {
        return profileService.getMyProfile();
    }

    @PutMapping("/me")
    @Operation(summary = "Обновить мой профиль",
               description = "Изменяет ФИО, год рождения, телефон")
    public UserProfileDto updateMyProfile(@Valid @RequestBody UpdateProfileDto dto) {
        return profileService.updateMyProfile(dto);
    }
}