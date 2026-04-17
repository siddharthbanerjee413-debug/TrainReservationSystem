package com.trainreservation.servlet.admin;

import com.trainreservation.service.AdminBookingService;
import com.trainreservation.service.AdminBookingService.DailyBookings;
import com.trainreservation.service.AdminBookingService.DashboardStats;
import com.trainreservation.service.AdminBookingService.TopRoute;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private final AdminBookingService adminBookingService = new AdminBookingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            LocalDate today = LocalDate.now();
            DashboardStats stats = adminBookingService.getDashboardStats(today);
            request.setAttribute("totalTrains", stats.totalTrains);
            request.setAttribute("totalBookingsToday", stats.totalBookingsToday);
            request.setAttribute("totalRevenueToday", stats.totalRevenueToday);
            request.setAttribute("activeWaitlists", stats.activeWaitlists);

            List<TopRoute> topRoutes = adminBookingService.getTopRoutes(today.minusDays(30), today, 5);
            StringBuilder topLabels = new StringBuilder();
            StringBuilder topCounts = new StringBuilder();
            for (int i = 0; i < topRoutes.size(); i++) {
                TopRoute tr = topRoutes.get(i);
                if (i > 0) {
                    topLabels.append(",");
                    topCounts.append(",");
                }
                topLabels.append("\"").append(tr.label.replace("\"", "")).append("\"");
                topCounts.append(tr.count);
            }
            request.setAttribute("topRoutesLabelsJson", topLabels.toString());
            request.setAttribute("topRoutesCountsJson", topCounts.toString());

            List<DailyBookings> last7 = adminBookingService.getBookingsLast7Days(today);
            StringBuilder dailyLabels = new StringBuilder();
            StringBuilder dailyCounts = new StringBuilder();
            for (int i = 0; i < last7.size(); i++) {
                DailyBookings db = last7.get(i);
                if (i > 0) {
                    dailyLabels.append(",");
                    dailyCounts.append(",");
                }
                dailyLabels.append("\"").append(db.date.toString()).append("\"");
                dailyCounts.append(db.count);
            }
            request.setAttribute("dailyLabelsJson", dailyLabels.toString());
            request.setAttribute("dailyCountsJson", dailyCounts.toString());
        } catch (Exception e) {
            request.setAttribute("dashboardError", "Unable to load dashboard stats.");
        }

        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}

