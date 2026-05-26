package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import com.realestate.service.ViewingService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Управление бронированиями просмотров.
 * GET  /viewing/request?propertyId= — форма бронирования
 * POST /viewing/request             — создать запрос (BUYER)
 * POST /viewing/confirm             — подтвердить (SELLER/ADMIN)
 * POST /viewing/reject              — отклонить (SELLER/ADMIN)
 * POST /viewing/cancel              — отменить (BUYER)
 */
@WebServlet({"/viewing/request", "/viewing/confirm", "/viewing/reject", "/viewing/cancel"})
public class ViewingServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(ViewingServlet.class);
    private final ViewingService viewingService = new ViewingService();
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String propertyId = req.getParameter("propertyId");
        req.setAttribute("propertyId", propertyId);
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/views/viewing/request.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        String path = req.getServletPath();

        try {
            switch (path) {
                case "/viewing/request" -> {
                    Long propertyId = Long.parseLong(req.getParameter("propertyId"));
                    // Дата и время передаётся как "2026-05-30T10:00" + timezone (или простой datetime-local)
                    String datetimeStr = req.getParameter("datetime");
                    ZonedDateTime datetime = parseDateTime(datetimeStr);
                    viewingService.requestViewing(user, propertyId, datetime);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=viewing_requested");
                }
                case "/viewing/confirm" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    String comment = req.getParameter("comment");
                    viewingService.respondToViewing(id, user, true, comment);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=viewing_confirmed");
                }
                case "/viewing/reject" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    String comment = req.getParameter("comment");
                    viewingService.respondToViewing(id, user, false, comment);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=viewing_rejected");
                }
                case "/viewing/cancel" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    viewingService.cancelViewing(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=viewing_cancelled");
                }
                default -> resp.sendError(404);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
            req.getRequestDispatcher("/WEB-INF/views/viewing/request.jsp").forward(req, resp);
        }
    }

    /**
     * Парсинг datetime из HTML input[type=datetime-local] (формат: "2026-05-30T10:00")
     * и конвертация в ZonedDateTime в системном часовом поясе.
     */
    private ZonedDateTime parseDateTime(String datetimeStr) {
        if (datetimeStr == null || datetimeStr.isBlank()) {
            throw new IllegalArgumentException("Укажите дату и время");
        }
        try {
            // Добавляем секунды и смещение часового пояса
            String withZone = datetimeStr + ":00+03:00"; // MSK
            return ZonedDateTime.parse(withZone, DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmZ"));
        } catch (Exception e) {
            throw new IllegalArgumentException("Некорректный формат даты и времени");
        }
    }

    private User getCurrentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }
}
