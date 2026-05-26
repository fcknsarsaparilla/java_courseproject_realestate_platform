package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.service.UserService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Сервлет аутентификации: GET — форма входа, POST — обработка.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(LoginServlet.class);
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        // Если уже авторизован — перенаправить на главную
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("currentUser") != null) {
            resp.sendRedirect(req.getContextPath() + "/search");
            return;
        }
        // Передать CSRF-токен в представление
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession(true)));
        req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String email = req.getParameter("email");
        String password = req.getParameter("password");

        try {
            User user = userService.authenticate(email, password);

            // Предотвращение session fixation — инвалидировать старую сессию
            HttpSession oldSession = req.getSession(false);
            if (oldSession != null) oldSession.invalidate();

            // Создать новую сессию с таймаутом 30 минут
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(30 * 60);
            session.setAttribute("currentUser", user);

            logger.info("Пользователь вошёл: {}", user.getEmail());
            resp.sendRedirect(req.getContextPath() + "/search");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession(true)));
            req.getRequestDispatcher("/WEB-INF/views/auth/login.jsp").forward(req, resp);
        }
    }
}
