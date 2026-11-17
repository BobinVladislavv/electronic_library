package com.library.client.util;

import com.library.common.dto.AuthResponse;
import lombok.Getter;
import lombok.Setter;

public class Session {

    @Getter @Setter
    private static String token;

    @Getter @Setter
    private static String login;

    @Getter @Setter
    private static String role;

    public static void init(AuthResponse response) {
        token = response.getToken();
        login = response.getLogin();
        role = response.getRole();
    }

    public static void clear() {
        token = null;
        login = null;
        role = null;
    }

    public static boolean isAuthenticated() {
        return token != null && !token.isEmpty();
    }

    public static boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }

    public static String getBearerHeader() {
        return "Bearer " + token;
    }
    public static boolean canManageCatalog() {
    return "ADMIN".equalsIgnoreCase(role) || "METHODIST".equalsIgnoreCase(role);
}
}