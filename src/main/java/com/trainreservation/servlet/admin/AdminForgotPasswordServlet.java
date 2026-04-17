package com.trainreservation.servlet.admin;

import com.trainreservation.dao.UsersDAO;
import com.trainreservation.model.User;
import com.trainreservation.util.ResetTokenUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;
import java.util.regex.Pattern;

@WebServlet("/admin/forgot-password")
public class AdminForgotPasswordServlet extends HttpServlet {

    private final UsersDAO usersDAO = new UsersDAO();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("/admin/forgot-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String email = trimToNull(request.getParameter("email"));
        String message = null;

        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            message = "Please enter a valid email.";
            request.setAttribute("message", message);
            request.getRequestDispatcher("/admin/forgot-password.jsp").forward(request, response);
            return;
        }

        try {
            User user = usersDAO.findByEmail(email);
            if (user == null || user.getRole() == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
                // Avoid user enumeration; still show generic message.
                message = "If an admin account exists for that email, a reset link will be generated.";
                request.setAttribute("message", message);
                request.getRequestDispatcher("/admin/forgot-password.jsp").forward(request, response);
                return;
            }

            String token = ResetTokenUtil.generateToken(email, "ADMIN", Duration.ofMinutes(30));
            response.sendRedirect(request.getContextPath() + "/admin/reset-password?token=" + token);
        } catch (SQLException e) {
            throw new ServletException("Database error", e);
        }
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}

