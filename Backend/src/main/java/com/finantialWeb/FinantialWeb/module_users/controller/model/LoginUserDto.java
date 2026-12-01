package com.finantialWeb.FinantialWeb.module_users.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginUserDto {

    @NotBlank
    @Size(max = 254)
    private String login;

    @NotBlank
    @Size(max = 72)
    @ToString.Exclude
    private String password;
}
