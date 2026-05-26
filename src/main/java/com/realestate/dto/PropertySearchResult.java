package com.realestate.dto;

import com.realestate.entity.Property;
import java.util.List;

/**
 * Результат поиска объявлений с пагинацией.
 */
public class PropertySearchResult {

    private final List<Property> properties;
    private final long totalCount;
    private final int page;
    private final int pageSize;

    public PropertySearchResult(List<Property> properties, long totalCount, int page, int pageSize) {
        this.properties = properties;
        this.totalCount = totalCount;
        this.page = page;
        this.pageSize = pageSize;
    }

    public List<Property> getProperties() { return properties; }
    public long getTotalCount() { return totalCount; }
    public int getPage() { return page; }
    public int getPageSize() { return pageSize; }

    /** Общее количество страниц */
    public int getTotalPages() {
        return (int) Math.ceil((double) totalCount / pageSize);
    }

    /** Есть ли предыдущая страница */
    public boolean hasPreviousPage() { return page > 1; }

    /** Есть ли следующая страница */
    public boolean hasNextPage() { return page < getTotalPages(); }
}
