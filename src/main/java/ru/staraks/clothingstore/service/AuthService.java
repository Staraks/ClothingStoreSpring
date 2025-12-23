package ru.staraks.clothingstore.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.staraks.clothingstore.dto.UserDto;
import ru.staraks.clothingstore.dto.UserRegisterDto;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.repository.UserRepository;
import ru.staraks.clothingstore.security.JwtUtil;

import java.util.Collections;
import java.util.Optional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MailService mailService;  // Добавлено для отправки письма

    @Transactional
    public UserDto register(UserRegisterDto dto) {

        Optional<User> existing = userRepository.findByEmail(dto.getEmail());
        if (existing.isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));
        user.setRole("CLIENT");

        User saved = userRepository.save(user);

        // Отправка письма подтверждения регистрации
        try {
            mailService.sendRegistrationConfirmation(saved.getEmail(), saved.getName());
        } catch (Exception e) {
            // Не прерываем регистрацию из-за ошибки отправки письма
            System.err.println("Не удалось отправить письмо подтверждения регистрации: " + e.getMessage());
        }

        return new UserDto(saved);
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found: " + email));
    }

    public boolean validateLogin(String email, String rawPassword) {
        User user = findByEmail(email);
        return passwordEncoder.matches(rawPassword, user.getPasswordHash());
    }

    public String generateToken(User user) {
        UserDetails details = new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole()))
        );
        return jwtUtil.generateToken(details);
    }
}