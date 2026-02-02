package com.c0lap5o.JWTAuthenticationBackend.service;

import com.c0lap5o.JWTAuthenticationBackend.dto.request.SignupRequest;
import com.c0lap5o.JWTAuthenticationBackend.dto.response.JwtResponse;

public interface AuthenticationService {
    JwtResponse authenticate(String username, String password);

    void signUp(SignupRequest signUpRequest);

}
