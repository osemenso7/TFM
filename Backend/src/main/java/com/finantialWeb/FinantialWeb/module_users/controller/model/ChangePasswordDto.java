package com.finantialWeb.FinantialWeb.module_users.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ChangePasswordDto {

    @NotBlank
    @Size(max = 72)
    @ToString.Exclude
    private String currentPassword;

    @NotBlank
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String newPassword;

    @NotBlank
    @Size(min = 8, max = 72)
    @ToString.Exclude
    private String confirmationPassword;
}