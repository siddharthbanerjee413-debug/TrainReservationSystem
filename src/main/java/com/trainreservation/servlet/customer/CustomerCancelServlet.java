package com.trainreservation.servlet.customer;

import com.trainreservation.dao.BookingsDAO;
import com.trainreservation.dao.CancellationsDAO;
import com.trainreservation.model.Booking;
import com.trainreservation.model.Cancellation;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@WebServlet("/customer/cancel")
public class CustomerCancelServlet extends HttpServlet {

    private BookingsDAO bookingsDAO    = new BookingsDAO();
    private CancellationsDAO cancelDAO = new CancellationsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        try {
            String pnr      = req.getParameter("pnr");
            Booking booking = bookingsDAO.findByPnr(pnr);
            BigDecimal refund = calculateRefund(booking);
            req.setAttribute("booking", booking);
            req.setAttribute("refund",  refund);
        } catch (Exception e) {
            req.setAttribute("error", "Could not load: " + e.getMessage());
        }
        req.getRequestDispatcher("/customer/cancel.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        try {
            String pnr      = req.getParameter("pnr");
            Booking booking = bookingsDAO.findByPnr(pnr);
            BigDecimal refund = calculateRefund(booking);

            bookingsDAO.updateBookingStatus(pnr, "CANCELLED");

            Cancellation c = new Cancellation();
            c.setPnr(pnr);
            c.setCancelled_at(new Timestamp(System.currentTimeMillis()));
            c.setRefund_amount(refund);
            c.setRefund_status("PENDING");
            cancelDAO.create(c);
        } catch (Exception e) {
            req.setAttribute("error", "Cancellation failed: " + e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + "/customer/my-bookings?cancelled=true");
    }

    private BigDecimal calculateRefund(Booking booking) {
        if (booking == null || booking.getTotal_fare() == null) return BigDecimal.ZERO;
        LocalDate journey = booking.getJourney_date();
        if (journey == null) return BigDecimal.ZERO;
        long hoursLeft = ChronoUnit.HOURS.between(
                LocalDateTime.now(), journey.atStartOfDay());
        BigDecimal fare = booking.getTotal_fare();
        if (hoursLeft > 48) return fare.multiply(new BigDecimal("0.90"));
        if (hoursLeft > 24) return fare.multiply(new BigDecimal("0.75"));
        if (hoursLeft > 0)  return fare.multiply(new BigDecimal("0.50"));
        return BigDecimal.ZERO;
    }
}
