package com.realestate.filter;

import com.realestate.entity.User;
import com.realestate.entity.UserRole;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.util.Set;

/**
 * Фильтр аутентификации и авторизации.
 * Защищает маршруты, требующие входа в систему.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(AuthFilter.class);

    /** Публичные маршруты (без авторизации) */
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/login", "/register", "/logout", "/", "/search", "/property/view"
    );

    /** Маршруты только для ADMIN */
    private static final Set<String> ADMIN_PATHS = Set.of(
            "/admin", "/admin/users", "/admin/properties", "/admin/transactions",
            "/admin/viewings", "/admin/audit"
    );

    /** Маршруты только для SELLER и ADMIN */
    private static final Set<String> SELLER_PATHS = Set.of(
            "/property/create", "/property/edit", "/property/activate", "/property/deactivate",
            "/viewing/manage", "/transaction/manage"
    );

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String requestURI = request.getRequestURI();
        String path = requestURI.substring(contextPath.length());

        // Пропускаем статические ресурсы
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/")) {
            chain.doFilter(request, response);
            return;
        }

        // Нормализация пути (убираем trailing slash)
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        // Публичные маршруты — пропускаем без проверки
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Проверка сессии
        HttpSession session = request.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            logger.debug("Неаутентифицированный доступ к {}, перенаправление на /login", path);
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Проверка роли для ADMIN-маршрутов
        if (isAdminPath(path) && user.getRole() != UserRole.ADMIN) {
            logger.warn("Попытка доступа к admin-разделу: user={}, path={}", user.getEmail(), path);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Доступ запрещён");
            return;
        }

        // Проверка роли для SELLER-маршрутов
        if (isSellerPath(path) && user.getRole() == UserRole.BUYER) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Только для продавцов");
            return;
        }

        // Проверка блокировки
        if (user.isBlocked()) {
            session.invalidate();
            response.sendRedirect(contextPath + "/login?error=blocked");
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.contains(path) || path.equals("/");
    }

    private boolean isAdminPath(String path) {
        return ADMIN_PATHS.stream().anyMatch(path::startsWith);
    }

    private boolean isSellerPath(String path) {
        return SELLER_PATHS.stream().anyMatch(path::startsWith);
    }
}
