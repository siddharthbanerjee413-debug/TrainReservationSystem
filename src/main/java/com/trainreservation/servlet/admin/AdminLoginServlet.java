package com.trainreservation.servlet.admin;

import com.trainreservation.dao.UsersDAO;
import com.trainreservation.model.User;
import com.trainreservation.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Random;
import java.util.regex.Pattern;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private final UsersDAO usersDAO = new UsersDAO();
    private final Random random = new Random();
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(true);
        int a = 1 + random.nextInt(9);
        int b = 1 + random.nextInt(9);
        session.setAttribute("captchaA", a);
        session.setAttribute("captchaB", b);
        request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(true);

        String email = trimToNull(request.getParameter("email"));
        String password = request.getParameter("password");
        String captchaAnswerStr = trimToNull(request.getParameter("captchaAnswer"));

        String error = null;
        if (email == null || password == null || captchaAnswerStr == null) {
            error = "All fields are required.";
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            error = "Please enter a valid email address.";
        } else if (password.isBlank()) {
            error = "Password cannot be empty.";
        }

        Integer expectedA = (Integer) session.getAttribute("captchaA");
        Integer expectedB = (Integer) session.getAttribute("captchaB");
        int expected = (expectedA == null || expectedB == null) ? Integer.MIN_VALUE : expectedA + expectedB;
        if (error == null) {
            try {
                int submitted = Integer.parseInt(captchaAnswerStr);
                if (submitted != expected) error = "CAPTCHA failed. Please try again.";
            } catch (NumberFormatException e) {
                error = "CAPTCHA must be a number.";
            }
        }

        if (error != null) {
            // Re-show page with a new captcha.
            int a = 1 + random.nextInt(9);
            int b = 1 + random.nextInt(9);
            session.setAttribute("captchaA", a);
            session.setAttribute("captchaB", b);
            request.setAttribute("error", error);
            request.setAttribute("email", email);
            request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
            return;
        }

        session.removeAttribute("captchaA");
        session.removeAttribute("captchaB");

        try {
            User user = usersDAO.findByEmail(email);
            if (user == null || user.getRole() == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
                throw new ServletException("Invalid credentials.");
            }
            if (user.isIs_disabled()) {
                request.setAttribute("error", "Your account is disabled.");
                request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
                return;
            }

            boolean ok = PasswordUtil.verifyPassword(password, user.getPassword_hash());
            if (!ok) {
                request.setAttribute("error", "Invalid email or password.");
                request.getRequestDispatcher("/admin/login.jsp").forward(request, response);
                return;
            }

            session.setAttribute("userId", user.getUser_id());
            session.setAttribute("role", "ADMIN");
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getName());
            response.sendRedirect(request.getContextPath() + "/admin/dashboard");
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

