package com.realestate.servlet;

import com.realestate.dto.RegisterDto;
import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import com.realestate.service.UserService;
import com.realestate.util.CsrfUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;

/**
 * Регистрация нового пользователя.
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(RegisterServlet.class);
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession(true)));
        req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        RegisterDto dto = new RegisterDto();
        dto.setEmail(req.getParameter("email"));
        dto.setPassword(req.getParameter("password"));
        dto.setFullName(req.getParameter("fullName"));
        dto.setPhone(req.getParameter("phone"));

        // Разрешённые роли: BUYER или SELLER
        String roleStr = req.getParameter("role");
        try {
            UserRole role = UserRole.valueOf(roleStr);
            if (role == UserRole.ADMIN) role = UserRole.BUYER; // Защита от подбора роли
            dto.setRole(role);
        } catch (Exception e) {
            dto.setRole(UserRole.BUYER);
        }

        try {
            User user = userService.register(dto);

            // Автоматически войти после регистрации
            HttpSession session = req.getSession(true);
            session.setMaxInactiveInterval(30 * 60);
            session.setAttribute("currentUser", user);

            resp.sendRedirect(req.getContextPath() + "/profile");
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession(true)));
            req.setAttribute("formData", dto);
            req.getRequestDispatcher("/WEB-INF/views/auth/register.jsp").forward(req, resp);
        }
    }
}
