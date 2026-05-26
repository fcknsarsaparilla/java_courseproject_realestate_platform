package com.realestate.util;

import com.realestate.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Утилита для управления EntityManagerFactory (Hibernate).
 * Инициализируется через AppContextListener при старте приложения.
 */
public final class HibernateUtil {

    private static final Logger logger = LogManager.getLogger(HibernateUtil.class);
    private static EntityManagerFactory emf;

    private HibernateUtil() {}

    /**
     * Инициализация EntityManagerFactory из persistence.xml (persistence unit "realestate").
     */
    public static synchronized void init() {
        if (emf == null || !emf.isOpen()) {
            logger.info("Инициализация Hibernate EntityManagerFactory...");
            emf = Persistence.createEntityManagerFactory("realestate");
            logger.info("Hibernate инициализирован успешно");
        }
    }

    /**
     * Получить EntityManagerFactory.
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            throw new IllegalStateException("EntityManagerFactory не инициализирован. Вызовите HibernateUtil.init() при старте приложения.");
        }
        return emf;
    }

    /**
     * Создать новый EntityManager для текущего потока.
     */
    public static EntityManager createEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Закрыть EntityManagerFactory при завершении приложения.
     */
    public static synchronized void shutdown() {
        if (emf != null && emf.isOpen()) {
            logger.info("Закрытие Hibernate EntityManagerFactory...");
            emf.close();
            logger.info("Hibernate закрыт");
        }
    }
}
