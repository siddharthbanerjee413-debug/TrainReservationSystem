package com.trainreservation.servlet.customer;

import com.trainreservation.dao.UsersDAO;
import com.trainreservation.model.User;
import com.trainreservation.util.PasswordUtil;
import com.trainreservation.util.ResetTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/customer/reset-password")
public class CustomerResetPasswordServlet extends HttpServlet {

    private final UsersDAO usersDAO = new UsersDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        if (token == null || token.isBlank()) {
            request.setAttribute("error", "Invalid reset token.");
            request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
            return;
        }

        ResetTokenUtil.TokenPayload payload = ResetTokenUtil.verifyToken(token);
        if (payload == null || !"CUSTOMER".equalsIgnoreCase(payload.role)) {
            request.setAttribute("error", "Reset token expired or invalid.");
            request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
            return;
        }

        request.setAttribute("email", payload.email);
        request.setAttribute("token", token);
        request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String token = request.getParameter("token");
        String newPassword = request.getParameter("newPassword");

        if (token == null || token.isBlank() || newPassword == null || newPassword.isBlank()) {
            request.setAttribute("error", "Token and new password are required.");
            request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
            return;
        }

        ResetTokenUtil.TokenPayload payload = ResetTokenUtil.verifyToken(token);
        if (payload == null || !"CUSTOMER".equalsIgnoreCase(payload.role)) {
            request.setAttribute("error", "Reset token expired or invalid.");
            request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
            return;
        }

        try {
            User user = usersDAO.findByEmail(payload.email);
            if (user == null || !"CUSTOMER".equalsIgnoreCase(user.getRole())) {
                request.setAttribute("error", "Account not found for this token.");
                request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
                return;
            }

            String hash = PasswordUtil.hashPassword(newPassword.trim());
            boolean ok = usersDAO.updatePasswordHash(user.getUser_id(), hash);
            if (!ok) {
                request.setAttribute("error", "Unable to update password.");
                request.getRequestDispatcher("/customer/reset-password.jsp").forward(request, response);
                return;
            }

            response.sendRedirect(request.getContextPath() + "/customer/login?reset=success");
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }
}

