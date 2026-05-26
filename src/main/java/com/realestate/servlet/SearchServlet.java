package com.realestate.servlet;

import com.realestate.dto.PropertySearchDto;
import com.realestate.dto.PropertySearchResult;
import com.realestate.entity.PropertyType;
import com.realestate.service.PropertyService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.math.BigDecimal;

/**
 * Расширенный поиск и фильтрация объявлений.
 * GET /search?query=&city=&type=&minPrice=&maxPrice=&minArea=&maxArea=&rooms=&sortBy=&page=
 */
@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(SearchServlet.class);
    private final PropertyService propertyService = new PropertyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PropertySearchDto dto = buildSearchDto(req);
        PropertySearchResult result = propertyService.search(dto);

        req.setAttribute("result", result);
        req.setAttribute("searchDto", dto);
        req.setAttribute("propertyTypes", PropertyType.values());
        req.getRequestDispatcher("/WEB-INF/views/property/search.jsp").forward(req, resp);
    }

    private PropertySearchDto buildSearchDto(HttpServletRequest req) {
        PropertySearchDto dto = new PropertySearchDto();

        dto.setQuery(emptyToNull(req.getParameter("query")));
        dto.setCity(emptyToNull(req.getParameter("city")));

        // Тип недвижимости
        String typeStr = req.getParameter("type");
        if (typeStr != null && !typeStr.isBlank()) {
            try { dto.setType(PropertyType.valueOf(typeStr)); } catch (Exception ignored) {}
        }

        // Ценовой диапазон
        dto.setMinPrice(parseBigDecimal(req.getParameter("minPrice")));
        dto.setMaxPrice(parseBigDecimal(req.getParameter("maxPrice")));

        // Диапазон площади
        dto.setMinArea(parseBigDecimal(req.getParameter("minArea")));
        dto.setMaxArea(parseBigDecimal(req.getParameter("maxArea")));

        // Комнаты
        dto.setRooms(parseInt(req.getParameter("rooms")));

        // Сортировка
        String sortBy = req.getParameter("sortBy");
        dto.setSortBy(sortBy != null ? sortBy : "date_desc");

        // Пагинация
        int page = parseInt(req.getParameter("page"), 1);
        dto.setPage(page);

        return dto;
    }

    private String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }

    private BigDecimal parseBigDecimal(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.trim()); } catch (Exception e) { return null; }
    }

    private Integer parseInt(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; }
    }

    private int parseInt(String s, int defaultVal) {
        if (s == null || s.isBlank()) return defaultVal;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return defaultVal; }
    }
}
