package com.c0lap5o.JWTAuthenticationBackend.service;

import com.c0lap5o.JWTAuthenticationBackend.dto.request.SignupRequest;
import com.c0lap5o.JWTAuthenticationBackend.dto.response.JwtResponse;
import com.c0lap5o.JWTAuthenticationBackend.entities.ERole;
import com.c0lap5o.JWTAuthenticationBackend.entities.Role;
import com.c0lap5o.JWTAuthenticationBackend.entities.User;
import com.c0lap5o.JWTAuthenticationBackend.exception.AccountEmailAlreadyRegistered;
import com.c0lap5o.JWTAuthenticationBackend.exception.UsernameTakenException;
import com.c0lap5o.JWTAuthenticationBackend.model.UserDetailsImpl;
import com.c0lap5o.JWTAuthenticationBackend.repositories.RoleRepository;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import com.c0lap5o.JWTAuthenticationBackend.security.jwt.JwtUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class AuthenticationServiceImpl implements AuthenticationService {
    private final Logger LOG = LoggerFactory.getLogger(AuthenticationServiceImpl.class);

    /**
     * Authentication manager for handling user authentication.
     */
    private final AuthenticationConfiguration authenticationConfiguration;

    /**
     * Repository for user data.
     */
    private final UserRepository userRepository;

    /**
     * Repository for role data.
     */
    private final RoleRepository roleRepository;

    /**
     * Password encoder for encrypting user passwords.
     */
    private final PasswordEncoder encoder;


    /**
     * Utility for generating JWT tokens.
     */
    private final JwtUtils jwtUtils;

    public AuthenticationServiceImpl(AuthenticationConfiguration authenticationConfiguration,
                                     UserRepository userRepository,
                                     RoleRepository roleRepository,
                                     PasswordEncoder encoder,
                                     JwtUtils jwtUtils) {
        this.authenticationConfiguration = authenticationConfiguration;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
    }
    @Override
    public JwtResponse authenticate(String username, String password) {

        Optional<User> optionalUser = userRepository.findByUsername(username);
        User user;
        if(optionalUser.isPresent()){
            user = optionalUser.get();
        }else {
            throw new UsernameNotFoundException("User Not Found with username: " + username );
        }


        AuthenticationManager authenticationManager;
        try{
            authenticationManager = authenticationConfiguration.getAuthenticationManager();
        }catch (Exception e){
            throw new RuntimeException("AuthenticationManager not found");
        }
        // Authenticate the user using the authentication manager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        // Set the authentication context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Generate the JWT token
        String jwt = jwtUtils.generateJwtToken(authentication);

        //For now the account is only disabled in cancellation
        //Maybe other reasons could apply but not for now
        //This way we know if the first login was made and
        //enable the account only when the first login is made
        if(Boolean.FALSE.equals(user.getEnabled())){
            user.setEnabled(true);
            user.setIsFirstLogin(false);
        }

        // Get the user details from the authentication principal
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        user.setLastLogin(OffsetDateTime.now());
        userRepository.save(user);

        // Collect the user's roles
        List<String> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        JwtResponse jwtResponse = JwtResponse.builder()
                .username(userDetails.getUsername())
                .token(jwt)
                .roles(roles)
                .build();

        LOG.info("User {} signed in", username);
        return jwtResponse;
        // Return the JWT response
    }
    @Override
    public void signUp(SignupRequest signUpRequest){
        // Check if the username is already taken
        if (userRepository.existsByUsername(signUpRequest.getUsername())) {
            LOG.error("Error: Username {} is already taken!", signUpRequest.getUsername());
            throw new UsernameTakenException("Error: Username is already taken!");
        }

        // Check if the email is already in use
        if (userRepository.existsByEmail(signUpRequest.getEmail())) {
            throw new AccountEmailAlreadyRegistered("Error: Email is already in use!");
        }

        // Create a new user account
        User user = User.builder()
                .username(signUpRequest.getUsername())
                .email(signUpRequest.getEmail())
                .password(encoder.encode(signUpRequest.getPassword()))
                .enabled(false)
                .locked(false)
                .isFirstLogin(true)
                .created(OffsetDateTime.now())
                .build();

        // Set the user's roles
        Set<Role> roles = new HashSet<>();

        // Default to the USER
        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                .orElseThrow(() -> new RuntimeException("Error: Role not found."));
        roles.add(userRole);
        user.setRoles(roles);
        userRepository.save(user);
        LOG.info("User Created: Username: {} Email: {} Role: {}", user.getUsername(), user.getEmail(), user.getRoles());

        //TODO ADD ENDPOINT FOR PRIVILEGED USERS TO CREATE OR GRANT OTHERS PRIVILEGES
        /*else {
            // Assign the specified roles
            strRoles.forEach(role -> {
                switch (role) {
                    case "admin":
                        Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(adminRole);
                        break;
                    case "mod":
                        Role modRole = roleRepository.findByName(ERole.ROLE_MODERATOR)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(modRole);
                        break;
                    default:
                        Role userRole = roleRepository.findByName(ERole.ROLE_USER)
                                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));
                        roles.add(userRole);
                }
            });
            */
    }


}
