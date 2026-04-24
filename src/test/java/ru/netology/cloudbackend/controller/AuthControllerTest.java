package ru.netology.cloudbackend.controller;



import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import ru.netology.cloudbackend.model.User;
import ru.netology.cloudbackend.model.dto.ErrorResponse;
import ru.netology.cloudbackend.model.dto.LoginRequest;
import ru.netology.cloudbackend.model.dto.LoginResponse;
import ru.netology.cloudbackend.repository.UserRepository;
import ru.netology.cloudbackend.service.TokenStorage;
import ru.netology.cloudbackend.util.TokenGenerator;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private TokenStorage tokenStorage;

    @Mock
    private TokenGenerator tokenGenerator;

    @InjectMocks
    private AuthController authController;

    @Test
    void login_success_returnsToken() {

        LoginRequest request = new LoginRequest();
        request.setLogin("test");
        request.setPassword("test123");

        User user = new User(1L, "test", "test123");
        when(userRepository.findByLogin("test")).thenReturn(Optional.of(user));
        when(tokenGenerator.generate()).thenReturn("mock-token-xyz");


        ResponseEntity<?> response = authController.login(request);


        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertInstanceOf(LoginResponse.class, response.getBody());
        assertEquals("mock-token-xyz", ((LoginResponse) response.getBody()).getAuthToken());

        verify(tokenStorage).save("mock-token-xyz", 1L);
        verifyNoMoreInteractions(tokenStorage);
    }

    @Test
    void login_wrongPassword_returns400() {

        LoginRequest request = new LoginRequest();
        request.setLogin("test");
        request.setPassword("wrong");

        User user = new User(1L, "test", "test123");
        when(userRepository.findByLogin("test")).thenReturn(Optional.of(user));


        ResponseEntity<?> response = authController.login(request);


        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        ErrorResponse body = (ErrorResponse) response.getBody();
        assertEquals("Bad credentials", body.getMessage());
        assertEquals(400, body.getId());

        verify(tokenGenerator, never()).generate();
        verify(tokenStorage, never()).save(anyString(), anyLong());
    }

    @Test
    void login_userNotFound_returns400() {

        LoginRequest request = new LoginRequest();
        request.setLogin("unknown");
        request.setPassword("any");
        when(userRepository.findByLogin("unknown")).thenReturn(Optional.empty());


        ResponseEntity<?> response = authController.login(request);


        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        verify(tokenGenerator, never()).generate();
    }

    @Test
    void logout_success_invalidatesToken() {

        String token = "valid-token";


        ResponseEntity<Void> response = authController.logout(token);


        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(tokenStorage).invalidate(token);
    }
}