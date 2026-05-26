package com.realestate.dao;

import com.realestate.entity.Transaction;
import com.realestate.entity.TransactionStatus;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * DAO для сделок купли-продажи.
 */
public class TransactionDao extends AbstractDao<Transaction, Long> {

    @Override
    public Optional<Transaction> findById(EntityManager em, Long id) {
        Transaction t = em.find(Transaction.class, id);
        return Optional.ofNullable(t);
    }

    /**
     * История сделок покупателя.
     */
    public List<Transaction> findByBuyer(EntityManager em, Long buyerId) {
        return em.createQuery(
                "SELECT t FROM Transaction t " +
                "LEFT JOIN FETCH t.property p " +
                "LEFT JOIN FETCH p.seller " +
                "WHERE t.buyer.id = :buyerId " +
                "ORDER BY t.createdAt DESC",
                Transaction.class)
                .setParameter("buyerId", buyerId)
                .getResultList();
    }

    /**
     * Предложения о покупке для объявлений продавца.
     */
    public List<Transaction> findBySellerProperties(EntityManager em, Long sellerId) {
        return em.createQuery(
                "SELECT t FROM Transaction t " +
                "LEFT JOIN FETCH t.property p " +
                "LEFT JOIN FETCH t.buyer " +
                "WHERE p.seller.id = :sellerId " +
                "ORDER BY t.createdAt DESC",
                Transaction.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    /**
     * Проверить, есть ли уже активное предложение от покупателя на данное объявление.
     */
    public boolean hasActivePending(EntityManager em, Long propertyId, Long buyerId) {
        Long count = em.createQuery(
                "SELECT COUNT(t) FROM Transaction t " +
                "WHERE t.property.id = :propertyId AND t.buyer.id = :buyerId AND t.status = :status",
                Long.class)
                .setParameter("propertyId", propertyId)
                .setParameter("buyerId", buyerId)
                .setParameter("status", TransactionStatus.PENDING)
                .getSingleResult();
        return count > 0;
    }

    /**
     * Все сделки (для админа).
     */
    public List<Transaction> findAll(EntityManager em, int offset, int limit) {
        return em.createQuery(
                "SELECT t FROM Transaction t " +
                "LEFT JOIN FETCH t.property LEFT JOIN FETCH t.buyer " +
                "ORDER BY t.createdAt DESC",
                Transaction.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public long countAll(EntityManager em) {
        return em.createQuery("SELECT COUNT(t) FROM Transaction t", Long.class).getSingleResult();
    }
}
