package com.trainreservation.servlet.customer;

import com.trainreservation.dao.BookingsDAO;
import com.trainreservation.dao.PassengersDAO;
import com.trainreservation.model.Booking;
import com.trainreservation.model.Passenger;
import com.trainreservation.service.PNRGenerator;
import com.trainreservation.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

@WebServlet("/customer/booking")
public class CustomerBookingServlet extends HttpServlet {

    private BookingsDAO bookingsDAO = new BookingsDAO();
    private PassengersDAO passDAO   = new PassengersDAO();
    private PNRGenerator pnrGen     = new PNRGenerator();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        req.setAttribute("trainId",     req.getParameter("trainId"));
        req.setAttribute("journeyDate", req.getParameter("journeyDate"));
        req.setAttribute("source",      req.getParameter("source"));
        req.setAttribute("destination", req.getParameter("destination"));
        req.setAttribute("classType",   req.getParameter("classType"));
        req.getRequestDispatcher("/customer/booking.jsp").forward(req, resp);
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
            long userId      = ((Number) session.getAttribute("userId")).longValue();
            long trainId     = Long.parseLong(req.getParameter("trainId"));
            String classType = req.getParameter("classType");
            if (classType == null || classType.isEmpty()) classType = "SL";
            String dateStr   = req.getParameter("journeyDate");
            LocalDate jDate  = LocalDate.parse(dateStr);

            String[] names   = req.getParameterValues("passengerName");
            String[] ages    = req.getParameterValues("passengerAge");
            String[] genders = req.getParameterValues("passengerGender");
            String[] berths  = req.getParameterValues("berthPreference");

            if (names == null || names.length == 0) {
                req.setAttribute("error", "Please add at least one passenger.");
                req.getRequestDispatcher("/customer/booking.jsp").forward(req, resp);
                return;
            }

            String pnr = pnrGen.generateUniquePnr();

            BigDecimal farePerPassenger = new BigDecimal("500.00");
            BigDecimal totalFare = farePerPassenger.multiply(new BigDecimal(names.length));

            Booking booking = new Booking();
            booking.setPnr(pnr);
            booking.setUser_id(userId);
            booking.setTrain_id(trainId);
            booking.setJourney_date(jDate);
            booking.setClass_type(classType);
            booking.setTotal_fare(totalFare);
            booking.setBooking_status("CONFIRMED");
            booking.setBooked_at(new Timestamp(System.currentTimeMillis()));
            bookingsDAO.create(booking);

            for (int i = 0; i < names.length; i++) {
                Passenger p = new Passenger();
                p.setPnr(pnr);
                p.setName(names[i]);
                p.setAge(Integer.parseInt(ages[i]));
                p.setGender(genders[i]);
                String berthPref = (berths != null && i < berths.length) ? berths[i] : "NoPreference";
                p.setBerth_preference(berthPref);
                p.setIs_senior_citizen(false);
                p.setIs_disabled(false);

                // Smart berth allocation
                Long berthId = allocateBerth(trainId, classType, jDate, berthPref, genders[i]);
                if (berthId != null) {
                    p.setAllotted_berth_id(berthId);
                    p.setAllotted_status("CONFIRMED");
                } else {
                    // Check RAC
                    Long racBerth = allocateRAC(trainId, classType);
                    if (racBerth != null) {
                        p.setAllotted_berth_id(racBerth);
                        p.setAllotted_status("RAC");
                    } else {
                        p.setAllotted_berth_id(null);
                        p.setAllotted_status("WAITLIST");
                    }
                }
                passDAO.create(p);
            }

            resp.sendRedirect(req.getContextPath() + "/customer/ticket?pnr=" + pnr);
        } catch (Exception e) {
            req.setAttribute("error", "Booking failed: " + e.getMessage());
            req.getRequestDispatcher("/customer/booking.jsp").forward(req, resp);
        }
    }

    private Long allocateBerth(long trainId, String classType, LocalDate journeyDate,
                                String berthPref, String gender) throws Exception {
        // Build berth type priority
        String berthTypeFilter = "";
        if ("Lower".equals(berthPref)) {
            berthTypeFilter = "AND b.berth_type = 'Lower'";
        } else if ("Middle".equals(berthPref)) {
            berthTypeFilter = "AND b.berth_type = 'Middle'";
        } else if ("Upper".equals(berthPref)) {
            berthTypeFilter = "AND b.berth_type = 'Upper'";
        } else if ("SideLower".equals(berthPref)) {
            berthTypeFilter = "AND b.berth_type = 'SideLower'";
        } else if ("SideUpper".equals(berthPref)) {
            berthTypeFilter = "AND b.berth_type = 'SideUpper'";
        }

        String sql = "SELECT b.berth_id, b.berth_number, b.berth_type, c.coach_name " +
                     "FROM berths b " +
                     "JOIN coaches c ON c.coach_id = b.coach_id " +
                     "WHERE c.train_id = ? AND c.coach_type = ? " +
                     "AND b.is_rac = 0 " +
                     berthTypeFilter +
                     " AND b.berth_id NOT IN (" +
                     "  SELECT p.allotted_berth_id FROM passengers p " +
                     "  JOIN bookings bk ON bk.pnr = p.pnr " +
                     "  WHERE bk.train_id = ? AND bk.journey_date = ? " +
                     "  AND bk.booking_status != 'CANCELLED' " +
                     "  AND p.allotted_berth_id IS NOT NULL" +
                     ") LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setString(2, classType);
            ps.setLong(3, trainId);
            ps.setDate(4, Date.valueOf(journeyDate));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("berth_id");
            }
        }

        // If preferred not found, get any available berth
        if (!berthTypeFilter.isEmpty()) {
            return allocateBerth(trainId, classType, journeyDate, "NoPreference", gender);
        }
        return null;
    }

    private Long allocateRAC(long trainId, String classType) throws Exception {
        String sql = "SELECT b.berth_id FROM berths b " +
                     "JOIN coaches c ON c.coach_id = b.coach_id " +
                     "WHERE c.train_id = ? AND c.coach_type = ? " +
                     "AND b.is_rac = 1 " +
                     "AND (SELECT COUNT(*) FROM passengers p " +
                     "     WHERE p.allotted_berth_id = b.berth_id " +
                     "     AND p.allotted_status = 'RAC') < 2 " +
                     "LIMIT 1";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setString(2, classType);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("berth_id");
            }
        }
        return null;
    }
}