package com.trainreservation.servlet.admin;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.trainreservation.util.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/bookings")
public class AdminBookingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            LocalDate from = parseDateOrDefault(request.getParameter("fromDate"), LocalDate.now().minusDays(7));
            LocalDate to = parseDateOrDefault(request.getParameter("toDate"), LocalDate.now());
            String trainNumber = trimToNull(request.getParameter("trainNumber"));
            String status = trimToNull(request.getParameter("status"));
            String pnr = trimToNull(request.getParameter("pnr"));

            List<BookingRow> rows = queryBookings(from, to, trainNumber, status, pnr);
            request.setAttribute("bookings", rows);
            request.setAttribute("fromDate", from.toString());
            request.setAttribute("toDate", to.toString());
            request.setAttribute("trainNumber", trainNumber);
            request.setAttribute("status", status);
            request.setAttribute("pnr", pnr);

        } catch (Exception e) {
            request.setAttribute("error", "Unable to load bookings.");
        }

        request.getRequestDispatcher("/admin/bookings.jsp").forward(request, response);
    }

    private List<BookingRow> queryBookings(LocalDate from, LocalDate to, String trainNumber, String status, String pnr) throws Exception {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT b.pnr, b.journey_date, b.class_type, b.total_fare, b.booking_status, ")
                .append("t.train_id, t.train_number, t.train_name, u.email, u.name, b.booked_at, c.cancel_id, c.refund_status ")
                .append("FROM bookings b ")
                .append("JOIN trains t ON t.train_id=b.train_id ")
                .append("JOIN users u ON u.user_id=b.user_id ")
                .append("LEFT JOIN cancellations c ON c.pnr=b.pnr AND c.refund_status='PENDING' ")
                .append("WHERE b.journey_date BETWEEN ? AND ? ");

        List<Object> params = new ArrayList<>();
        params.add(java.sql.Date.valueOf(from));
        params.add(java.sql.Date.valueOf(to));

        if (trainNumber != null) {
            sql.append("AND t.train_number=? ");
            params.add(trainNumber);
        }
        if (status != null) {
            sql.append("AND b.booking_status=? ");
            params.add(status);
        }
        if (pnr != null) {
            sql.append("AND b.pnr=? ");
            params.add(pnr);
        }

        sql.append("ORDER BY b.booked_at DESC");

        List<BookingRow> out = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    BookingRow r = new BookingRow();
                    r.pnr            = rs.getString("pnr");
                    r.journeyDate    = rs.getDate("journey_date").toLocalDate();
                    r.classType      = rs.getString("class_type");
                    r.totalFare      = rs.getBigDecimal("total_fare");
                    r.bookingStatus  = rs.getString("booking_status");
                    r.trainId        = rs.getLong("train_id");
                    r.trainNumber    = rs.getString("train_number");
                    r.trainName      = rs.getString("train_name");
                    r.customerName   = rs.getString("name");
                    r.bookedAt       = rs.getTimestamp("booked_at") != null
                                       ? rs.getTimestamp("booked_at").toLocalDateTime() : null;
                    long rawId = rs.getLong("cancel_id");
                    r.pendingCancelId       = rs.wasNull() ? null : rawId;
                    r.pendingCancellation   = !rs.wasNull();
                    out.add(r);
                }
            }
        }
        return out;
    }

    private LocalDate parseDateOrDefault(String v, LocalDate def) {
        try {
            if (v == null || v.isBlank()) return def;
            return LocalDate.parse(v);
        } catch (Exception e) {
            return def;
        }
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    public static class BookingRow {
        public String pnr;
    public LocalDate journeyDate;
    public String classType;
    public java.math.BigDecimal totalFare;
    public String bookingStatus;
    public long trainId;
    public String trainNumber;
    public String trainName;
    public String customerName;
    public java.time.LocalDateTime bookedAt;
    public boolean pendingCancellation;
    public Long pendingCancelId;

    public String getPnr() { return pnr; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public String getClassType() { return classType; }
    public java.math.BigDecimal getTotalFare() { return totalFare; }
    public String getBookingStatus() { return bookingStatus; }
    public long getTrainId() { return trainId; }
    public String getTrainNumber() { return trainNumber; }
    public String getTrainName() { return trainName; }
    public String getCustomerName() { return customerName; }
    public java.time.LocalDateTime getBookedAt() { return bookedAt; }
    public boolean isPendingCancellation() { return pendingCancellation; }
    public Long getPendingCancelId() { return pendingCancelId; }
    }
}


