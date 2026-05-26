package com.realestate.dao;

import com.realestate.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Optional;

/**
 * Абстрактный базовый DAO с EntityManager.
 * Сервисный слой управляет транзакциями вручную через EntityTransaction.
 */
public abstract class AbstractDao<T, ID> {

    protected final Logger logger = LogManager.getLogger(getClass());

    /** Получить текущий EntityManager */
    protected EntityManager em() {
        return HibernateUtil.createEntityManager();
    }

    /**
     * Сохранить новую сущность внутри существующей транзакции.
     */
    public T save(EntityManager em, T entity) {
        em.persist(entity);
        return entity;
    }

    /**
     * Обновить сущность внутри существующей транзакции.
     */
    public T update(EntityManager em, T entity) {
        return em.merge(entity);
    }

    /**
     * Удалить сущность внутри существующей транзакции.
     */
    public void delete(EntityManager em, T entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    /**
     * Найти по ID.
     */
    public abstract Optional<T> findById(EntityManager em, ID id);
}
