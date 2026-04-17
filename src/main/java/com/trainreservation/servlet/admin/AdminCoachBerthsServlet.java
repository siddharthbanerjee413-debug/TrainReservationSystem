package com.trainreservation.servlet.admin;

import com.trainreservation.dao.BerthsDAO;
import com.trainreservation.dao.CoachesDAO;
import com.trainreservation.dao.TrainsDAO;
import com.trainreservation.model.Berth;
import com.trainreservation.model.Coach;
import com.trainreservation.model.Train;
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
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/coach-berths")
public class AdminCoachBerthsServlet extends HttpServlet {

    private final CoachesDAO coachesDAO = new CoachesDAO();
    private final BerthsDAO berthsDAO = new BerthsDAO();
    private final TrainsDAO trainsDAO = new TrainsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String trainIdStr = request.getParameter("trainId");
        if (trainIdStr == null || trainIdStr.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/trains");
            return;
        }
        long trainId = Long.parseLong(trainIdStr);

        String coachIdStr = request.getParameter("coachId");
        Long coachId = null;
        if (coachIdStr != null && !coachIdStr.isBlank()) coachId = Long.parseLong(coachIdStr);

        LocalDate journeyDate = LocalDate.now();
        String journeyDateStr = request.getParameter("journeyDate");
        if (journeyDateStr != null && !journeyDateStr.isBlank()) {
            journeyDate = LocalDate.parse(journeyDateStr);
        }

        try {
            Train train = trainsDAO.findById(trainId);
            List<Coach> coaches = coachesDAO.findByTrainId(trainId);
            if (coachId == null && !coaches.isEmpty()) coachId = coaches.get(0).getCoach_id();

            List<Berth> berths = coachId != null ? berthsDAO.findByCoachId(coachId) : List.of();
            Map<Long, String> berthStatus = computeSeatStatus(trainId, journeyDate, coachId, berths);

            request.setAttribute("train", train);
            request.setAttribute("coaches", coaches);
            request.setAttribute("coachId", coachId);
            request.setAttribute("berths", berths);
            request.setAttribute("berthStatus", berthStatus);
            request.setAttribute("journeyDate", journeyDate.toString());
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to load coach/berth setup.");
        }

        request.getRequestDispatcher("/admin/coach-berths.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "addCoach";

        try {
            if ("addCoach".equalsIgnoreCase(action)) {
                long trainId = Long.parseLong(request.getParameter("trainId"));
                String coachType = request.getParameter("coachType");
                // total seats are determined by schema rules based on coach_type.
                // We'll store total_seats directly as the known seat counts.
                int totalSeats = totalSeatsForCoachType(coachType);

                Coach coach = new Coach();
                coach.setTrain_id(trainId);
                coach.setCoach_type(coachType);
                coach.setCoach_name(coachType + "-" + System.currentTimeMillis());
                coach.setTotal_seats(totalSeats);
                long coachId = coachesDAO.create(coach);

                callGenerateBerthsForCoach(coachId);

                response.sendRedirect(request.getContextPath() + "/admin/coach-berths?trainId=" + trainId + "&coachId=" + coachId);
                return;
            }
        } catch (Exception e) {
            request.setAttribute("error", "Unable to save coach: " + e.getMessage());
        }
        doGet(request, response);
    }

    private int totalSeatsForCoachType(String coachType) {
        if ("SL".equalsIgnoreCase(coachType)) return 72;
        if ("3AC".equalsIgnoreCase(coachType)) return 64;
        if ("2AC".equalsIgnoreCase(coachType)) return 46;
        if ("1AC".equalsIgnoreCase(coachType)) return 24;
        return 0;
    }

    private void callGenerateBerthsForCoach(long coachId) throws SQLException {
        String sql = "CALL GenerateBerthsForCoach(?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, coachId);
            ps.execute();
        }
    }

    private Map<Long, String> computeSeatStatus(long trainId, LocalDate journeyDate, Long coachId, List<Berth> berths) throws SQLException {
        Map<Long, String> status = new HashMap<>();
        if (coachId == null) return status;

        String sql =
                "SELECT p.allotted_berth_id, p.allotted_status " +
                "FROM passengers p " +
                "JOIN bookings b ON b.pnr=p.pnr " +
                "JOIN berths br ON br.berth_id=p.allotted_berth_id " +
                "WHERE b.train_id=? AND b.journey_date=? AND b.class_type=? " +
                "  AND p.allotted_berth_id IS NOT NULL " +
                "  AND b.booking_status <> 'CANCELLED' ";

        // b.class_type is the same as coach_type in our design.
        // We infer coach_type by looking at the berths' coach_id (coachId).
        String classType = null;
        if (!berths.isEmpty()) {
            // berth list belongs to coachId only.
            // We'll map by berth coach_id but need coach_type; simplest: query coach_type from coaches.
        }

        String inferCoachTypeSql = "SELECT coach_type FROM coaches WHERE coach_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement psInfer = con.prepareStatement(inferCoachTypeSql)) {
            psInfer.setLong(1, coachId);
            try (ResultSet rs = psInfer.executeQuery()) {
                if (rs.next()) classType = rs.getString("coach_type");
            }
        }
        if (classType == null) classType = "";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, trainId);
            ps.setDate(2, java.sql.Date.valueOf(journeyDate));
            ps.setString(3, classType);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long berthId = rs.getLong("allotted_berth_id");
                    String allottedStatus = rs.getString("allotted_status");
                    // Red beats yellow beats green.
                    if ("CONFIRMED".equalsIgnoreCase(allottedStatus)) {
                        status.put(berthId, "CONFIRMED");
                    } else if ("RAC".equalsIgnoreCase(allottedStatus)) {
                        status.putIfAbsent(berthId, "RAC");
                    }
                }
            }
        }
        // Mark everything else as available in JSP.
        return status;
    }
}

