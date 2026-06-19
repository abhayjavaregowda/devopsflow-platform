package com.devopsflow.service;

import com.devopsflow.dto.ApiDtos.*;
import com.devopsflow.entity.*;
import com.devopsflow.exception.ConflictException;
import com.devopsflow.mapper.EntityMapper;
import com.devopsflow.repository.UserRepository;
import com.devopsflow.security.JwtService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock UserRepository users; @Mock PasswordEncoder encoder; @Mock AuthenticationManager authenticationManager; @Mock JwtService jwt;
    AuthService service;
    @BeforeEach void setUp() { service = new AuthService(users, encoder, authenticationManager, jwt, new EntityMapper()); }
    @Test void registerCreatesDeveloperAndReturnsToken() {
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(false); when(encoder.encode(anyString())).thenReturn("hash");
        when(users.save(any())).thenAnswer(inv -> inv.getArgument(0)); when(jwt.generateToken(any())).thenReturn("token");
        AuthResponse result = service.register(new RegisterRequest("Alex", "alex@example.com", "Password1"));
        assertEquals("token", result.accessToken()); assertEquals(Role.DEVELOPER, result.user().role());
        verify(users).save(argThat(user -> user.getRole() == Role.DEVELOPER));
    }
    @Test void registerRejectsDuplicateEmail() {
        when(users.existsByEmailIgnoreCase(anyString())).thenReturn(true);
        assertThrows(ConflictException.class, () -> service.register(new RegisterRequest("Alex", "alex@example.com", "Password1")));
    }
}
