package com.c0lap5o.JWTAuthenticationBackend.service;


import com.c0lap5o.JWTAuthenticationBackend.dto.UserDto;
import com.c0lap5o.JWTAuthenticationBackend.entities.User;
import com.c0lap5o.JWTAuthenticationBackend.model.UserDetailsImpl;
import com.c0lap5o.JWTAuthenticationBackend.repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

/**
 * Implementation of the UserDetailsService interface for loading user-specific data.
 * This service is used by Spring Security to retrieve user details during authentication.
 */
@Service
@Primary
public class UserDetailsServiceImpl implements UserDetailsService {
    private final ModelMapper modelMapper;
    /**
     * Repository for accessing user data.
     */
    private final UserRepository userRepository;



    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.modelMapper = new ModelMapper();
    }

    /**
     * Loads a user by their username.
     *
     * @param username The username of the user to load.
     * @return UserDetails object containing user information.
     * @throws UsernameNotFoundException If the user is not found with the given username.
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Retrieve the user from the repository
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + username));
        UserDto userDto = modelMapper.map(user, UserDto.class);
        // Build and return the UserDetailsImpl object from the User entity
        return UserDetailsImpl.build(userDto);
    }



}