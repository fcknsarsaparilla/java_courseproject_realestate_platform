package com.realestate.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.ZonedDateTime;

/**
 * Сущность объявления о продаже недвижимости.
 * Фотографии хранятся как строка с разделителем "||" (максимум 5 URL).
 */
@Entity
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Продавец (владелец объявления) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id", nullable = false)
    private User seller;

    @Column(name = "title", nullable = false, length = 512)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false)
    private PropertyType propertyType;

    @Column(name = "city", nullable = false, length = 255)
    private String city;

    @Column(name = "address", nullable = false, length = 512)
    private String address;

    /** Площадь в кв. м */
    @Column(name = "area", nullable = false, precision = 10, scale = 2)
    private BigDecimal area;

    /** Цена */
    @Column(name = "price", nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    /** Валюта: BYN или USD */
    @Column(name = "currency", length = 3)
    private String currency = "BYN";

    /** Количество комнат (0 = студия) */
    @Column(name = "rooms")
    private Integer rooms;

    /** Этаж */
    @Column(name = "floor")
    private Integer floor;

    /** Этажность здания */
    @Column(name = "total_floors")
    private Integer totalFloors;

    /**
     * URL фотографий — хранятся через разделитель "||", максимум 5.
     * Пример: "https://img1.jpg||https://img2.jpg"
     */
    @Column(name = "photo_urls", columnDefinition = "TEXT")
    private String photoUrls;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "is_sold", nullable = false)
    private boolean sold = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private ZonedDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = ZonedDateTime.now();
        this.updatedAt = ZonedDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = ZonedDateTime.now();
    }

    // ===== Вспомогательный метод для работы с фото =====

    /** Возвращает массив URL фотографий (максимум 5) */
    public String[] getPhotoUrlArray() {
        if (photoUrls == null || photoUrls.isBlank()) return new String[0];
        return photoUrls.split("\\|\\|");
    }

    /** Устанавливает массив URL (максимум 5) */
    public void setPhotoUrlArray(String[] urls) {
        if (urls == null || urls.length == 0) {
            this.photoUrls = null;
            return;
        }
        int count = Math.min(urls.length, 5);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) sb.append("||");
            sb.append(urls[i].trim());
        }
        this.photoUrls = sb.toString();
    }

    // ===== Конструкторы =====
    public Property() {}

    // ===== Геттеры / Сеттеры =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getSeller() { return seller; }
    public void setSeller(User seller) { this.seller = seller; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public PropertyType getPropertyType() { return propertyType; }
    public void setPropertyType(PropertyType propertyType) { this.propertyType = propertyType; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public BigDecimal getArea() { return area; }
    public void setArea(BigDecimal area) { this.area = area; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Integer getRooms() { return rooms; }
    public void setRooms(Integer rooms) { this.rooms = rooms; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getTotalFloors() { return totalFloors; }
    public void setTotalFloors(Integer totalFloors) { this.totalFloors = totalFloors; }

    public String getPhotoUrls() { return photoUrls; }
    public void setPhotoUrls(String photoUrls) { this.photoUrls = photoUrls; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isSold() { return sold; }
    public void setSold(boolean sold) { this.sold = sold; }

    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }

    public ZonedDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(ZonedDateTime updatedAt) { this.updatedAt = updatedAt; }
}
