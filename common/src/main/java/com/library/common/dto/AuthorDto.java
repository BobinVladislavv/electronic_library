package com.library.common.dto;

import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class AuthorDto {
    private Long id;
    private String lastName;
    private String firstName;
    private String middleName;
    private Integer birthYear;

    public String getFullName() {
        StringBuilder sb = new StringBuilder(lastName);
        if (firstName != null && !firstName.isBlank()) sb.append(" ").append(firstName);
        if (middleName != null && !middleName.isBlank()) sb.append(" ").append(middleName);
        return sb.toString();
    }
}