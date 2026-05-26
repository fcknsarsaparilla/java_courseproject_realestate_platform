package com.realestate.entity;

public enum TransactionStatus {
    PENDING,    // Ожидает рассмотрения продавцом
    ACCEPTED,   // Продавец принял — объявление переходит в статус SOLD
    REJECTED,   // Продавец отклонил
    CANCELLED   // Отменён покупателем
}
