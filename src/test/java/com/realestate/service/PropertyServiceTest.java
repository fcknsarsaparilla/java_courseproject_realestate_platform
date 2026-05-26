package com.realestate.service;

import com.realestate.dto.PropertySearchDto;
import com.realestate.entity.*;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты логики PropertyService и связанных компонентов.
 */
@DisplayName("PropertyService — Тесты")
class PropertyServiceTest {

    // ===== Тесты Property entity =====

    @Nested
    @DisplayName("Работа с фотографиями объявления")
    class PhotoTests {

        @Test
        @DisplayName("Массив фото парсится из строки с разделителем")
        void photoArrayFromString() {
            Property p = new Property();
            p.setPhotoUrls("https://img1.jpg||https://img2.jpg||https://img3.jpg");

            String[] photos = p.getPhotoUrlArray();
            assertEquals(3, photos.length);
            assertEquals("https://img1.jpg", photos[0]);
            assertEquals("https://img3.jpg", photos[2]);
        }

        @Test
        @DisplayName("Null photoUrls возвращает пустой массив")
        void nullPhotoUrlsReturnsEmpty() {
            Property p = new Property();
            p.setPhotoUrls(null);
            assertEquals(0, p.getPhotoUrlArray().length);
        }

        @Test
        @DisplayName("Максимум 5 фото сохраняется")
        void maxFivePhotosEnforced() {
            Property p = new Property();
            p.setPhotoUrlArray(new String[]{
                "https://1.jpg", "https://2.jpg", "https://3.jpg",
                "https://4.jpg", "https://5.jpg", "https://6.jpg" // 6-й не должен сохраниться
            });
            assertEquals(5, p.getPhotoUrlArray().length,
                    "Должно сохраниться не более 5 фотографий");
        }

        @Test
        @DisplayName("Пустой массив фото устанавливает null")
        void emptyArraySetsNull() {
            Property p = new Property();
            p.setPhotoUrlArray(new String[]{});
            assertNull(p.getPhotoUrls());
        }
    }

    // ===== Тесты PropertySearchDto =====

    @Nested
    @DisplayName("PropertySearchDto — Пагинация")
    class SearchDtoTests {

        @Test
        @DisplayName("Offset вычисляется корректно")
        void offsetCalculation() {
            PropertySearchDto dto = new PropertySearchDto();
            dto.setPage(1);
            dto.setPageSize(10);
            assertEquals(0, dto.getOffset(), "Страница 1 должна давать offset=0");

            dto.setPage(3);
            assertEquals(20, dto.getOffset(), "Страница 3 должна давать offset=20");
        }

        @Test
        @DisplayName("Страница не может быть меньше 1")
        void pageCannotBeLessThanOne() {
            PropertySearchDto dto = new PropertySearchDto();
            dto.setPage(-5);
            assertEquals(1, dto.getPage(), "Отрицательная страница должна стать 1");

            dto.setPage(0);
            assertEquals(1, dto.getPage(), "Страница 0 должна стать 1");
        }
    }

    // ===== Тесты PropertyType =====

    @Nested
    @DisplayName("PropertyType — Отображение")
    class PropertyTypeTests {

        @Test
        @DisplayName("APARTMENT отображается на русском")
        void apartmentDisplayName() {
            assertEquals("Квартира", PropertyType.APARTMENT.getDisplayName());
        }

        @Test
        @DisplayName("HOUSE отображается на русском")
        void houseDisplayName() {
            assertEquals("Дом", PropertyType.HOUSE.getDisplayName());
        }

        @Test
        @DisplayName("LAND отображается на русском")
        void landDisplayName() {
            assertEquals("Участок", PropertyType.LAND.getDisplayName());
        }
    }

    // ===== Тесты PropertySearchResult =====

    @Nested
    @DisplayName("PropertySearchResult — Пагинация")
    class SearchResultTests {

        @Test
        @DisplayName("Правильный подсчёт страниц")
        void totalPagesCalculated() {
            var result = new com.realestate.dto.PropertySearchResult(
                    java.util.List.of(), 25L, 1, 10);
            assertEquals(3, result.getTotalPages(), "25 записей по 10 = 3 страницы");
        }

        @Test
        @DisplayName("Точное деление страниц")
        void exactDivisionPages() {
            var result = new com.realestate.dto.PropertySearchResult(
                    java.util.List.of(), 20L, 1, 10);
            assertEquals(2, result.getTotalPages(), "20 записей по 10 = 2 страницы");
        }

        @Test
        @DisplayName("hasNextPage работает корректно")
        void hasNextPageWorks() {
            var result = new com.realestate.dto.PropertySearchResult(
                    java.util.List.of(), 25L, 1, 10);
            assertTrue(result.hasNextPage(), "Страница 1 из 3 должна иметь следующую");

            var lastPage = new com.realestate.dto.PropertySearchResult(
                    java.util.List.of(), 25L, 3, 10);
            assertFalse(lastPage.hasNextPage(), "Последняя страница не должна иметь следующей");
        }
    }
}
