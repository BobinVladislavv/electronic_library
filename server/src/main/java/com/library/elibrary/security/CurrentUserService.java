package com.library.elibrary.security;

import com.library.elibrary.entity.User;
import com.library.elibrary.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CurrentUserService {

    private final UserRepository userRepository;

    /** Возвращает текущего авторизованного пользователя или null */
    public User getCurrentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) return null;
        String login = auth.getName();
        if (login == null || "anonymousUser".equals(login)) return null;
        return userRepository.findByLogin(login).orElse(null);
    }

    /** Возвращает текущего пользователя или бросает исключение */
    public User getCurrentUser() {
        User user = getCurrentUserOrNull();
        if (user == null) {
            throw new RuntimeException("Пользователь не авторизован");
        }
        return user;
    }
}