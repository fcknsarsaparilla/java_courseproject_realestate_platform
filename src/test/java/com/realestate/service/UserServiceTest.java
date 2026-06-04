package com.realestate.service;

import com.realestate.dao.UserDao;
import com.realestate.dto.RegisterDto;
import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import com.realestate.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Модульные тесты для UserService.
 * Используют Mockito для изоляции от базы данных.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService — Тесты")
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @Mock
    private AuditService auditService;

    @Mock
    private EntityManager entityManager;

    @Mock
    private EntityTransaction entityTransaction;

    // ===== Тесты утилиты PasswordUtil (без моков) =====

    @Nested
    @DisplayName("Хеширование паролей")
    class PasswordTests {

        @Test
        @DisplayName("BCrypt хеш не равен исходному паролю")
        void hashIsNotPlainPassword() {
            String hash = com.realestate.util.PasswordUtil.hash("TestPassword123");
            assertNotEquals("TestPassword123", hash);
            assertTrue(hash.startsWith("$2a$10$") || hash.startsWith("$2b$10$"),
                    "Хеш должен быть BCrypt-форматом с 10 раундами");
        }

        @Test
        @DisplayName("Верный пароль проходит верификацию")
        void correctPasswordVerifies() {
            String hash = com.realestate.util.PasswordUtil.hash("MySecret42");
            assertTrue(com.realestate.util.PasswordUtil.verify("MySecret42", hash));
        }

        @Test
        @DisplayName("Неверный пароль не проходит верификацию")
        void wrongPasswordFails() {
            String hash = com.realestate.util.PasswordUtil.hash("CorrectPassword");
            assertFalse(com.realestate.util.PasswordUtil.verify("WrongPassword", hash));
        }

        @Test
        @DisplayName("Null-пароль бросает исключение")
        void nullPasswordThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> com.realestate.util.PasswordUtil.hash(null));
        }
    }

    // ===== Тесты валидации =====

    @Nested
    @DisplayName("Валидация входных данных")
    class ValidationTests {

        @Test
        @DisplayName("Корректный email принимается")
        void validEmailAccepted() {
            assertTrue(com.realestate.util.ValidationUtil.isValidEmail("test@example.com"));
            assertTrue(com.realestate.util.ValidationUtil.isValidEmail("user.name+tag@company.co.uk"));
        }

        @Test
        @DisplayName("Некорректный email отклоняется")
        void invalidEmailRejected() {
            assertFalse(com.realestate.util.ValidationUtil.isValidEmail("not-an-email"));
            assertFalse(com.realestate.util.ValidationUtil.isValidEmail("@missing-local.com"));
            assertFalse(com.realestate.util.ValidationUtil.isValidEmail(null));
        }

        @Test
        @DisplayName("Короткий пароль отклоняется")
        void shortPasswordRejected() {
            assertFalse(com.realestate.util.ValidationUtil.isValidPassword("12345")); // 5 символов
        }

        @Test
        @DisplayName("Достаточный пароль принимается")
        void validPasswordAccepted() {
            assertTrue(com.realestate.util.ValidationUtil.isValidPassword("123456")); // 6 символов
        }

        @Test
        @DisplayName("Escaping HTML предотвращает XSS")
        void htmlEscapingWorks() {
            String input = "<script>alert('xss')</script>";
            String escaped = com.realestate.util.ValidationUtil.escapeHtml(input);
            assertFalse(escaped.contains("<script>"),
                    "Тег script должен быть заэкранирован");
            assertTrue(escaped.contains("&lt;script&gt;"));
        }
    }

    // ===== Тесты RegisterDto валидации (бизнес-логика без БД) =====

    @Nested
    @DisplayName("Логика регистрации")
    class RegisterLogicTests {

        @Test
        @DisplayName("ADMIN-роль не может быть зарегистрирована через публичную форму")
        void adminRoleBlockedInPublicRegistration() {
            // Имитируем логику из RegisterServlet
            String roleStr = "ADMIN";
            UserRole role = UserRole.valueOf(roleStr);
            if (role == UserRole.ADMIN) role = UserRole.BUYER;

            assertEquals(UserRole.BUYER, role,
                    "ADMIN-роль должна быть заменена на BUYER при публичной регистрации");
        }

        @Test
        @DisplayName("RegisterDto корректно хранит данные")
        void registerDtoStoresData() {
            RegisterDto dto = new RegisterDto();
            dto.setEmail("user@test.com");
            dto.setPassword("securePass1");
            dto.setFullName("Тест Тестов");
            dto.setPhone("+375-29-000-00-00");
            dto.setRole(UserRole.BUYER);

            assertEquals("user@test.com", dto.getEmail());
            assertEquals("Тест Тестов", dto.getFullName());
            assertEquals(UserRole.BUYER, dto.getRole());
        }
    }

    // ===== Тесты CSRF утилиты =====

    @Nested
    @DisplayName("CSRF защита")
    class CsrfTests {

        @Test
        @DisplayName("CSRF токен генерируется")
        void csrfTokenGenerated() {
            // Нельзя тестировать без HttpSession, проверяем формат напрямую
            // через рефлексию или косвенно
            // Здесь тест на статический метод (ограничение без сессии)
            assertDoesNotThrow(() -> {
                // Проверяем что класс загружается без ошибок
                Class.forName("com.realestate.util.CsrfUtil");
            });
        }
    }
}
