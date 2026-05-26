package com.realestate.servlet;

import com.realestate.entity.User;
import com.realestate.service.PropertyService;
import com.realestate.service.TransactionService;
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
 * Управление сделками.
 * GET  /transaction/offer?propertyId= — форма предложения о покупке
 * POST /transaction/offer             — создать предложение (BUYER)
 * POST /transaction/accept            — принять (SELLER/ADMIN)
 * POST /transaction/reject            — отклонить (SELLER/ADMIN)
 * POST /transaction/cancel            — отменить (BUYER)
 */
@WebServlet({"/transaction/offer", "/transaction/accept",
             "/transaction/reject", "/transaction/cancel"})
public class TransactionServlet extends HttpServlet {

    private static final Logger logger = LogManager.getLogger(TransactionServlet.class);
    private final TransactionService transactionService = new TransactionService();
    private final PropertyService propertyService = new PropertyService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String propertyId = req.getParameter("propertyId");
        propertyService.findById(Long.parseLong(propertyId)).ifPresent(p ->
                req.setAttribute("property", p));
        req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
        req.getRequestDispatcher("/WEB-INF/views/transaction/offer.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        User user = getCurrentUser(req);
        String path = req.getServletPath();

        try {
            switch (path) {
                case "/transaction/offer" -> {
                    Long propertyId = Long.parseLong(req.getParameter("propertyId"));
                    BigDecimal price = new BigDecimal(req.getParameter("offeredPrice").trim());
                    String message = req.getParameter("message");
                    transactionService.createOffer(user, propertyId, price, message);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=offer_sent");
                }
                case "/transaction/accept" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    transactionService.acceptOffer(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=offer_accepted");
                }
                case "/transaction/reject" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    transactionService.rejectOffer(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=offer_rejected");
                }
                case "/transaction/cancel" -> {
                    Long id = Long.parseLong(req.getParameter("id"));
                    transactionService.cancelOffer(id, user);
                    resp.sendRedirect(req.getContextPath() + "/profile?success=offer_cancelled");
                }
                default -> resp.sendError(404);
            }
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
            req.setAttribute("csrfToken", CsrfUtil.getToken(req.getSession()));
            req.getRequestDispatcher("/WEB-INF/views/transaction/offer.jsp").forward(req, resp);
        }
    }

    private User getCurrentUser(HttpServletRequest req) {
        return (User) req.getSession().getAttribute("currentUser");
    }
}
