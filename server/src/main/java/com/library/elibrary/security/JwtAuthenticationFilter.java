package com.library.elibrary.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
protected void doFilterInternal(HttpServletRequest request,
                                HttpServletResponse response,
                                FilterChain filterChain) throws ServletException, IOException {

    String authHeader = request.getHeader("Authorization");
    System.out.println(">>> FILTER: " + request.getMethod() + " " + request.getRequestURI());
    System.out.println(">>> FILTER: Authorization header = " + authHeader);

    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
        System.out.println(">>> FILTER: no Bearer header, skipping");
        filterChain.doFilter(request, response);
        return;
    }

    String token = authHeader.substring(7);
    System.out.println(">>> FILTER: token (first 30) = " + token.substring(0, Math.min(30, token.length())));

    boolean valid = jwtService.isTokenValid(token);
    System.out.println(">>> FILTER: isTokenValid = " + valid);

    if (!valid) {
        filterChain.doFilter(request, response);
        return;
    }

    String login = jwtService.extractLogin(token);
    System.out.println(">>> FILTER: extracted login = " + login);

    if (login != null && SecurityContextHolder.getContext().getAuthentication() == null) {
        UserDetails userDetails = userDetailsService.loadUserByUsername(login);
        System.out.println(">>> FILTER: authorities = " + userDetails.getAuthorities());

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
        System.out.println(">>> FILTER: authentication SET");
    }

    filterChain.doFilter(request, response);
}
}