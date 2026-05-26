package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import com.realestate.service.PropertyService;
import com.realestate.service.TransactionService;
import com.realestate.service.UserService;
import com.realestate.service.ViewingService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Управление профилем пользователя.
 * GET  /profile        — просмотр профиля
 * POST /profile/update — обновление ФИО, телефона, аватара
 * POST /profile/password — изменение пароля
 * POST /profile/deactivate — деактивация аккаунта
 */
@WebServlet({"/profile", "/profile/update", "/profile/password", "/profile/deactivate"})
public class ProfileServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(ProfileServlet.class);
    private final UserService userService = new UserService();
    private final PropertyService propertyService = new PropertyService();
    private final TransactionService transactionService = new TransactionService();
    private final ViewingService viewingService = new ViewingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        req.setAttribute("user", user);
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession(true)));

        // Загрузить связанные данные в зависимости от роли
        if (user.getRole() == UserRole.SELLER || user.getRole() == UserRole.ADMIN) {
            req.setAttribute("myProperties", propertyService.findBySeller(user.getId()));
            req.setAttribute("incomingOffers", transactionService.findBySellerProperties(user.getId()));
            req.setAttribute("incomingViewings", viewingService.findBySellerProperties(user.getId()));
        }
        if (user.getRole() == UserRole.BUYER || user.getRole() == UserRole.ADMIN) {
            req.setAttribute("myTransactions", transactionService.findByBuyer(user.getId()));
            req.setAttribute("myViewings", viewingService.findByBuyer(user.getId()));
        }

        req.getRequestDispatcher("/WEB-INF/views/profile/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        String path = req.getServletPath();

        try {
            switch (path) {
                case "/profile/update" -> {
                    userService.updateProfile(user.getId(),
                            req.getParameter("fullName"),
                            req.getParameter("phone"),
                            req.getParameter("avatarUrl"));
                    // Обновить пользователя в сессии
                    userService.findById(user.getId()).ifPresent(u ->
                            req.getSession().setAttribute("currentUser", u));
                    resp.sendRedirect(req.getContextPath() + "/profile?success=profile_updated");
                }
                case "/profile/password" -> {
                    userService.changePassword(user.getId(),
                            req.getParameter("oldPassword"),
                            req.getParameter("newPassword"));
                    resp.sendRedirect(req.getContextPath() + "/profile?success=password_changed");
                }
                case "/profile/deactivate" -> {
                    userService.deactivateAccount(user.getId(), user);
                    req.getSession().invalidate();
                    resp.sendRedirect(req.getContextPath() + "/login?deactivated=true");
                }
                default -> resp.sendError(404);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            doGet(req, resp);
        }
    }

    private User getCurrentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }
}
