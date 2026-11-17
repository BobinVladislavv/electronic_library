package com.library.elibrary.config;

import com.library.elibrary.security.CustomUserDetailsService;
import com.library.elibrary.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpStatus;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final CustomUserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return new ProviderManager(provider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF выключен для stateless REST
                .csrf(AbstractHttpConfigurer::disable)

                // Никаких сессий — только JWT
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Отключаем дефолтные формы логина/basic — они мешают REST
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)

                // Отключаем logout — не нужен для stateless
                .logout(AbstractHttpConfigurer::disable)

                // 401 для неаутентифицированных вместо редиректа на форму
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                )

                .authorizeHttpRequests(auth -> auth

                        // 1. Swagger — публично
                        .requestMatchers(
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/api-docs/**",
                                "/v3/api-docs/**"
                        ).permitAll()

                        // 2. Auth — публично
                        .requestMatchers("/api/auth/**").permitAll()

                        // 3. Публичное чтение каталога и оценок
                        .requestMatchers(HttpMethod.GET,
                                "/api/authors/**",
                                "/api/genres/**",
                                "/api/works/**",
                                "/api/editions/**",
                                "/api/ratings/edition/**"
                        ).permitAll()

                        // 4. Изменение КАТАЛОГА — ADMIN или METHODIST
                        .requestMatchers(HttpMethod.POST,
                                "/api/editions/**",
                                "/api/authors/**",
                                "/api/genres/**",
                                "/api/works/**"
                        ).hasAnyRole("ADMIN", "METHODIST")

                        .requestMatchers(HttpMethod.PUT,
                                "/api/editions/**",
                                "/api/authors/**",
                                "/api/genres/**",
                                "/api/works/**"
                        ).hasAnyRole("ADMIN", "METHODIST")

                        .requestMatchers(HttpMethod.DELETE,
                                "/api/editions/**",
                                "/api/authors/**",
                                "/api/genres/**",
                                "/api/works/**"
                        ).hasAnyRole("ADMIN", "METHODIST")

                        // 5. Отчёты
                        .requestMatchers("/api/reports/**").hasAnyRole("ADMIN", "METHODIST")

                        // 6. Всё остальное — авторизованные
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}