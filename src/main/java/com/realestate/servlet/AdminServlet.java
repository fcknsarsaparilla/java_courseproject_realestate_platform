package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.service.*;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Административная панель.
 * GET /admin           — дашборд
 * GET /admin/users     — список пользователей
 * GET /admin/properties — список объявлений
 * GET /admin/transactions — список сделок
 * GET /admin/viewings  — список просмотров
 * GET /admin/audit     — журнал аудита
 * POST /admin/users/block    — заблокировать пользователя
 * POST /admin/users/unblock  — разблокировать пользователя
 */
@WebServlet({"/admin", "/admin/users", "/admin/properties", "/admin/transactions",
             "/admin/viewings", "/admin/audit",
             "/admin/users/block", "/admin/users/unblock"})
public class AdminServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(AdminServlet.class);
    private final UserService userService = new UserService();
    private final PropertyService propertyService = new PropertyService();
    private final TransactionService transactionService = new TransactionService();
    private final ViewingService viewingService = new ViewingService();
    private final AuditService auditService = new AuditService();

    private static final int PAGE_SIZE = 20;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String path = req.getServletPath();
        int page = parseIntParam(req.getParameter("page"), 1);

        switch (path) {
            case "/admin" -> {
                // Дашборд: статистика
                req.setAttribute("totalUsers", userService.countAll());
                req.setAttribute("totalProperties", propertyService.countAll());
                req.setAttribute("totalTransactions", transactionService.countAll());
                req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
            }
            case "/admin/users" -> {
                req.setAttribute("users", userService.findAll(page, PAGE_SIZE));
                req.setAttribute("totalCount", userService.countAll());
                req.setAttribute("page", page);
                req.setAttribute("pageSize", PAGE_SIZE);
                req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
                req.getRequestDispatcher("/WEB-INF/views/admin/users.jsp").forward(req, resp);
            }
            case "/admin/properties" -> {
                req.setAttribute("properties", propertyService.findAll(page, PAGE_SIZE));
                req.setAttribute("totalCount", propertyService.countAll());
                req.setAttribute("page", page);
                req.setAttribute("pageSize", PAGE_SIZE);
                req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
                req.getRequestDispatcher("/WEB-INF/views/admin/properties.jsp").forward(req, resp);
            }
            case "/admin/transactions" -> {
                req.setAttribute("transactions", transactionService.findAll(page, PAGE_SIZE));
                req.setAttribute("totalCount", transactionService.countAll());
                req.setAttribute("page", page);
                req.setAttribute("pageSize", PAGE_SIZE);
                req.getRequestDispatcher("/WEB-INF/views/admin/transactions.jsp").forward(req, resp);
            }
            case "/admin/viewings" -> {
                req.setAttribute("viewings", viewingService.findAll(page, PAGE_SIZE));
                req.getRequestDispatcher("/WEB-INF/views/admin/viewings.jsp").forward(req, resp);
            }
            case "/admin/audit" -> {
                req.setAttribute("logs", auditService.findAll(page, PAGE_SIZE));
                req.setAttribute("totalCount", auditService.countAll());
                req.setAttribute("page", page);
                req.setAttribute("pageSize", PAGE_SIZE);
                req.getRequestDispatcher("/WEB-INF/views/admin/audit.jsp").forward(req, resp);
            }
            default -> resp.sendError(404);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User admin = getCurrentUser(req);
        String path = req.getServletPath();

        try {
            switch (path) {
                case "/admin/users/block" -> {
                    Long userId = Long.parseLong(req.getParameter("userId"));
                    userService.setBlocked(userId, true, admin);
                    resp.sendRedirect(req.getContextPath() + "/admin/users?success=blocked");
                }
                case "/admin/users/unblock" -> {
                    Long userId = Long.parseLong(req.getParameter("userId"));
                    userService.setBlocked(userId, false, admin);
                    resp.sendRedirect(req.getContextPath() + "/admin/users?success=unblocked");
                }
                default -> resp.sendError(404);
            }
        } catch (Exception e) {
            logger.error("Ошибка в AdminServlet POST: {}", path, e);
            resp.sendError(500, e.getMessage());
        }
    }

    private User getCurrentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }

    private int parseIntParam(String s, int defaultVal) {
        if (s == null || s.isBlank()) return defaultVal;
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return defaultVal; }
    }
}
