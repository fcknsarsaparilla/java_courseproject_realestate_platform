package com.realestate.dao;

import com.realestate.entity.ViewingRequest;
import com.realestate.entity.ViewingStatus;
import jakarta.persistence.EntityManager;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * DAO для бронирований просмотров.
 */
public class ViewingRequestDao extends AbstractDao<ViewingRequest, Long> {

    @Override
    public Optional<ViewingRequest> findById(EntityManager em, Long id) {
        ViewingRequest vr = em.find(ViewingRequest.class, id);
        return Optional.ofNullable(vr);
    }

    /**
     * История бронирований покупателя.
     */
    public List<ViewingRequest> findByBuyer(EntityManager em, Long buyerId) {
        return em.createQuery(
                "SELECT vr FROM ViewingRequest vr " +
                "LEFT JOIN FETCH vr.property " +
                "WHERE vr.buyer.id = :buyerId " +
                "ORDER BY vr.createdAt DESC",
                ViewingRequest.class)
                .setParameter("buyerId", buyerId)
                .getResultList();
    }

    /**
     * Все запросы на просмотр для конкретного объявления (для продавца).
     */
    public List<ViewingRequest> findByProperty(EntityManager em, Long propertyId) {
        return em.createQuery(
                "SELECT vr FROM ViewingRequest vr " +
                "LEFT JOIN FETCH vr.buyer " +
                "WHERE vr.property.id = :propertyId " +
                "ORDER BY vr.preferredDatetime ASC",
                ViewingRequest.class)
                .setParameter("propertyId", propertyId)
                .getResultList();
    }

    /**
     * Все запросы для объявлений продавца.
     */
    public List<ViewingRequest> findBySellerProperties(EntityManager em, Long sellerId) {
        return em.createQuery(
                "SELECT vr FROM ViewingRequest vr " +
                "LEFT JOIN FETCH vr.property p " +
                "LEFT JOIN FETCH vr.buyer " +
                "WHERE p.seller.id = :sellerId " +
                "ORDER BY vr.createdAt DESC",
                ViewingRequest.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    /**
     * Проверить, занято ли указанное время для данного объявления.
     * Блокирует +/- 30 минут от выбранного времени.
     */
    public boolean isTimeSlotTaken(EntityManager em, Long propertyId, ZonedDateTime dateTime) {
        ZonedDateTime start = dateTime.minusMinutes(29);
        ZonedDateTime end = dateTime.plusMinutes(29);
        Long count = em.createQuery(
                "SELECT COUNT(vr) FROM ViewingRequest vr " +
                "WHERE vr.property.id = :propertyId " +
                "AND vr.preferredDatetime BETWEEN :start AND :end " +
                "AND vr.status IN ('REQUESTED', 'CONFIRMED')",
                Long.class)
                .setParameter("propertyId", propertyId)
                .setParameter("start", start)
                .setParameter("end", end)
                .getSingleResult();
        return count > 0;
    }

    /**
     * Все бронирования (для админа).
     */
    public List<ViewingRequest> findAll(EntityManager em, int offset, int limit) {
        return em.createQuery(
                "SELECT vr FROM ViewingRequest vr " +
                "LEFT JOIN FETCH vr.property LEFT JOIN FETCH vr.buyer " +
                "ORDER BY vr.createdAt DESC",
                ViewingRequest.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }
}
