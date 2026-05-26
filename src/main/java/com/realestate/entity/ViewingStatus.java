package com.realestate.entity;

public enum ViewingStatus {
    REQUESTED,   // Запрос отправлен покупателем
    CONFIRMED,   // Продавец подтвердил
    REJECTED,    // Продавец отклонил
    COMPLETED,   // Просмотр состоялся
    CANCELED     // Отменён покупателем
}
