package com.realestate.entity;

import java.io.Serializable;
import java.util.Objects;

/**
 * Составной ключ для сущности Favorite.
 */
public class FavoriteId implements Serializable {

    private Long user;
    private Long property;

    public FavoriteId() {}

    public FavoriteId(Long user, Long property) {
        this.user = user;
        this.property = property;
    }

    public Long getUser() { return user; }
    public void setUser(Long user) { this.user = user; }

    public Long getProperty() { return property; }
    public void setProperty(Long property) { this.property = property; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FavoriteId that)) return false;
        return Objects.equals(user, that.user) && Objects.equals(property, that.property);
    }

    @Override
    public int hashCode() {
        return Objects.hash(user, property);
    }
}
