package com.trainreservation.servlet.admin;

import com.trainreservation.service.AdminBookingService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/admin/promotions/wl-to-cnf")
public class AdminWlToCnfServlet extends HttpServlet {

    private final AdminBookingService adminBookingService = new AdminBookingService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String trainIdStr = request.getParameter("trainId");
        String dateStr = request.getParameter("journeyDate");
        String classType = request.getParameter("classType");

        if (trainIdStr == null || dateStr == null || classType == null) {
            response.sendRedirect(request.getContextPath() + "/admin/bookings");
            return;
        }

        long trainId = Long.parseLong(trainIdStr);
        LocalDate date = LocalDate.parse(dateStr);

        try {
            boolean ok = adminBookingService.promoteFirstWaitlistToConfirmed(trainId, date, classType);
            response.sendRedirect(request.getContextPath() + "/admin/bookings" + (ok ? "?promoted=1" : "?promoted=0"));
        } catch (Exception e) {
            response.sendRedirect(request.getContextPath() + "/admin/bookings?promoted=0");
        }
    }
}

