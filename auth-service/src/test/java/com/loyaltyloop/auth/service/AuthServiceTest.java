
package com.loyaltyloop.auth.service;

import com.loyaltyloop.auth.dto.AuthResponse;
import com.loyaltyloop.auth.dto.LoginRequest;
import com.loyaltyloop.auth.dto.RegisterRequest;
import com.loyaltyloop.auth.entity.User;
import com.loyaltyloop.auth.repository.UserRepository;
import com.loyaltyloop.auth.security.JwtService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private RegisterRequest validRegisterRequest;
    private LoginRequest validLoginRequest;

    @BeforeEach
    void setUp() {
        validRegisterRequest = new RegisterRequest();
        validRegisterRequest.setFirstName("Sara");
        validRegisterRequest.setLastName("Test");
        validRegisterRequest.setEmail("sara.test@example.com");
        validRegisterRequest.setPassword("Password123");
        validRegisterRequest.setRole(null);

        validLoginRequest = new LoginRequest();
        validLoginRequest.setEmail("sara.test@example.com");
        validLoginRequest.setPassword("Password123");
    }

    // TEST 1 : Inscription réussie avec rôle CUSTOMER par défaut
    @Test
    void shouldRegisterCustomerSuccessfully() {

        when(userRepository.existsByEmail("sara.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(1L);
                    return user;
                });

        when(jwtService.generateToken("sara.test@example.com", "CUSTOMER"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.register(validRegisterRequest);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("sara.test@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals("test-jwt-token", response.getToken());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());

        User savedUser = captor.getValue();

        assertEquals("encoded-password", savedUser.getPassword());
        assertTrue(savedUser.getActive());
        assertEquals("CUSTOMER", savedUser.getRole());
    }

    // TEST 2 : Normalisation de l'email
    @Test
    void shouldNormalizeEmailDuringRegistration() {

        validRegisterRequest.setEmail("  SARA.TEST@EXAMPLE.COM  ");

        when(userRepository.existsByEmail("sara.test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Password123"))
                .thenReturn("encoded-password");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    user.setId(2L);
                    return user;
                });

        when(jwtService.generateToken("sara.test@example.com", "CUSTOMER"))
                .thenReturn("token");

        AuthResponse response = authService.register(validRegisterRequest);

        assertEquals("sara.test@example.com", response.getEmail());
    }

    // TEST 3 : Refuser un email déjà utilisé
    @Test
    void shouldRejectDuplicateEmail() {

        when(userRepository.existsByEmail("sara.test@example.com"))
                .thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(validRegisterRequest)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // TEST 4 : Refuser un mot de passe trop court
    @Test
    void shouldRejectShortPassword() {

        validRegisterRequest.setPassword("1234567");

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(validRegisterRequest)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // TEST 5 : Refuser un rôle non autorisé
    @Test
    void shouldRejectUnauthorizedRole() {

        validRegisterRequest.setRole("ADMIN");

        when(userRepository.existsByEmail("sara.test@example.com"))
                .thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(validRegisterRequest)
        );

        verify(userRepository, never()).save(any(User.class));
    }

    // TEST 6 : Connexion réussie
    @Test
    void shouldLoginSuccessfully() {

        User user = new User();
        user.setId(1L);
        user.setEmail("sara.test@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");
        user.setActive(true);

        when(userRepository.findByEmail("sara.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Password123", "encoded-password"))
                .thenReturn(true);

        when(jwtService.generateToken("sara.test@example.com", "CUSTOMER"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(validLoginRequest);

        assertNotNull(response);
        assertEquals("test-jwt-token", response.getToken());
        assertEquals("sara.test@example.com", response.getEmail());
        assertEquals("CUSTOMER", response.getRole());
    }

    // TEST 7 : Normalisation de l'email lors de la connexion
    @Test
    void shouldNormalizeEmailDuringLogin() {

        validLoginRequest.setEmail(" SARA.TEST@EXAMPLE.COM ");

        User user = new User();
        user.setId(1L);
        user.setEmail("sara.test@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");
        user.setActive(true);

        when(userRepository.findByEmail("sara.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("Password123", "encoded-password"))
                .thenReturn(true);

        when(jwtService.generateToken("sara.test@example.com", "CUSTOMER"))
                .thenReturn("test-jwt-token");

        AuthResponse response = authService.login(validLoginRequest);

        assertEquals("sara.test@example.com", response.getEmail());
    }

    // TEST 8 : Refuser un mot de passe incorrect
    @Test
    void shouldRejectIncorrectPassword() {

        User user = new User();
        user.setEmail("sara.test@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");
        user.setActive(true);

        when(userRepository.findByEmail("sara.test@example.com"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("WrongPassword", "encoded-password"))
                .thenReturn(false);

        validLoginRequest.setPassword("WrongPassword");

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(validLoginRequest)
        );

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    // TEST 9 : Refuser un compte inexistant
    @Test
    void shouldRejectUnknownUser() {

        when(userRepository.findByEmail("sara.test@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(validLoginRequest)
        );

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }

    // TEST 10 : Refuser un compte désactivé
    @Test
    void shouldRejectInactiveUser() {

        User user = new User();
        user.setEmail("sara.test@example.com");
        user.setPassword("encoded-password");
        user.setRole("CUSTOMER");
        user.setActive(false);

        when(userRepository.findByEmail("sara.test@example.com"))
                .thenReturn(Optional.of(user));

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login(validLoginRequest)
        );

        verify(jwtService, never()).generateToken(anyString(), anyString());
    }
}
