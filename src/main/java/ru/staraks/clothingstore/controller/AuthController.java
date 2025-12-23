package ru.staraks.clothingstore.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.staraks.clothingstore.dto.UserLoginDto;
import ru.staraks.clothingstore.dto.UserRegisterDto;
import ru.staraks.clothingstore.dto.UserDto;
import ru.staraks.clothingstore.entity.User;
import ru.staraks.clothingstore.service.AuthService;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @Valid @RequestBody UserRegisterDto dto) {

        UserDto created = authService.register(dto);
        User entity = authService.findByEmail(created.getEmail());
        String token = authService.generateToken(entity);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", created);

        return ResponseEntity.status(201).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Valid @RequestBody UserLoginDto dto) {

        if (authService.validateLogin(dto.getEmail(), dto.getPassword())) {

            User user = authService.findByEmail(dto.getEmail());
            UserDto userDto = new UserDto(user);
            String token = authService.generateToken(user);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", userDto);

            return ResponseEntity.ok(response);
        }

        Map<String, Object> error = new HashMap<>();
        error.put("error", "Invalid credentials");
        return ResponseEntity.status(401).body(error);
    }
}
