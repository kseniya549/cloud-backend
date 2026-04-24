package ru.netology.cloudbackend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.netology.cloudbackend.model.dto.ErrorResponse;
import ru.netology.cloudbackend.model.dto.LoginResponse;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.model.dto.*;
import ru.netology.cloudbackend.repository.UserRepository;
import ru.netology.cloudbackend.service.TokenStorage;
import ru.netology.cloudbackend.util.TokenGenerator;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final TokenStorage tokenStorage;
    private final TokenGenerator tokenGenerator;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        User user = userRepository.findByLogin(request.getEmail())
                .orElse(null);

        if (user == null || !user.getPassword().equals(request.getPassword())) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Bad credentials", 400));
        }

        String token = tokenGenerator.generate();
        tokenStorage.save(token, user.getId());

        return ResponseEntity.ok(new LoginResponse(token));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("auth-token") String token) {
        tokenStorage.invalidate(token);
        return ResponseEntity.ok().build();
    }
}