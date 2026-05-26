package com.realestate.servlet;

import com.realestate.entity.*;
import com.realestate.service.FavoriteService;
import com.realestate.service.PropertyService;
import com.realestate.service.ViewingService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

/**
 * Управление объявлениями.
 * GET  /property/view?id=     — просмотр объявления
 * GET  /property/create       — форма создания (SELLER/ADMIN)
 * POST /property/create       — создать объявление
 * GET  /property/edit?id=     — форма редактирования
 * POST /property/edit         — сохранить изменения
 * POST /property/deactivate   — деактивировать
 * POST /property/activate     — активировать
 * POST /property/delete       — hard delete (ADMIN only)
 */
@WebServlet({"/property/view", "/property/create", "/property/edit",
             "/property/deactivate", "/property/activate", "/property/delete"})
public class PropertyServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(PropertyServlet.class);
    private final PropertyService propertyService = new PropertyService();
    private final FavoriteService favoriteService = new FavoriteService();
    private final ViewingService viewingService = new ViewingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        User user = getCurrentUser(req);

        switch (path) {
            case "/property/view" -> handleView(req, resp, user);
            case "/property/create" -> {
                req.setAttribute("propertyTypes", PropertyType.values());
                req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
                req.getRequestDispatcher("/WEB-INF/views/property/create.jsp").forward(req, resp);
            }
            case "/property/edit" -> handleEditGet(req, resp, user);
            default -> resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        User user = getCurrentUser(req);

        try {
            switch (path) {
                case "/property/create" -> handleCreate(req, resp, user);
                case "/property/edit" -> handleEdit(req, resp, user);
                case "/property/deactivate" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    propertyService.deactivate(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=deactivated");
                }
                case "/property/activate" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    propertyService.activate(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=activated");
                }
                case "/property/delete" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    propertyService.hardDelete(id, user);
                    resp.sendRedirect(req.getContextPath() + "/admin/properties?success=deleted");
                }
                default -> resp.sendError(404);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }

    private void handleView(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Long id = Long.parseLong(req.getParameter("id"));
        Optional<Property> opt = propertyService.findById(id);
        if (opt.isEmpty()) {
            resp.sendError(404, "Объявление не найдено");
            return;
        }
        Property property = opt.get();
        req.setAttribute("property", property);
        req.setAttribute("photos", property.getPhotoUrlArray());

        if (user != null) {
            req.setAttribute("isFavorite", favoriteService.isFavorite(user.getId(), id));
            req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
        }

        req.getRequestDispatcher("/WEB-INF/views/property/view.jsp").forward(req, resp);
    }

    private void handleEditGet(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Long id = Long.parseLong(req.getParameter("id"));
        Optional<Property> opt = propertyService.findById(id);
        if (opt.isEmpty()) {
            resp.sendError(404);
            return;
        }
        Property property = opt.get();
        if (!property.getSeller().getId().equals(user.getId()) && user.getRole() != UserRole.ADMIN) {
            resp.sendError(403);
            return;
        }
        req.setAttribute("property", property);
        req.setAttribute("propertyTypes", PropertyType.values());
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/views/property/edit.jsp").forward(req, resp);
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Property created = propertyService.create(
                user,
                req.getParameter("title"),
                req.getParameter("description"),
                PropertyType.valueOf(req.getParameter("propertyType")),
                req.getParameter("city"),
                req.getParameter("address"),
                parseBD(req.getParameter("area")),
                parseBD(req.getParameter("price")),
                req.getParameter("currency"),
                parseI(req.getParameter("rooms")),
                parseI(req.getParameter("floor")),
                parseI(req.getParameter("totalFloors")),
                parsePhotos(req.getParameter("photoUrls"))
        );
        resp.sendRedirect(req.getContextPath() + "/property/view?id=" + created.getId());
    }

    private void handleEdit(HttpServletRequest req, HttpServletResponse resp, User user)
            throws ServletException, IOException {
        Long id = Long.parseLong(req.getParameter("id"));
        propertyService.update(
                id, user,
                req.getParameter("title"),
                req.getParameter("description"),
                PropertyType.valueOf(req.getParameter("propertyType")),
                req.getParameter("city"),
                req.getParameter("address"),
                parseBD(req.getParameter("area")),
                parseBD(req.getParameter("price")),
                req.getParameter("currency"),
                parseI(req.getParameter("rooms")),
                parseI(req.getParameter("floor")),
                parseI(req.getParameter("totalFloors")),
                parsePhotos(req.getParameter("photoUrls"))
        );
        resp.sendRedirect(req.getContextPath() + "/property/view?id=" + id + "&success=updated");
    }

    private BigDecimal parseBD(String s) {
        if (s == null || s.isBlank()) return null;
        try { return new BigDecimal(s.trim()); } catch (Exception e) { return null; }
    }

    private Integer parseI(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return null; }
    }

    private String[] parsePhotos(String photoUrlsParam) {
        if (photoUrlsParam == null || photoUrlsParam.isBlank()) return null;
        String[] urls = photoUrlsParam.split("\n");
        java.util.List<String> valid = new java.util.ArrayList<>();
        for (String u : urls) {
            String trimmed = u.trim();
            if (!trimmed.isBlank()) valid.add(trimmed);
            if (valid.size() == 5) break;
        }
        return valid.toArray(new String[0]);
    }

    private User getCurrentUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session != null ? (User) session.getAttribute("currentUser") : null;
    }
}
