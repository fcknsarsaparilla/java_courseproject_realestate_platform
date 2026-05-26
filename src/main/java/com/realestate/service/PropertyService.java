package com.realestate.service;

import com.realestate.dao.PropertyDao;
import com.realestate.dto.PropertySearchDto;
import com.realestate.dto.PropertySearchResult;
import com.realestate.entity.Property;
import com.realestate.entity.PropertyType;
import com.realestate.entity.User;
import com.realestate.entity.UserRole;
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
 * Сервис управления объявлениями недвижимости.
 */
public class PropertyService {

    private static final Logger logger = LogManager.getLogger(PropertyService.class);
    private final PropertyDao propertyDao = new PropertyDao();
    private final AuditService auditService = new AuditService();

    /**
     * Публикация нового объявления (только SELLER или ADMIN).
     */
    public Property create(User seller, String title, String description,
                           PropertyType type, String city, String address,
                           BigDecimal area, BigDecimal price, String currency,
                           Integer rooms, Integer floor, Integer totalFloors,
                           String[] photoUrls) {
        // Проверка прав
        if (seller.getRole() == UserRole.BUYER) {
            throw new IllegalArgumentException("Только продавцы могут публиковать объявления");
        }

        // Валидация
        if (!ValidationUtil.isNotBlank(title)) throw new IllegalArgumentException("Заголовок обязателен");
        if (type == null) throw new IllegalArgumentException("Укажите тип недвижимости");
        if (!ValidationUtil.isNotBlank(city)) throw new IllegalArgumentException("Город обязателен");
        if (!ValidationUtil.isNotBlank(address)) throw new IllegalArgumentException("Адрес обязателен");
        if (!ValidationUtil.isPositive(area)) throw new IllegalArgumentException("Площадь должна быть больше 0");
        if (!ValidationUtil.isPositive(price)) throw new IllegalArgumentException("Цена должна быть больше 0");

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();

            Property property = new Property();
            property.setSeller(seller);
            property.setTitle(title.trim());
            property.setDescription(description);
            property.setPropertyType(type);
            property.setCity(city.trim());
            property.setAddress(address.trim());
            property.setArea(area);
            property.setPrice(price);
            property.setCurrency(currency != null ? currency : "RUB");
            property.setRooms(rooms);
            property.setFloor(floor);
            property.setTotalFloors(totalFloors);
            if (photoUrls != null && photoUrls.length > 0) {
                property.setPhotoUrlArray(photoUrls);
            }

            propertyDao.save(em, property);
            tx.commit();

            auditService.log(seller, "CREATE", "PROPERTY", property.getId(), null, title);
            logger.info("Объявление создано: id={}, seller={}", property.getId(), seller.getEmail());
            return property;
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка создания объявления", e);
            throw new RuntimeException("Ошибка создания объявления", e);
        } finally {
            em.close();
        }
    }

    /**
     * Редактирование объявления (только владелец или ADMIN).
     */
    public Property update(Long propertyId, User requestor, String title, String description,
                           PropertyType type, String city, String address,
                           BigDecimal area, BigDecimal price, String currency,
                           Integer rooms, Integer floor, Integer totalFloors,
                           String[] photoUrls) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            // Проверка прав: владелец или Admin
            if (!property.getSeller().getId().equals(requestor.getId())
                    && requestor.getRole() != UserRole.ADMIN) {
                throw new IllegalArgumentException("Нет прав для редактирования данного объявления");
            }

            String oldTitle = property.getTitle();

            if (ValidationUtil.isNotBlank(title)) property.setTitle(title.trim());
            if (description != null) property.setDescription(description);
            if (type != null) property.setPropertyType(type);
            if (ValidationUtil.isNotBlank(city)) property.setCity(city.trim());
            if (ValidationUtil.isNotBlank(address)) property.setAddress(address.trim());
            if (ValidationUtil.isPositive(area)) property.setArea(area);
            if (ValidationUtil.isPositive(price)) property.setPrice(price);
            if (currency != null) property.setCurrency(currency);
            if (rooms != null) property.setRooms(rooms);
            if (floor != null) property.setFloor(floor);
            if (totalFloors != null) property.setTotalFloors(totalFloors);
            if (photoUrls != null) property.setPhotoUrlArray(photoUrls);

            propertyDao.update(em, property);
            tx.commit();

            auditService.log(requestor, "UPDATE", "PROPERTY", propertyId, oldTitle, property.getTitle());
            return property;
        } catch (IllegalArgumentException e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            logger.error("Ошибка редактирования объявления: id={}", propertyId, e);
            throw new RuntimeException("Ошибка редактирования объявления", e);
        } finally {
            em.close();
        }
    }

    /**
     * Деактивация объявления (скрыть от покупателей).
     */
    public void deactivate(Long propertyId, User requestor) {
        setActive(propertyId, requestor, false, "DEACTIVATE");
    }

    /**
     * Активация объявления.
     */
    public void activate(Long propertyId, User requestor) {
        setActive(propertyId, requestor, true, "ACTIVATE");
    }

    private void setActive(Long propertyId, User requestor, boolean active, String action) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            if (!property.getSeller().getId().equals(requestor.getId())
                    && requestor.getRole() != UserRole.ADMIN) {
                throw new IllegalArgumentException("Нет прав для изменения статуса объявления");
            }

            property.setActive(active);
            propertyDao.update(em, property);
            tx.commit();

            auditService.log(requestor, action, "PROPERTY", propertyId,
                    !active ? "active" : "inactive",
                    active ? "active" : "inactive");
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка изменения статуса объявления", e);
        } finally {
            em.close();
        }
    }

    /**
     * Hard-delete объявления (только ADMIN, при нарушении правил).
     */
    public void hardDelete(Long propertyId, User admin) {
        if (admin.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("Только администратор может полностью удалять объявления");
        }

        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Property property = propertyDao.findById(em, propertyId)
                    .orElseThrow(() -> new IllegalArgumentException("Объявление не найдено"));

            propertyDao.delete(em, property);
            tx.commit();

            auditService.log(admin, "HARD_DELETE", "PROPERTY", propertyId, property.getTitle(), null);
            logger.warn("Объявление удалено администратором: id={}", propertyId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw new RuntimeException("Ошибка удаления объявления", e);
        } finally {
            em.close();
        }
    }

    /**
     * Расширенный поиск с пагинацией.
     */
    public PropertySearchResult search(PropertySearchDto dto) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            List<Property> properties = propertyDao.search(em, dto);
            long total = propertyDao.countSearch(em, dto);
            return new PropertySearchResult(properties, total, dto.getPage(), dto.getPageSize());
        } finally {
            em.close();
        }
    }

    /**
     * Найти объявление по ID.
     */
    public Optional<Property> findById(Long id) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return propertyDao.findById(em, id);
        } finally {
            em.close();
        }
    }

    /**
     * Объявления продавца.
     */
    public List<Property> findBySeller(Long sellerId) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return propertyDao.findBySeller(em, sellerId);
        } finally {
            em.close();
        }
    }

    /**
     * Все объявления для ADMIN.
     */
    public List<Property> findAll(int page, int pageSize) {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            int offset = (page - 1) * pageSize;
            return propertyDao.findAll(em, offset, pageSize);
        } finally {
            em.close();
        }
    }

    public long countAll() {
        EntityManager em = HibernateUtil.createEntityManager();
        try {
            return propertyDao.countAll(em);
        } finally {
            em.close();
        }
    }
}
