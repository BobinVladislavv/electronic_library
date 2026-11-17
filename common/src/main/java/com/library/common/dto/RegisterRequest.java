package com.library.common.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class RegisterRequest {

    @NotBlank
    @Size(min = 3, max = 50)
    private String login;

    @NotBlank
    @Size(min = 6, max = 100)
    private String password;

    @NotBlank
    private String lastName;

    @NotBlank
    private String firstName;

    private String middleName;

    private Integer birthYear;

    private String phone;
}