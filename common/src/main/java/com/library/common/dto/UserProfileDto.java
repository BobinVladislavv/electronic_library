package com.library.common.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class UserProfileDto {
    private Long id;
    private String login;
    private String role;
    private String lastName;
    private String firstName;
    private String middleName;
    private Integer birthYear;
    private String phone;
    private LocalDateTime createdAt;

    // Статистика
    private Long wishlistCount;
    private Long ratingsCount;
    private Long readCount;
}