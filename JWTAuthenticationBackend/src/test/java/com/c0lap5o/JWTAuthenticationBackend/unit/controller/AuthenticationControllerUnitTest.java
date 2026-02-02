package com.c0lap5o.JWTAuthenticationBackend.unit.controller;

import com.c0lap5o.JWTAuthenticationBackend.authentication.controller.AuthController;
import com.c0lap5o.JWTAuthenticationBackend.dto.UserDto;
import com.c0lap5o.JWTAuthenticationBackend.authentication.dto.request.LoginRequest;
import com.c0lap5o.JWTAuthenticationBackend.dto.request.SignupRequest;
import com.c0lap5o.JWTAuthenticationBackend.entities.ERole;
import com.c0lap5o.JWTAuthenticationBackend.entities.Role;
import com.c0lap5o.JWTAuthenticationBackend.entities.User;
import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import com.c0lap5o.JWTAuthenticationBackend.dto.response.JwtResponse;
import com.c0lap5o.JWTAuthenticationBackend.exception.AccountEmailAlreadyRegistered;
import com.c0lap5o.JWTAuthenticationBackend.exception.UsernameTakenException;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.*;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Slf4j
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@ActiveProfiles("test")
public class AuthenticationControllerUnitTest {

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AuthController authController;

    private MockMvc mockMvc;

    @BeforeEach
    public void setupMockMvc() {
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    public void testSuccessfulLogin() throws Exception {
        LoginRequest loginRequest = LoginRequest.builder()
                .username("regular_user")
                .password("regularUser123")
                .build();

        JwtResponse jwtResponse = JwtResponse.builder()
                .username("regular_user")
                .token("fake-jwt-token")
                .roles(List.of("ROLE_USER"))
                .build();

        when(authenticationService.authenticate(anyString(), anyString())).thenReturn(jwtResponse);

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(loginRequest)))
                .andExpect(status().isOk());
    }

    @Test
    public void testSuccessfulSignup() throws Exception {
        SignupRequest signupRequest = SignupRequest.builder()
                .username("newuser")
                .email("newuser@example.com")
                .password("newuser123")
                .role(new HashSet<>(List.of(ERole.ROLE_USER.name())))
                .build();

        doNothing().when(authenticationService).signUp(any(SignupRequest.class));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(signupRequest)))
                .andExpect(status().isOk());

        verify(authenticationService, times(1)).signUp(any(SignupRequest.class));
    }

    @Test
    public void testFailedSignupDueToExistingUsername() throws Exception {
        SignupRequest signupRequest = SignupRequest.builder()
                .username("regular_user")
                .email("newuser@example.com")
                .password("newuser123")
                .role(new HashSet<>(List.of(ERole.ROLE_USER.name())))
                .build();

        doThrow(new UsernameTakenException("Error: Username is already taken!"))
                .when(authenticationService).signUp(any(SignupRequest.class));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testFailedSignupDueToExistingEmail() throws Exception {
        SignupRequest signupRequest = SignupRequest.builder()
                .username("newuser")
                .email("regularuser@email.com")
                .password("newuser123")
                .role(new HashSet<>(List.of(ERole.ROLE_USER.name())))
                .build();

        doThrow(new AccountEmailAlreadyRegistered("Error: Email is already in use!"))
                .when(authenticationService).signUp(any(SignupRequest.class));

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(signupRequest)))
                .andExpect(status().isBadRequest());
    }
}
