package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.service.FavoriteService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Управление избранным.
 * GET  /favorites       — страница избранного
 * POST /favorites/add   — добавить в избранное
 * POST /favorites/remove — удалить из избранного
 */
@WebServlet({"/favorites", "/favorites/add", "/favorites/remove"})
public class FavoriteServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(FavoriteServlet.class);
    private final FavoriteService favoriteService = new FavoriteService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        req.setAttribute("favorites", favoriteService.getFavorites(user.getId()));
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/views/favorites/favorites.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        Long propertyId = Long.parseLong(req.getParameter("propertyId"));
        String path = req.getServletPath();
        String referer = req.getHeader("Referer");

        try {
            if ("/favorites/add".equals(path)) {
                favoriteService.addToFavorites(user, propertyId);
            } else if ("/favorites/remove".equals(path)) {
                favoriteService.removeFromFavorites(user, propertyId);
            }
        } catch (Exception e) {
            logger.error("Ошибка операции с избранным", e);
        }

        // Вернуться на предыдущую страницу или на список избранного
        String redirect = (referer != null && !referer.isBlank()) ? referer
                : req.getContextPath() + "/favorites";
        resp.sendRedirect(redirect);
    }

    private User getCurrentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }
}
