package com.realestate.service;

import com.realestate.dao.PropertyDao;
import com.realestate.dao.TransactionDao;
import com.realestate.entity.*;
import com.realestate.util.HibernateUtil;
import com.realestate.util.ValidationUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Сервис управления сделками купли-продажи.
 * При принятии сделки объявление автоматически переходит в статус SOLD.
 */
public class TransactionService {

    private static final Logger logger = LogManager.getLogger(TransactionService.class);
    private final TransactionDao transactionDao = new TransactionDao();
    private final PropertyDao propertyDao = new PropertyDao();
    private final AuditService auditService = new AuditService();

    /**
     * Покупатель отправляет предложение о покупке.
     */
    public Transaction createOffer(User buyer, Long propertyId, BigDecimal offeredPrice, String message) {
        if (!ValidationUtil.isPositive(offeredPrice)) {
            throw new IllegalArgumentException("Предлагаемая цена должна быть больше 0");
        }

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            if (!property.isActive() || property.isSold()) {
                throw new IllegalArgumentException("Объявление недоступно для покупки");
            }

            // Нельзя покупать своё объявление
            if (property.getSeller().getId().equals(buyer.getId())) {
                throw new IllegalArgumentException("Нельзя сделать предложение на собственное объявление");
            }

            // Проверить: нет активного ожидающего предложения
            if (transactionDao.hasActivePending(em, propertyId, buyer.getId())) {
                throw new IllegalArgumentException("У вас уже есть активное предложение по данному объявлению");
            }

            Transaction transaction = new Transaction(property, buyer, offeredPrice, message);
            transactionDao.save(em, transaction);
            tx.commit();

            auditService.log(buyer, "CREATE_OFFER", "TRANSACTION", transaction.getId(),
                    null, "property=" + propertyId + ", price=" + offeredPrice);
            logger.info("Предложение создано: id={}, buyer={}, property={}, price={}",
                    transaction.getId(), buyer.getEmail(), propertyId, offeredPrice);
            return transaction;
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка создания предложения", e);
            throw new RuntimeException("Ошибка создания предложения", e);
        } finally {
            em.close();
        }
    }

    /**
     * Продавец принимает предложение.
     * При принятии: объявление деактивируется и помечается как SOLD,
     * все остальные предложения по этому объявлению отклоняются.
     */
    public void acceptOffer(Long transactionId, User seller) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Transaction transaction = transactionDao.findById(em, transactionId)
                    .orElseThrow(() -> new IllegalArgumentException("Сделка не найдена"));

            validateSellerAccess(transaction, seller);

            if (transaction.getStatus() != TransactionStatus.PENDING) {
                throw new IllegalArgumentException("Данное предложение уже обработано");
            }

            // Принять сделку
            transaction.setStatus(TransactionStatus.ACCEPTED);
            transactionDao.update(em, transaction);

            // Деактивировать объявление (SOLD)
            Property property = transaction.getProperty();
            property.setActive(false);
            property.setSold(true);
            propertyDao.update(em, property);

            // Отклонить все остальные PENDING-предложения по этому объявлению
            em.createQuery(
                    "UPDATE Transaction t SET t.status = :rejected " +
                    "WHERE t.property.id = :propertyId AND t.id <> :txId AND t.status = :pending")
                    .setParameter("rejected", TransactionStatus.REJECTED)
                    .setParameter("propertyId", property.getId())
                    .setParameter("txId", transactionId)
                    .setParameter("pending", TransactionStatus.PENDING)
                    .executeUpdate();

            tx.commit();

            auditService.log(seller, "ACCEPT_OFFER", "TRANSACTION", transactionId,
                    TransactionStatus.PENDING.name(), TransactionStatus.ACCEPTED.name());
            logger.info("Предложение принято: txId={}, seller={}, property={}",
                    transactionId, seller.getEmail(), property.getId());
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка принятия предложения: txId={}", transactionId, e);
            throw new RuntimeException("Ошибка принятия предложения", e);
        } finally {
            em.close();
        }
    }

    /**
     * Продавец отклоняет предложение.
     */
    public void rejectOffer(Long transactionId, User seller) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Transaction transaction = transactionDao.findById(em, transactionId)
                    .orElseThrow(() -> new IllegalArgumentException("Сделка не найдена"));

            validateSellerAccess(transaction, seller);

            if (transaction.getStatus() != TransactionStatus.PENDING) {
                throw new IllegalArgumentException("Данное предложение уже обработано");
            }

            transaction.setStatus(TransactionStatus.REJECTED);
            transactionDao.update(em, transaction);
            tx.commit();

            auditService.log(seller, "REJECT_OFFER", "TRANSACTION", transactionId,
                    TransactionStatus.PENDING.name(), TransactionStatus.REJECTED.name());
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка отклонения предложения", e);
        } finally {
            em.close();
        }
    }

    /**
     * Покупатель отменяет предложение.
     */
    public void cancelOffer(Long transactionId, User buyer) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Transaction transaction = transactionDao.findById(em, transactionId)
                    .orElseThrow(() -> new IllegalArgumentException("Сделка не найдена"));

            if (!transaction.getBuyer().getId().equals(buyer.getId())) {
                throw new IllegalArgumentException("Нет прав для отмены данного предложения");
            }
            if (transaction.getStatus() != TransactionStatus.PENDING) {
                throw new IllegalArgumentException("Отменить можно только ожидающее предложение");
            }

            transaction.setStatus(TransactionStatus.CANCELLED);
            transactionDao.update(em, transaction);
            tx.commit();

            auditService.log(buyer, "CANCEL_OFFER", "TRANSACTION", transactionId,
                    TransactionStatus.PENDING.name(), TransactionStatus.CANCELLED.name());
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка отмены предложения", e);
        } finally {
            em.close();
        }
    }

    public List<Transaction> findByBuyer(Long buyerId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return transactionDao.findByBuyer(em, buyerId);
        } finally {
            em.close();
        }
    }

    public List<Transaction> findBySellerProperties(Long sellerId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return transactionDao.findBySellerProperties(em, sellerId);
        } finally {
            em.close();
        }
    }

    public Optional<Transaction> findById(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return transactionDao.findById(em, id);
        } finally {
            em.close();
        }
    }

    public List<Transaction> findAll(int page, int pageSize) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return transactionDao.findAll(em, (page - 1) * pageSize, pageSize);
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return transactionDao.countAll(em);
        } finally {
            em.close();
        }
    }

    private void validateSellerAccess(Transaction transaction, User seller) {
        if (!transaction.getProperty().getSeller().getId().equals(seller.getId())
                && seller.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Нет прав для управления данной сделкой");
        }
    }
}
