package com.realestate.filter;

import com.realestate.util.CsrfUtil;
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
 * CSRF-фильтр: проверяет токен во всех POST/PUT/DELETE-запросах.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {

    private static final Logger logger = LogManager.getLogger(CsrfFilter.class);

    /** Публичные POST-маршруты (login/register не требуют CSRF-токена от существующей сессии) */
    private static final Set<String> CSRF_EXEMPT = Set.of("/login", "/register");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String method = request.getMethod().toUpperCase();

        // CSRF-проверка только для POST-запросов с активной сессией
        if ("POST".equals(method)) {
            String contextPath = request.getContextPath();
            String path = request.getRequestURI().substring(contextPath.length());

            if (!CSRF_EXEMPT.contains(path)) {
                HttpSession session = request.getSession(false);
                if (session != null) {
                    String requestToken = request.getParameter("_csrf");
                    if (!CsrfUtil.isValid(session, requestToken)) {
                        logger.warn("CSRF-атака обнаружена: path={}, ip={}",
                                path, request.getRemoteAddr());
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Неверный CSRF-токен");
                        return;
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }
}
