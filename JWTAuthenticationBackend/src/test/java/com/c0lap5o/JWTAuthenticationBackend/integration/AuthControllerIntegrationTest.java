package com.c0lap5o.JWTAuthenticationBackend.integration;
import com.c0lap5o.JWTAuthenticationBackend.PublicEndpointRegistry;
import com.c0lap5o.JWTAuthenticationBackend.authentication.dto.request.LoginRequest;
import com.c0lap5o.JWTAuthenticationBackend.dto.request.SignupRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.method.RequestMappingInfoHandlerMapping;

import java.util.HashSet;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test") // Use application-test.yml for H2 configuration & isolation
class AuthControllerIntegrationTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private WebApplicationContext context;


    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingInfoHandlerMapping handlerMapping;

    @Autowired
    private PublicEndpointRegistry publicEndpointRegistry;

    @Autowired
    private List<SecurityFilterChain> chains;


    @Test
    void debugChains() {
        System.out.println("=== SECURITY CHAINS ===");
        chains.forEach(c -> System.out.println(c));
    }

    @Test
    void printAllMappings() {
        System.out.println("=== ALL HANDLER MAPPINGS ===");
        handlerMapping.getHandlerMethods().forEach((info, method) -> {
            System.out.println(info + " -> " + method);
        });
    }

    @Test
    void printPublicEndpoints() {
        System.out.println("=== PUBLIC ENDPOINTS ===");
        publicEndpointRegistry.getPublicMappings()
                .forEach(pm -> System.out.println(pm));
    }

    @Test
    void callSignup() throws Exception {
        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                           {
                             "username":"duplicateUser",
                             "email":"dup1@example.com",
                             "role":["ROLE_USER"],
                             "password":"password123"
                           }
                           """))
                .andDo(print());
    }


    @Test
    void testSignupSuccess() throws Exception {
        SignupRequest signupRequest = SignupRequest.builder()
                .username("integrationUser")
                .email("integration@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk());
    }

    @Test
     void testLoginSuccess() throws Exception {
        // Ensure the user exists by signing up first (test isolation)
        SignupRequest signupRequest = SignupRequest.builder()
                .username("loginUser")
                .email("login@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(signupRequest)))
                .andExpect(status().isOk());

        LoginRequest loginRequest = LoginRequest.builder()
                .username("loginUser")
                .password("password123")
                .build();

        mockMvc.perform(post("/api/auth/signin")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk());
    }

    @Test
     void testSignupFailExistingUsername() throws Exception {
        // First, create a user with a username
        SignupRequest initial = SignupRequest.builder()
                .username("duplicateUser")
                .email("dup1@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initial)))
                .andExpect(status().isOk());

        // Attempt to sign up with the same username but different email
        SignupRequest duplicateUsername = SignupRequest.builder()
                .username("duplicateUser")
                .email("dup2@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateUsername)))
                .andExpect(status().isBadRequest());
    }

    @Test
     void testSignupFailExistingEmail() throws Exception {
        // First, create a user with an email
        SignupRequest initial = SignupRequest.builder()
                .username("uniqueUser")
                .email("existingemail@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initial)))
                .andExpect(status().isOk());

        // Attempt to sign up with a different username but the same email
        SignupRequest duplicateEmail = SignupRequest.builder()
                .username("anotherUser")
                .email("existingemail@example.com")
                .password("password123")
                .role(new HashSet<>(List.of("ROLE_USER")))
                .build();

        mockMvc.perform(post("/api/auth/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicateEmail)))
                .andExpect(status().isBadRequest());
    }


}
