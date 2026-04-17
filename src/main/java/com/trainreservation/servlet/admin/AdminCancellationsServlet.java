package com.trainreservation.servlet.admin;

import com.trainreservation.service.AdminBookingService;
import com.trainreservation.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/cancellations")
public class AdminCancellationsServlet extends HttpServlet {

    private final AdminBookingService adminBookingService = new AdminBookingService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            List<CancellationRow> rows = queryPendingCancellations();
            request.setAttribute("cancellations", rows);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to load cancellations.");
        }

        request.getRequestDispatcher("/admin/cancellations.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "process";

        if ("process".equalsIgnoreCase(action)) {
            long cancelId = Long.parseLong(request.getParameter("cancelId"));
            try {
                adminBookingService.processCancellationRequest(cancelId);
                response.sendRedirect(request.getContextPath() + "/admin/bookings");
                return;
            } catch (Exception e) {
                request.setAttribute("error", "Unable to process cancellation: " + e.getMessage());
            }
        }
        doGet(request, response);
    }

    private List<CancellationRow> queryPendingCancellations() throws Exception {
        String sql =
                "SELECT c.cancel_id, c.pnr, c.cancelled_at, c.refund_amount, c.refund_status, " +
                "b.train_id, b.journey_date, b.class_type, t.train_number, t.train_name, u.name AS customer_name " +
                "FROM cancellations c " +
                "JOIN bookings b ON b.pnr=c.pnr " +
                "JOIN trains t ON t.train_id=b.train_id " +
                "JOIN users u ON u.user_id=b.user_id " +
                "WHERE c.refund_status='PENDING' " +
                "ORDER BY c.cancelled_at DESC";

        List<CancellationRow> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                CancellationRow r = new CancellationRow();
                r.cancelId = rs.getLong("cancel_id");
                r.pnr = rs.getString("pnr");
                r.cancelledAt = rs.getTimestamp("cancelled_at");
                r.refundAmount = rs.getBigDecimal("refund_amount");
                r.refundStatus = rs.getString("refund_status");
                r.trainId = rs.getLong("train_id");
                r.journeyDate = rs.getDate("journey_date").toLocalDate();
                r.classType = rs.getString("class_type");
                r.trainNumber = rs.getString("train_number");
                r.trainName = rs.getString("train_name");
                r.customerName = rs.getString("customer_name");
                out.add(r);
            }
        }
        return out;
    }

    public static class CancellationRow {
        public long cancelId;
        public String pnr;
        public java.sql.Timestamp cancelledAt;
        public java.math.BigDecimal refundAmount;
        public String refundStatus;
        public long trainId;
        public java.time.LocalDate journeyDate;
        public String classType;
        public String trainNumber;
        public String trainName;
        public String customerName;
    }
}

