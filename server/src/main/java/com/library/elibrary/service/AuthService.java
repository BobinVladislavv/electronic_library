package com.library.elibrary.service;

import com.library.common.dto.AuthResponse;
import com.library.common.dto.LoginRequest;
import com.library.common.dto.RegisterRequest;
import com.library.elibrary.entity.User;
import com.library.elibrary.exception.BadRequestException;
import com.library.elibrary.exception.ResourceNotFoundException;
import com.library.elibrary.repository.UserRepository;
import com.library.elibrary.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByLogin(req.getLogin())) {
            throw new BadRequestException("Логин уже занят: " + req.getLogin());
        }

        User user = new User();
        user.setLogin(req.getLogin());
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setRole(User.Role.READER);
        user.setLastName(req.getLastName());
        user.setFirstName(req.getFirstName());
        user.setMiddleName(req.getMiddleName());
        user.setBirthYear(req.getBirthYear());
        user.setPhone(req.getPhone());
        user.setEnabled(true);
        user = userRepository.save(user);

        return buildAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getLogin(), req.getPassword()));

        User user = userRepository.findByLogin(req.getLogin())
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден"));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", user.getRole().name());
        claims.put("userId", user.getId());

        String token = jwtService.generateToken(user.getLogin(), claims);

        return new AuthResponse(token, user.getLogin(), user.getRole().name());
    }
}