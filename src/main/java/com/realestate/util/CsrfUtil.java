package com.realestate.util;

import jakarta.servlet.http.HttpSession;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Утилита CSRF-защиты.
 * Генерирует и валидирует CSRF-токены, привязанные к сессии пользователя.
 */
public final class CsrfUtil {

    private static final String SESSION_ATTR = "csrfToken";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CsrfUtil() {}

    /**
     * Получить CSRF-токен из сессии (создать если отсутствует).
     */
    public static String getToken(HttpSession session) {
        String token = (String) session.getAttribute(SESSION_ATTR);
        if (token == null) {
            token = generateToken();
            session.setAttribute(SESSION_ATTR, token);
        }
        return token;
    }

    /**
     * Проверить CSRF-токен из запроса против токена в сессии.
     */
    public static boolean isValid(HttpSession session, String requestToken) {
        if (session == null || requestToken == null) return false;
        String sessionToken = (String) session.getAttribute(SESSION_ATTR);
        return requestToken.equals(sessionToken);
    }

    private static String generateToken() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
