package com.c0lap5o.JWTAuthenticationBackend.authentication.controller;

import com.c0lap5o.JWTAuthenticationBackend.dto.request.SignupRequest;
import com.c0lap5o.JWTAuthenticationBackend.exception.AccountEmailAlreadyRegistered;
import com.c0lap5o.JWTAuthenticationBackend.exception.UsernameTakenException;
import com.c0lap5o.JWTAuthenticationBackend.authentication.dto.request.LoginRequest;
import com.c0lap5o.JWTAuthenticationBackend.dto.response.JwtResponse;
import com.c0lap5o.JWTAuthenticationBackend.authentication.dto.response.MessageResponse;
import com.c0lap5o.JWTAuthenticationBackend.service.AuthenticationService;
import jakarta.annotation.security.PermitAll;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Controller for handling user authentication and registration.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication management APIs")
@Slf4j
@PermitAll
public class AuthController {
    private static final Logger LOG = org.slf4j.LoggerFactory.getLogger(AuthController.class);
    private final AuthenticationService authenticationService;

    @Autowired
    public AuthController(AuthenticationService authenticationServiceImpl) {
        this.authenticationService = authenticationServiceImpl;
    }

    /**
     * Authenticates a user and returns a JWT token.
     *
     * @param loginRequest The login request containing the username and password.
     * @return A ResponseEntity containing the JWT token and user details.
     */
    @Operation(summary = "Authenticate user", description = "Authenticate a user and return a JWT token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Successful authentication",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = JwtResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    @PostMapping("/signin")
    public ResponseEntity<JwtResponse> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authenticationService.authenticate(loginRequest.getUsername(),loginRequest.getPassword());

        return ResponseEntity.ok(jwtResponse);
    }

    /**
     * Registers a new user account.
     *
     * @param signUpRequest The signup request containing the user details.
     * @return A ResponseEntity indicating the registration status.
     */
    @Operation(summary = "Register new user", description = "Register a new user account")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "User registered successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Bad request - username or email already in use",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = MessageResponse.class)))
    })
    @PostMapping("/signup")
    public ResponseEntity<MessageResponse> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        try {
            authenticationService.signUp(signUpRequest);
        }catch (AccountEmailAlreadyRegistered | UsernameTakenException e){
            return ResponseEntity.badRequest().body(new MessageResponse(e.getMessage()));
        }
        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }
}