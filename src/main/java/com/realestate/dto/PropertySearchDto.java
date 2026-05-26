package com.realestate.dto;

import com.realestate.entity.PropertyType;
import java.math.BigDecimal;

/**
 * DTO для параметров расширенного поиска объявлений.
 */
public class PropertySearchDto {

    private String query;           // Полнотекстовый поиск
    private String city;            // Фильтр по городу
    private PropertyType type;      // Тип недвижимости
    private BigDecimal minPrice;    // Минимальная цена
    private BigDecimal maxPrice;    // Максимальная цена
    private BigDecimal minArea;     // Минимальная площадь
    private BigDecimal maxArea;     // Максимальная площадь
    private Integer rooms;          // Количество комнат
    private String sortBy;          // price_asc | price_desc | date_desc | date_asc
    private int page = 1;           // Номер страницы (начиная с 1)
    private int pageSize = 10;      // Объявлений на страницу

    // ===== Геттеры / Сеттеры =====
    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public PropertyType getType() { return type; }
    public void setType(PropertyType type) { this.type = type; }

    public BigDecimal getMinPrice() { return minPrice; }
    public void setMinPrice(BigDecimal minPrice) { this.minPrice = minPrice; }

    public BigDecimal getMaxPrice() { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice) { this.maxPrice = maxPrice; }

    public BigDecimal getMinArea() { return minArea; }
    public void setMinArea(BigDecimal minArea) { this.minArea = minArea; }

    public BigDecimal getMaxArea() { return maxArea; }
    public void setMaxArea(BigDecimal maxArea) { this.maxArea = maxArea; }

    public Integer getRooms() { return rooms; }
    public void setRooms(Integer rooms) { this.rooms = rooms; }

    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = Math.max(1, page); }

    public int getPageSize() { return pageSize; }
    public void setPageSize(int pageSize) { this.pageSize = pageSize; }

    /** Смещение для SQL OFFSET */
    public int getOffset() { return (page - 1) * pageSize; }
}
