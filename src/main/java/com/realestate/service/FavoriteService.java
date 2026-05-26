package com.realestate.service;

import com.realestate.dao.FavoriteDao;
import com.realestate.dao.PropertyDao;
import com.realestate.entity.Favorite;
import com.realestate.entity.FavoriteId;
import com.realestate.entity.Property;
import com.realestate.entity.User;
import com.realestate.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Сервис управления избранными объявлениями.
 */
public class FavoriteService {

    private static final Logger logger = LogManager.getLogger(FavoriteService.class);
    private final FavoriteDao favoriteDao = new FavoriteDao();
    private final PropertyDao propertyDao = new PropertyDao();

    /**
     * Добавить объявление в избранное.
     */
    public void addToFavorites(User user, Long propertyId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            // Проверка: уже в избранном?
            if (favoriteDao.isFavorite(em, user.getId(), propertyId)) {
                tx.rollback();
                return; // Идемпотентно — не ошибка
            }

            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            Favorite favorite = new Favorite(user, property);
            favoriteDao.save(em, favorite);
            tx.commit();

            logger.debug("Добавлено в избранное: userId={}, propertyId={}", user.getId(), propertyId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка добавления в избранное", e);
            throw new RuntimeException("Ошибка добавления в избранное", e);
        } finally {
            em.close();
        }
    }

    /**
     * Удалить объявление из избранного.
     */
    public void removeFromFavorites(User user, Long propertyId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            favoriteDao.deleteByUserAndProperty(em, user.getId(), propertyId);
            tx.commit();
            logger.debug("Удалено из избранного: userId={}, propertyId={}", user.getId(), propertyId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка удаления из избранного", e);
        } finally {
            em.close();
        }
    }

    /**
     * Получить все избранные объявления пользователя.
     */
    public List<Property> getFavorites(Long userId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return favoriteDao.findPropertiesByUserId(em, userId);
        } finally {
            em.close();
        }
    }

    /**
     * Проверить, является ли объявление избранным для данного пользователя.
     */
    public boolean isFavorite(Long userId, Long propertyId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return favoriteDao.isFavorite(em, userId, propertyId);
        } finally {
            em.close();
        }
    }
}
