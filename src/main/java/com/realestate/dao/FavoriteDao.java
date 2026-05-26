package com.realestate.dao;

import com.realestate.entity.Favorite;
import com.realestate.entity.FavoriteId;
import com.realestate.entity.Property;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * DAO для работы с избранными объявлениями.
 */
public class FavoriteDao extends AbstractDao<Favorite, FavoriteId> {

    @Override
    public Optional<Favorite> findById(EntityManager em, FavoriteId id) {
        Favorite f = em.find(Favorite.class, id);
        return Optional.ofNullable(f);
    }

    /**
     * Получить все избранные объявления пользователя.
     */
    public List<Property> findPropertiesByUserId(EntityManager em, Long userId) {
        return em.createQuery(
                "SELECT f.property FROM Favorite f " +
                "LEFT JOIN FETCH f.property.seller " +
                "WHERE f.user.id = :userId " +
                "ORDER BY f.createdAt DESC",
                Property.class)
                .setParameter("userId", userId)
                .getResultList();
    }

    /**
     * Проверить, добавлено ли объявление в избранное у пользователя.
     */
    public boolean isFavorite(EntityManager em, Long userId, Long propertyId) {
        Long count = em.createQuery(
                "SELECT COUNT(f) FROM Favorite f WHERE f.user.id = :userId AND f.property.id = :propertyId",
                Long.class)
                .setParameter("userId", userId)
                .setParameter("propertyId", propertyId)
                .getSingleResult();
        return count > 0;
    }

    /**
     * Удалить из избранного по userId и propertyId.
     */
    public void deleteByUserAndProperty(EntityManager em, Long userId, Long propertyId) {
        em.createQuery(
                "DELETE FROM Favorite f WHERE f.user.id = :userId AND f.property.id = :propertyId")
                .setParameter("userId", userId)
                .setParameter("propertyId", propertyId)
                .executeUpdate();
    }
}
