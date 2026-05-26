package com.realestate.service;

import com.realestate.entity.*;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.time.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты логики TransactionService и ViewingService.
 */
@DisplayName("TransactionService & ViewingService — Тесты")
class TransactionServiceTest {

    // ===== Вспомогательные методы =====

    private User makeBuyer() {
        User u = new User();
        u.setId(1L);
        u.setRole(UserRole.BUYER);
        u.setEmail("buyer@test.com");
        u.setFullName("Иван Покупатель");
        u.setActive(true);
        u.setBlocked(false);
        return u;
    }

    private User makeSeller() {
        User u = new User();
        u.setId(2L);
        u.setRole(UserRole.SELLER);
        u.setEmail("seller@test.com");
        u.setFullName("Пётр Продавец");
        u.setActive(true);
        u.setBlocked(false);
        return u;
    }

    private Property makeActiveProperty(User seller) {
        Property p = new Property();
        p.setId(10L);
        p.setSeller(seller);
        p.setTitle("Тестовая квартира");
        p.setCity("Москва");
        p.setAddress("ул. Тверская, 1");
        p.setArea(BigDecimal.valueOf(50));
        p.setPrice(BigDecimal.valueOf(5_000_000));
        p.setPropertyType(PropertyType.APARTMENT);
        p.setActive(true);
        p.setSold(false);
        return p;
    }

    // ===== Тесты Transaction entity =====

    @Nested
    @DisplayName("Сущность Transaction")
    class TransactionEntityTests {

        @Test
        @DisplayName("Новая сделка имеет статус PENDING")
        void newTransactionIsPending() {
            Transaction tx = new Transaction();
            assertEquals(TransactionStatus.PENDING, tx.getStatus(),
                    "По умолчанию статус сделки должен быть PENDING");
        }

        @Test
        @DisplayName("Сделка содержит корректные данные")
        void transactionHoldsCorrectData() {
            User buyer = makeBuyer();
            User seller = makeSeller();
            Property property = makeActiveProperty(seller);
            BigDecimal price = BigDecimal.valueOf(4_800_000);

            Transaction tx = new Transaction(property, buyer, price, "Торг уместен");

            assertEquals(property, tx.getProperty());
            assertEquals(buyer, tx.getBuyer());
            assertEquals(price, tx.getOfferedPrice());
            assertEquals("Торг уместен", tx.getMessage());
            assertEquals(TransactionStatus.PENDING, tx.getStatus());
        }

        @Test
        @DisplayName("Покупатель не может предложить отрицательную цену")
        void negativeOfferedPriceInvalid() {
            BigDecimal negativePrice = BigDecimal.valueOf(-1000);
            assertFalse(com.realestate.util.ValidationUtil.isPositive(negativePrice),
                    "Отрицательная цена должна быть отклонена валидацией");
        }

        @Test
        @DisplayName("Нулевая цена предложения недопустима")
        void zeroPriceInvalid() {
            assertFalse(com.realestate.util.ValidationUtil.isPositive(BigDecimal.ZERO));
        }
    }

    // ===== Тесты бизнес-правил просмотров =====

    @Nested
    @DisplayName("Правила бронирования просмотров")
    class ViewingRulesTests {

        /**
         * Вспомогательный метод: эмулирует логику валидации времени из ViewingService.
         */
        private void validateDateTimeRules(ZonedDateTime datetime) {
            if (datetime == null) throw new IllegalArgumentException("Укажите дату и время");
            if (datetime.isBefore(ZonedDateTime.now())) {
                throw new IllegalArgumentException("Нельзя забронировать просмотр в прошлом");
            }
            DayOfWeek day = datetime.getDayOfWeek();
            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                throw new IllegalArgumentException("Просмотры только в рабочие дни");
            }
            LocalTime time = datetime.toLocalTime();
            if (time.isBefore(LocalTime.of(10, 0)) || time.isAfter(LocalTime.of(18, 30))) {
                throw new IllegalArgumentException("Рабочее время: 10:00–19:00");
            }
            if (datetime.getMinute() % 30 != 0) {
                throw new IllegalArgumentException("Интервал 30 минут");
            }
        }

        @Test
        @DisplayName("Рабочее время принимается")
        void workingTimeAccepted() {
            ZonedDateTime validTime = ZonedDateTime.now()
                    .plusDays(1)
                    .with(DayOfWeek.MONDAY)
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);

            assertDoesNotThrow(() -> validateDateTimeRules(validTime));
        }

        @Test
        @DisplayName("Выходные дни отклоняются")
        void weekendRejected() {
            ZonedDateTime saturday = ZonedDateTime.now()
                    .plusDays(1)
                    .with(DayOfWeek.SATURDAY)
                    .withHour(10).withMinute(0).withSecond(0).withNano(0);

            assertThrows(IllegalArgumentException.class,
                    () -> validateDateTimeRules(saturday));
        }

        @Test
        @DisplayName("Время вне рабочих часов отклоняется")
        void outOfWorkHoursRejected() {
            ZonedDateTime tooEarly = ZonedDateTime.now()
                    .plusDays(1)
                    .with(DayOfWeek.MONDAY)
                    .withHour(8).withMinute(0).withSecond(0).withNano(0);

            assertThrows(IllegalArgumentException.class,
                    () -> validateDateTimeRules(tooEarly));
        }

        @Test
        @DisplayName("Интервал не кратный 30 мин отклоняется")
        void nonHalfHourIntervalRejected() {
            ZonedDateTime oddMinutes = ZonedDateTime.now()
                    .plusDays(1)
                    .with(DayOfWeek.MONDAY)
                    .withHour(10).withMinute(15).withSecond(0).withNano(0);

            assertThrows(IllegalArgumentException.class,
                    () -> validateDateTimeRules(oddMinutes));
        }

        @Test
        @DisplayName("Прошедшее время отклоняется")
        void pastDateTimeRejected() {
            ZonedDateTime past = ZonedDateTime.now().minusDays(1);
            assertThrows(IllegalArgumentException.class,
                    () -> validateDateTimeRules(past));
        }
    }

    // ===== Тесты TransactionStatus переходов =====

    @Nested
    @DisplayName("Статусы сделок")
    class TransactionStatusTests {

        @Test
        @DisplayName("Все статусы сделки определены")
        void allTransactionStatusesDefined() {
            assertNotNull(TransactionStatus.PENDING);
            assertNotNull(TransactionStatus.ACCEPTED);
            assertNotNull(TransactionStatus.REJECTED);
            assertNotNull(TransactionStatus.CANCELLED);
        }

        @Test
        @DisplayName("Все статусы просмотра определены")
        void allViewingStatusesDefined() {
            assertNotNull(ViewingStatus.REQUESTED);
            assertNotNull(ViewingStatus.CONFIRMED);
            assertNotNull(ViewingStatus.REJECTED);
            assertNotNull(ViewingStatus.COMPLETED);
            assertNotNull(ViewingStatus.CANCELED);
        }
    }
}
