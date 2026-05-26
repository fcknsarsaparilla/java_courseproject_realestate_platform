package com.realestate.service;

import com.realestate.dao.AuditLogDao;
import com.realestate.entity.AuditLog;
import com.realestate.entity.User;
import com.realestate.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;

/**
 * Сервис аудита — логирует все значимые действия в таблицу audit_log.
 */
public class AuditService {

    private static final Logger logger = LogManager.getLogger(AuditService.class);
    private final AuditLogDao auditLogDao = new AuditLogDao();

    /**
     * Записать событие аудита. Выполняется в собственной транзакции
     * (чтобы запись аудита не откатывалась при ошибке в основной транзакции).
     */
    public void log(User user, String action, String entityType, Long entityId,
                    String oldValue, String newValue) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            AuditLog entry = new AuditLog(user, action, entityType, entityId, oldValue, newValue);
            auditLogDao.save(em, entry);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка записи в audit_log: action={}, entity={}/{}", action, entityType, entityId, e);
        } finally {
            em.close();
        }
    }

    /**
     * Получить все записи аудита с пагинацией (для ADMIN).
     */
    public List<AuditLog> findAll(int page, int pageSize) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            int offset = (page - 1) * pageSize;
            return auditLogDao.findAll(em, offset, pageSize);
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return auditLogDao.countAll(em);
        } finally {
            em.close();
        }
    }
}
