package com.realestate.entity;

import jakarta.persistence.*;
import java.time.ZonedDateTime;

/**
 * Журнал аудита всех изменений в системе.
 * При удалении пользователя user_id обнуляется (ON DELETE SET NULL).
 */
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Пользователь, выполнивший действие (может быть null после удаления юзера) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    /** Тип действия: CREATE, UPDATE, DELETE, ACTIVATE, DEACTIVATE, LOGIN, etc. */
    @Column(name = "action", nullable = false, length = 100)
    private String action;

    /** Тип сущности: USER, PROPERTY, TRANSACTION, VIEWING */
    @Column(name = "entity_type", nullable = false, length = 100)
    private String entityType;

    /** ID изменённой сущности */
    @Column(name = "entity_id")
    private Long entityId;

    /** Старое значение (JSON или краткое описание) */
    @Column(name = "old_value", columnDefinition = "TEXT")
    private String oldValue;

    /** Новое значение (JSON или краткое описание) */
    @Column(name = "new_value", columnDefinition = "TEXT")
    private String newValue;

    @Column(name = "timestamp", nullable = false)
    private ZonedDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        this.timestamp = ZonedDateTime.now();
    }

    // ===== Конструкторы =====
    public AuditLog() {}

    public AuditLog(User user, String action, String entityType, Long entityId,
                    String oldValue, String newValue) {
        this.user = user;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.oldValue = oldValue;
        this.newValue = newValue;
    }

    // ===== Геттеры / Сеттеры =====
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }

    public Long getEntityId() { return entityId; }
    public void setEntityId(Long entityId) { this.entityId = entityId; }

    public String getOldValue() { return oldValue; }
    public void setOldValue(String oldValue) { this.oldValue = oldValue; }

    public String getNewValue() { return newValue; }
    public void setNewValue(String newValue) { this.newValue = newValue; }

    public ZonedDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(ZonedDateTime timestamp) { this.timestamp = timestamp; }
}
