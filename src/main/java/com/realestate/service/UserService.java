package com.realestate.service;

import com.realestate.dao.UserDao;
import com.realestate.dto.RegisterDto;
import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import com.realestate.util.HibernateUtil;
import com.realestate.util.PasswordUtil;
import com.realestate.util.ValidationUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Optional;

/**
 * Сервис управления пользователями.
 * Транзакции управляются вручную через EntityTransaction.
 */
public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);
    private final UserDao userDao = new UserDao();
    private final AuditService auditService = new AuditService();

    /**
     * Регистрация нового пользователя.
     *
     * @throws IllegalArgumentException при некорректных данных или дублировании email
     */
    public User register(RegisterDto dto) {
        // Валидация входных данных
        if (!ValidationUtil.isValidEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Некорректный email-адрес");
        }
        if (!ValidationUtil.isValidPassword(dto.getPassword())) {
            throw new IllegalArgumentException("Пароль должен содержать минимум 6 символов");
        }
        if (!ValidationUtil.isNotBlank(dto.getFullName())) {
            throw new IllegalArgumentException("ФИО обязательно для заполнения");
        }
        if (!ValidationUtil.isValidPhone(dto.getPhone())) {
            throw new IllegalArgumentException("Некорректный формат телефона");
        }
        if (dto.getRole() == null || dto.getRole() == UserRole.ADMIN) {
            // Нельзя зарегистрироваться как ADMIN через публичную форму
            dto.setRole(UserRole.BUYER);
        }

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // Проверка уникальности email
            if (userDao.existsByEmail(em, dto.getEmail())) {
                throw new IllegalArgumentException("Пользователь с таким email уже зарегистрирован");
            }

            // Создание сущности
            String hashedPassword = PasswordUtil.hash(dto.getPassword());
            User user = new User(
                    dto.getEmail().trim().toLowerCase(),
                    hashedPassword,
                    dto.getFullName().trim(),
                    dto.getPhone() != null ? dto.getPhone().trim() : null,
                    dto.getRole()
            );

            userDao.save(em, user);
            tx.commit();

            logger.info("Новый пользователь зарегистрирован: {}", user.getEmail());
            auditService.log(user, "REGISTER", "USER", user.getId(), null, user.getEmail());

            return user;
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка регистрации пользователя: {}", dto.getEmail(), e);
            throw new RuntimeException("Ошибка регистрации. Попробуйте позже.", e);
        } finally {
            em.close();
        }
    }

    /**
     * Аутентификация: проверка email + пароль.
     *
     * @return User если аутентификация успешна
     * @throws IllegalArgumentException при неверных данных
     */
    public User authenticate(String email, String password) {
        if (!ValidationUtil.isNotBlank(email) || !ValidationUtil.isNotBlank(password)) {
            throw new IllegalArgumentException("Введите email и пароль");
        }

        EntityManager em = HibernateUtil.createEntityManager();
        try {
            Optional<User> opt = userDao.findByEmail(em, email.trim());
            if (opt.isEmpty()) {
                throw new IllegalArgumentException("Неверный email или пароль");
            }

            User user = opt.get();

            if (!user.isActive()) {
                throw new IllegalArgumentException("Аккаунт деактивирован");
            }
            if (user.isBlocked()) {
                throw new IllegalArgumentException("Аккаунт заблокирован администратором");
            }
            if (!PasswordUtil.verify(password, user.getPasswordHash())) {
                throw new IllegalArgumentException("Неверный email или пароль");
            }

            logger.info("Вход в систему: {}", user.getEmail());
            auditService.log(user, "LOGIN", "USER", user.getId(), null, null);
            return user;
        } finally {
            em.close();
        }
    }

    /**
     * Получить пользователя по ID.
     */
    public Optional<User> findById(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return userDao.findById(em, id);
        } finally {
            em.close();
        }
    }

    /**
     * Обновление профиля пользователя.
     */
    public void updateProfile(Long userId, String fullName, String phone, String avatarUrl) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = userDao.findById(em, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            String old = user.getFullName();
            if (ValidationUtil.isNotBlank(fullName)) user.setFullName(fullName.trim());
            if (phone != null) user.setPhone(phone.trim());
            if (avatarUrl != null) user.setAvatarUrl(avatarUrl.trim());

            userDao.update(em, user);
            tx.commit();

            auditService.log(user, "UPDATE_PROFILE", "USER", userId, old, user.getFullName());
            logger.info("Профиль обновлён: userId={}", userId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка обновления профиля: userId={}", userId, e);
            throw new RuntimeException("Ошибка обновления профиля", e);
        } finally {
            em.close();
        }
    }

    /**
     * Изменить пароль пользователя.
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Новый пароль должен содержать минимум 6 символов");
        }

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = userDao.findById(em, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            if (!PasswordUtil.verify(oldPassword, user.getPasswordHash())) {
                throw new IllegalArgumentException("Неверный текущий пароль");
            }

            user.setPasswordHash(PasswordUtil.hash(newPassword));
            userDao.update(em, user);
            tx.commit();

            auditService.log(user, "CHANGE_PASSWORD", "USER", userId, null, null);
            logger.info("Пароль изменён: userId={}", userId);
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка смены пароля: userId={}", userId, e);
            throw new RuntimeException("Ошибка смены пароля", e);
        } finally {
            em.close();
        }
    }

    /**
     * Деактивация аккаунта (не физическое удаление).
     */
    public void deactivateAccount(Long userId, User requestor) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = userDao.findById(em, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            user.setActive(false);
            userDao.update(em, user);
            tx.commit();

            auditService.log(requestor, "DEACTIVATE_ACCOUNT", "USER", userId, "active", "inactive");
            logger.info("Аккаунт деактивирован: userId={}", userId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка деактивации аккаунта", e);
        } finally {
            em.close();
        }
    }

    // ===== Методы для ADMIN =====

    public List<User> findAll(int page, int pageSize) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            int offset = (page - 1) * pageSize;
            return userDao.findAll(em, offset, pageSize);
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return userDao.countAll(em);
        } finally {
            em.close();
        }
    }

    /**
     * Блокировка/разблокировка пользователя (только ADMIN).
     */
    public void setBlocked(Long userId, boolean blocked, User admin) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            User user = userDao.findById(em, userId)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
            String oldState = user.isBlocked() ? "blocked" : "active";
            user.setBlocked(blocked);
            userDao.update(em, user);
            tx.commit();

            String action = blocked ? "BLOCK_USER" : "UNBLOCK_USER";
            auditService.log(admin, action, "USER", userId, oldState, blocked ? "blocked" : "active");
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка изменения статуса блокировки", e);
        } finally {
            em.close();
        }
    }
}
