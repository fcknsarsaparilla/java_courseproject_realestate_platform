package com.realestate.util;

import at.favre.lib.crypto.bcrypt.BCrypt;

/**
 * Утилита для хеширования и проверки паролей через BCrypt.
 * Минимум 10 раундов по требованию SRS.
 */
public final class PasswordUtil {

    private static final int BCRYPT_COST = 10;

    private PasswordUtil() {}

    /**
     * Хешировать пароль с использованием BCrypt (10 раундов).
     *
     * @param plainPassword открытый пароль
     * @return BCrypt-хеш
     */
    public static String hash(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("Пароль не может быть пустым");
        }
        return BCrypt.withDefaults().hashToString(BCRYPT_COST, plainPassword.toCharArray());
    }

    /**
     * Проверить пароль против сохранённого хеша.
     *
     * @param plainPassword открытый пароль
     * @param hashedPassword сохранённый BCrypt-хеш
     * @return true если пароль совпадает
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) return false;
        BCrypt.Result result = BCrypt.verifyer().verify(plainPassword.toCharArray(), hashedPassword);
        return result.verified;
    }
}
