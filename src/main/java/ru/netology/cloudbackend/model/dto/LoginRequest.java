package ru.netology.cloudbackend.model.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank
    private String email;
    @NotBlank
    private String password;

    public String getLogin() {
        return email;
    }

    public void setLogin(String login) {
        this.email = login;
    }

}

