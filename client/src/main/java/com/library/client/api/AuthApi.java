package com.library.client.api;

import com.library.client.util.Session;
import com.library.common.dto.AuthResponse;
import com.library.common.dto.LoginRequest;
import com.library.common.dto.RegisterRequest;

public class AuthApi {

    public static AuthResponse login(String login, String password) throws Exception {
        AuthResponse response = ApiClient.post(
                "/api/auth/login",
                new LoginRequest(login, password),
                AuthResponse.class
        );
        Session.init(response);
        return response;
    }

    public static AuthResponse register(RegisterRequest registerRequest) throws Exception {
        AuthResponse response = ApiClient.post(
                "/api/auth/register",
                registerRequest,
                AuthResponse.class
        );
        Session.init(response);
        return response;
    }

    public static void logout() {
        Session.clear();
    }
}