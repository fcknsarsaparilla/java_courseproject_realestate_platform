package com.realestate.entity;

import jakarta.persistence.*;
import java.time.ZonedDateTime;

/**
 * Бронирование просмотра объекта недвижимости.
 * Интервал: 30 минут, рабочее время: 10:00–19:00.
 */
@Entity
@Table(name = "viewing_requests")
public class ViewingRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    /** Запрашиваемые дата и время просмотра */
    @Column(name = "preferred_datetime", nullable = false)
    private ZonedDateTime preferredDatetime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ViewingStatus status = ViewingStatus.REQUESTED;

    /** Комментарий продавца при подтверждении/отклонении */
    @Column(name = "seller_comment", columnDefinition = "TEXT")
    private String sellerComment;

    @Column(name = "created_at", nullable = false, updatable = false)
    private ZonedDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = ZonedDateTime.now();
    }

    // ===== Конструкторы =====
    public ViewingRequest() {}

    public ViewingRequest(Property property, User buyer, ZonedDateTime preferredDatetime) {
        this.property = property;
        this.buyer = buyer;
        this.preferredDatetime = preferredDatetime;
    }

    // ===== Геттеры / Сеттеры =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Property getProperty() { return property; }
    public void setProperty(Property property) { this.property = property; }

    public User getBuyer() { return buyer; }
    public void setBuyer(User buyer) { this.buyer = buyer; }

    public ZonedDateTime getPreferredDatetime() { return preferredDatetime; }
    public void setPreferredDatetime(ZonedDateTime preferredDatetime) { this.preferredDatetime = preferredDatetime; }

    public ViewingStatus getStatus() { return status; }
    public void setStatus(ViewingStatus status) { this.status = status; }

    public String getSellerComment() { return sellerComment; }
    public void setSellerComment(String sellerComment) { this.sellerComment = sellerComment; }

    public ZonedDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(ZonedDateTime createdAt) { this.createdAt = createdAt; }
}
