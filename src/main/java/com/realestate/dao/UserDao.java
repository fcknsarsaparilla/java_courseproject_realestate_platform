package com.realestate.dao;

import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;

import java.util.List;
import java.util.Optional;

/**
 * DAO для работы с сущностью User.
 */
public class UserDao extends AbstractDao<User, Long> {

    @Override
    public Optional<User> findById(EntityManager em, Long id) {
        User user = em.find(User.class, id);
        return Optional.ofNullable(user);
    }

    /**
     * Найти пользователя по email (без учёта регистра).
     */
    public Optional<User> findByEmail(EntityManager em, String email) {
        try {
            TypedQuery<User> query = em.createQuery(
                    "SELECT u FROM User u WHERE LOWER(u.email) = LOWER(:email)", User.class);
            query.setParameter("email", email);
            return Optional.of(query.getSingleResult());
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    /**
     * Проверить, существует ли пользователь с данным email.
     */
    public boolean existsByEmail(EntityManager em, String email) {
        Long count = em.createQuery(
                "SELECT COUNT(u) FROM User u WHERE LOWER(u.email) = LOWER(:email)", Long.class)
                .setParameter("email", email)
                .getSingleResult();
        return count > 0;
    }

    /**
     * Получить всех пользователей (для админ-панели).
     */
    public List<User> findAll(EntityManager em, int offset, int limit) {
        return em.createQuery("SELECT u FROM User u ORDER BY u.createdAt DESC", User.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Получить количество всех пользователей.
     */
    public long countAll(EntityManager em) {
        return em.createQuery("SELECT COUNT(u) FROM User u", Long.class).getSingleResult();
    }

    /**
     * Найти всех пользователей с определённой ролью.
     */
    public List<User> findByRole(EntityManager em, UserRole role) {
        return em.createQuery("SELECT u FROM User u WHERE u.role = :role ORDER BY u.fullName", User.class)
                .setParameter("role", role)
                .getResultList();
    }
}
