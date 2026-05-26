package com.realestate.dao;

import com.realestate.entity.AuditLog;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

/**
 * DAO для журнала аудита.
 */
public class AuditLogDao extends AbstractDao<AuditLog, Long> {

    @Override
    public Optional<AuditLog> findById(EntityManager em, Long id) {
        return Optional.ofNullable(em.find(AuditLog.class, id));
    }

    /**
     * Получить все записи аудита с пагинацией.
     */
    public List<AuditLog> findAll(EntityManager em, int offset, int limit) {
        return em.createQuery(
                "SELECT al FROM AuditLog al LEFT JOIN FETCH al.user ORDER BY al.timestamp DESC",
                AuditLog.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    /**
     * Записи аудита по сущности.
     */
    public List<AuditLog> findByEntity(EntityManager em, String entityType, Long entityId) {
        return em.createQuery(
                "SELECT al FROM AuditLog al " +
                "WHERE al.entityType = :entityType AND al.entityId = :entityId " +
                "ORDER BY al.timestamp DESC",
                AuditLog.class)
                .setParameter("entityType", entityType)
                .setParameter("entityId", entityId)
                .getResultList();
    }

    public long countAll(EntityManager em) {
        return em.createQuery("SELECT COUNT(al) FROM AuditLog al", Long.class).getSingleResult();
    }
}
