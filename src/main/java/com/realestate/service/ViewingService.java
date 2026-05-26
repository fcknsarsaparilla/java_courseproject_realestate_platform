package com.realestate.service;

import com.realestate.dao.PropertyDao;
import com.realestate.dao.ViewingRequestDao;
import com.realestate.entity.*;
import com.realestate.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Сервис бронирования просмотров объектов недвижимости.
 * Рабочее время: 10:00–19:00, интервал 30 минут.
 */
public class ViewingService {

    private static final Logger logger = LogManager.getLogger(ViewingService.class);
    private static final LocalTime WORK_START = LocalTime.of(10, 0);
    private static final LocalTime WORK_END = LocalTime.of(19, 0);

    private final ViewingRequestDao viewingDao = new ViewingRequestDao();
    private final PropertyDao propertyDao = new PropertyDao();
    private final AuditService auditService = new AuditService();

    /**
     * Создать запрос на просмотр.
     * Проверяет: рабочее время, интервал 30 мин, незанятость слота.
     */
    public ViewingRequest requestViewing(User buyer, Long propertyId, ZonedDateTime datetime) {
        // Валидация времени
        validateDateTime(datetime);

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            if (!property.isActive() || property.isSold()) {
                throw new IllegalArgumentException("Объявление недоступно для просмотра");
            }

            // Нельзя бронировать просмотр своего объявления
            if (property.getSeller().getId().equals(buyer.getId())) {
                throw new IllegalArgumentException("Нельзя бронировать просмотр собственного объявления");
            }

            // Проверка занятости временного слота
            if (viewingDao.isTimeSlotTaken(em, propertyId, datetime)) {
                throw new IllegalArgumentException("Выбранное время уже занято. Пожалуйста, выберите другое.");
            }

            ViewingRequest vr = new ViewingRequest(property, buyer, datetime);
            viewingDao.save(em, vr);
            tx.commit();

            auditService.log(buyer, "REQUEST_VIEWING", "VIEWING", vr.getId(),
                    null, "propertyId=" + propertyId + ", time=" + datetime);
            logger.info("Запрос на просмотр создан: id={}, buyer={}, property={}",
                    vr.getId(), buyer.getEmail(), propertyId);
            return vr;
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка создания запроса просмотра", e);
            throw new RuntimeException("Ошибка создания запроса просмотра", e);
        } finally {
            em.close();
        }
    }

    /**
     * Продавец подтверждает или отклоняет запрос.
     */
    public void respondToViewing(Long viewingId, User seller, boolean confirm, String comment) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ViewingRequest vr = viewingDao.findById(em, viewingId)
                    .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));

            // Проверить, что продавец является владельцем объявления
            if (!vr.getProperty().getSeller().getId().equals(seller.getId())
                    && seller.getRole() != UserRole.ADMIN) {
                throw new IllegalArgumentException("Нет прав для ответа на данный запрос");
            }

            if (vr.getStatus() != ViewingStatus.REQUESTED) {
                throw new IllegalArgumentException("Запрос уже обработан");
            }

            vr.setStatus(confirm ? ViewingStatus.CONFIRMED : ViewingStatus.REJECTED);
            vr.setSellerComment(comment);
            viewingDao.update(em, vr);
            tx.commit();

            String action = confirm ? "CONFIRM_VIEWING" : "REJECT_VIEWING";
            auditService.log(seller, action, "VIEWING", viewingId,
                    ViewingStatus.REQUESTED.name(), vr.getStatus().name());
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка обработки запроса просмотра", e);
        } finally {
            em.close();
        }
    }

    /**
     * Покупатель отменяет запрос.
     */
    public void cancelViewing(Long viewingId, User buyer) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            ViewingRequest vr = viewingDao.findById(em, viewingId)
                    .orElseThrow(() -> new IllegalArgumentException("Запрос не найден"));

            if (!vr.getBuyer().getId().equals(buyer.getId())) {
                throw new IllegalArgumentException("Нет прав для отмены данного запроса");
            }
            if (vr.getStatus() == ViewingStatus.COMPLETED || vr.getStatus() == ViewingStatus.CANCELED) {
                throw new IllegalArgumentException("Нельзя отменить завершённый или уже отменённый запрос");
            }

            vr.setStatus(ViewingStatus.CANCELED);
            viewingDao.update(em, vr);
            tx.commit();

            auditService.log(buyer, "CANCEL_VIEWING", "VIEWING", viewingId,
                    ViewingStatus.REQUESTED.name(), ViewingStatus.CANCELED.name());
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка отмены запроса просмотра", e);
        } finally {
            em.close();
        }
    }

    public List<ViewingRequest> findByBuyer(Long buyerId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return viewingDao.findByBuyer(em, buyerId);
        } finally {
            em.close();
        }
    }

    public List<ViewingRequest> findBySellerProperties(Long sellerId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return viewingDao.findBySellerProperties(em, sellerId);
        } finally {
            em.close();
        }
    }

    public Optional<ViewingRequest> findById(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return viewingDao.findById(em, id);
        } finally {
            em.close();
        }
    }

    public List<ViewingRequest> findAll(int page, int pageSize) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return viewingDao.findAll(em, (page - 1) * pageSize, pageSize);
        } finally {
            em.close();
        }
    }

    /**
     * Валидация даты/времени: рабочие часы 10:00–19:00, интервал кратен 30 мин.
     */
    private void validateDateTime(ZonedDateTime datetime) {
        if (datetime == null) throw new IllegalArgumentException("Укажите дату и время");
        if (datetime.isBefore(ZonedDateTime.now())) {
            throw new IllegalArgumentException("Нельзя забронировать просмотр в прошлом");
        }

        DayOfWeek day = datetime.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Просмотры доступны только в рабочие дни (пн–пт)");
        }

        LocalTime time = datetime.toLocalTime();
        if (time.isBefore(WORK_START) || time.isAfter(WORK_END.minusMinutes(30))) {
            throw new IllegalArgumentException("Рабочее время для просмотров: 10:00–19:00");
        }

        // Интервал должен быть кратен 30 минутам
        if (datetime.getMinute() % 30 != 0) {
            throw new IllegalArgumentException("Время должно быть кратно 30 минутам (например: 10:00, 10:30)");
        }
    }
}
