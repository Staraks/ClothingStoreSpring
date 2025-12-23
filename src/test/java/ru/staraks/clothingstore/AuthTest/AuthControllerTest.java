package ru.staraks.clothingstore.AuthTest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import ru.staraks.clothingstore.config.SecurityConfig;
import ru.staraks.clothingstore.controller.AuthController;
import ru.staraks.clothingstore.dto.UserDto;
import ru.staraks.clothingstore.dto.UserLoginDto;
import ru.staraks.clothingstore.dto.UserRegisterDto;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.security.JwtUtil;
import ru.staraks.clothingstore.service.AuthService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@DisplayName("AuthController: Тесты регистрации и входа")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsService userDetailsService;

    @Test
    @DisplayName("POST /register — Успех")
    void register_Success() throws Exception {
        UserRegisterDto registerDto = new UserRegisterDto();
        registerDto.setName("Ivan");
        registerDto.setEmail("ivan@test.com");
        registerDto.setPassword("Password123");

        UserDto userDto = new UserDto();
        userDto.setEmail("ivan@test.com");

        User mockUserEntity = new User();
        mockUserEntity.setEmail("ivan@test.com");

        when(authService.register(any())).thenReturn(userDto);
        when(authService.findByEmail("ivan@test.com")).thenReturn(mockUserEntity);
        when(authService.generateToken(any())).thenReturn("fake-jwt-token");

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("fake-jwt-token"))
                .andExpect(jsonPath("$.user.email").value("ivan@test.com"));
    }

    @Test
    @DisplayName("POST /register — Ошибка валидации (слабый пароль)")
    void register_ValidationError() throws Exception {
        UserRegisterDto badDto = new UserRegisterDto();
        badDto.setName("Ivan");
        badDto.setEmail("not-an-email");
        badDto.setPassword("123"); // Слишком короткий и нет букв

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badDto)))
                .andExpect(status().isBadRequest()); // Ожидаем 400 из-за @Valid
    }

    @Test
    @DisplayName("POST /login — Неверные данные (401)")
    void login_InvalidCredentials() throws Exception {
        UserLoginDto loginDto = new UserLoginDto();
        loginDto.setEmail("test@test.com");
        loginDto.setPassword("wrong");

        when(authService.validateLogin(any(), any())).thenReturn(false);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginDto)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"));
    }
}
