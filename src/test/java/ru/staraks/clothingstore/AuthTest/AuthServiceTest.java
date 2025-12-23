package ru.staraks.clothingstore.AuthTest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import ru.staraks.clothingstore.dto.UserDto;
import ru.staraks.clothingstore.dto.UserRegisterDto;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.repository.UserRepository;
import ru.staraks.clothingstore.security.JwtUtil;
import ru.staraks.clothingstore.service.AuthService;
import ru.staraks.clothingstore.service.MailService;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService: Тесты логики")
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;
    @Mock private MailService mailService;

    @InjectMocks
    private AuthService authService;

    private UserRegisterDto registerDto;

    @BeforeEach
    void setUp() {
        registerDto = new UserRegisterDto();
        registerDto.setName("Ivan");
        registerDto.setEmail("ivan@test.com");
        registerDto.setPassword("securePass1");
    }

    @Test
    @DisplayName("register — Успешное хэширование и сохранение")
    void register_Success() {
        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("hashed_password");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArguments()[0]);

        UserDto result = authService.register(registerDto);

        assertNotNull(result);
        assertEquals("ivan@test.com", result.getEmail());
        verify(passwordEncoder).encode("securePass1");
        verify(userRepository).save(any(User.class));
        verify(mailService).sendRegistrationConfirmation(eq("ivan@test.com"), any());
    }

    @Test
    @DisplayName("register — Ошибка, если email существует")
    void register_DuplicateEmail() {
        when(userRepository.findByEmail("ivan@test.com")).thenReturn(Optional.of(new User()));

        assertThrows(RuntimeException.class, () -> authService.register(registerDto));
    }

    @Test
    @DisplayName("validateLogin — Проверка соответствия пароля")
    void validateLogin_Success() {
        User mockUser = new User();
        mockUser.setEmail("test@test.com");
        mockUser.setPasswordHash("hashed_pass");

        when(userRepository.findByEmail("test@test.com")).thenReturn(Optional.of(mockUser));
        when(passwordEncoder.matches("raw_pass", "hashed_pass")).thenReturn(true);

        boolean isValid = authService.validateLogin("test@test.com", "raw_pass");

        assertTrue(isValid);
    }
}