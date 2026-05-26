package com.realestate.dao;

import com.realestate.dto.PropertySearchDto;
import com.realestate.entity.Property;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO для работы с объявлениями недвижимости.
 * Поиск реализован через JPQL с динамическими условиями.
 */
public class PropertyDao extends AbstractDao<Property, Long> {

    @Override
    public Optional<Property> findById(EntityManager em, Long id) {
        Property p = em.find(Property.class, id);
        return Optional.ofNullable(p);
    }

    /**
     * Расширенный поиск с фильтрами и пагинацией.
     * Использует LIKE для полнотекстового поиска (совместимо без PostgreSQL FTS через JPQL).
     */
    public List<Property> search(EntityManager em, PropertySearchDto dto) {
        String jpql = buildSearchJpql(dto, false);
        TypedQuery<Property> query = em.createQuery(jpql, Property.class);
        applySearchParams(query, dto);
        query.setFirstResult(dto.getOffset());
        query.setMaxResults(dto.getPageSize());
        return query.getResultList();
    }

    /**
     * Общее количество найденных объявлений (для пагинации).
     */
    public long countSearch(EntityManager em, PropertySearchDto dto) {
        String jpql = buildSearchJpql(dto, true);
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        applySearchParams(query, dto);
        return query.getSingleResult();
    }

    /**
     * Объявления конкретного продавца.
     */
    public List<Property> findBySeller(EntityManager em, Long sellerId) {
        return em.createQuery(
                "SELECT p FROM Property p WHERE p.seller.id = :sellerId ORDER BY p.createdAt DESC",
                Property.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    /**
     * Объявления продавца (только активные).
     */
    public List<Property> findActivesBySeller(EntityManager em, Long sellerId) {
        return em.createQuery(
                "SELECT p FROM Property p WHERE p.seller.id = :sellerId AND p.active = true ORDER BY p.createdAt DESC",
                Property.class)
                .setParameter("sellerId", sellerId)
                .getResultList();
    }

    /**
     * Все объявления (для админа).
     */
    public List<Property> findAll(EntityManager em, int offset, int limit) {
        return em.createQuery(
                "SELECT p FROM Property p LEFT JOIN FETCH p.seller ORDER BY p.createdAt DESC",
                Property.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    public long countAll(EntityManager em) {
        return em.createQuery("SELECT COUNT(p) FROM Property p", Long.class).getSingleResult();
    }

    // ===== Вспомогательные методы для динамического построения JPQL =====

    private String buildSearchJpql(PropertySearchDto dto, boolean countOnly) {
        StringBuilder sb = new StringBuilder();

        if (countOnly) {
            sb.append("SELECT COUNT(p) FROM Property p LEFT JOIN p.seller s WHERE p.active = true AND p.sold = false");
        } else {
            sb.append("SELECT p FROM Property p LEFT JOIN FETCH p.seller s WHERE p.active = true AND p.sold = false");
        }

        if (dto.getQuery() != null && !dto.getQuery().isBlank()) {
            sb.append(" AND (LOWER(p.title) LIKE LOWER(:query) OR LOWER(p.description) LIKE LOWER(:query) OR LOWER(p.city) LIKE LOWER(:query))");
        }
        if (dto.getCity() != null && !dto.getCity().isBlank()) {
            sb.append(" AND LOWER(p.city) LIKE LOWER(:city)");
        }
        if (dto.getType() != null) {
            sb.append(" AND p.propertyType = :type");
        }
        if (dto.getMinPrice() != null) {
            sb.append(" AND p.price >= :minPrice");
        }
        if (dto.getMaxPrice() != null) {
            sb.append(" AND p.price <= :maxPrice");
        }
        if (dto.getMinArea() != null) {
            sb.append(" AND p.area >= :minArea");
        }
        if (dto.getMaxArea() != null) {
            sb.append(" AND p.area <= :maxArea");
        }
        if (dto.getRooms() != null) {
            sb.append(" AND p.rooms = :rooms");
        }

        if (!countOnly) {
            // Сортировка
            String sort = dto.getSortBy();
            if ("price_asc".equals(sort)) {
                sb.append(" ORDER BY p.price ASC");
            } else if ("price_desc".equals(sort)) {
                sb.append(" ORDER BY p.price DESC");
            } else if ("date_asc".equals(sort)) {
                sb.append(" ORDER BY p.createdAt ASC");
            } else {
                sb.append(" ORDER BY p.createdAt DESC"); // По умолчанию — новые первыми
            }
        }

        return sb.toString();
    }

    private <T> void applySearchParams(TypedQuery<T> query, PropertySearchDto dto) {
        if (dto.getQuery() != null && !dto.getQuery().isBlank()) {
            query.setParameter("query", "%" + dto.getQuery() + "%");
        }
        if (dto.getCity() != null && !dto.getCity().isBlank()) {
            query.setParameter("city", "%" + dto.getCity() + "%");
        }
        if (dto.getType() != null) {
            query.setParameter("type", dto.getType());
        }
        if (dto.getMinPrice() != null) {
            query.setParameter("minPrice", dto.getMinPrice());
        }
        if (dto.getMaxPrice() != null) {
            query.setParameter("maxPrice", dto.getMaxPrice());
        }
        if (dto.getMinArea() != null) {
            query.setParameter("minArea", dto.getMinArea());
        }
        if (dto.getMaxArea() != null) {
            query.setParameter("maxArea", dto.getMaxArea());
        }
        if (dto.getRooms() != null) {
            query.setParameter("rooms", dto.getRooms());
        }
    }
}
