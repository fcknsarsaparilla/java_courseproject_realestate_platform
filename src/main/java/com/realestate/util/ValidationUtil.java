package com.realestate.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Утилита валидации входных данных.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^[+]?[0-9\\-\\s()]{7,20}$");

    private static final int MIN_PASSWORD_LENGTH = 6;

    private ValidationUtil() {}

    /** Проверка корректности email-адреса */
    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /** Проверка корректности номера телефона */
    public static boolean isValidPhone(String phone) {
        return phone == null || phone.isBlank() || PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    /** Проверка минимальной длины пароля */
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD_LENGTH;
    }

    /** Проверка, что строка не пуста */
    public static boolean isNotBlank(String value) {
        return value != null && !value.isBlank();
    }

    /** Проверка, что значение BigDecimal положительное */
    public static boolean isPositive(BigDecimal value) {
        return value != null && value.compareTo(BigDecimal.ZERO) > 0;
    }

    /** Экранирование для безопасного отображения в HTML (XSS-защита) */
    public static String escapeHtml(String input) {
        if (input == null) return "";
        return input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

    /**
     * Получить параметр из запроса или вернуть пустую строку.
     */
    public static String trimParam(String value) {
        return (value == null) ? "" : value.trim();
    }
}
