package com.trainreservation.servlet.admin;

import com.trainreservation.dao.BerthsDAO;
import com.trainreservation.dao.CoachesDAO;
import com.trainreservation.dao.PassengersDAO;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/manifest")
public class AdminManifestServlet extends HttpServlet {

    private final TrainsDAO trainsDAO = new TrainsDAO();
    private final CoachesDAO coachesDAO = new CoachesDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String trainIdStr = request.getParameter("trainId");
        String dateStr = request.getParameter("journeyDate");
        String classType = request.getParameter("classType");

        if (trainIdStr == null || trainIdStr.isBlank() || dateStr == null || dateStr.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/admin/bookings");
            return;
        }

        long trainId = Long.parseLong(trainIdStr);
        LocalDate journeyDate = LocalDate.parse(dateStr);

        try {
            Train train = trainsDAO.findById(trainId);
            List<Coach> coaches = coachesDAO.findByTrainId(trainId);

            List<CoachManifest> manifests = buildManifests(trainId, journeyDate, classType, coaches);

            request.setAttribute("train", train);
            request.setAttribute("journeyDate", journeyDate.toString());
            request.setAttribute("classType", classType);
            request.setAttribute("manifests", manifests);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to build passenger manifest.");
        }

        request.getRequestDispatcher("/admin/manifest.jsp").forward(request, response);
    }

    private List<CoachManifest> buildManifests(long trainId, LocalDate journeyDate, String classType, List<Coach> coaches) throws Exception {
        Map<Long, CoachManifest> byCoachId = new HashMap<>();

        for (Coach c : coaches) {
            if (classType != null && !classType.isBlank() && !"ALL".equalsIgnoreCase(classType)) {
                if (!c.getCoach_type().equalsIgnoreCase(classType)) continue;
            }
            byCoachId.put(c.getCoach_id(), new CoachManifest(c.getCoach_id(), c.getCoach_type()));
        }

        String sql =
                "SELECT c.coach_id, c.coach_type, br.berth_id, br.berth_number, br.berth_type, " +
                        "p.name AS passenger_name, p.allotted_status AS passenger_status " +
                " , b.booking_status AS booking_status " +
                "FROM coaches c " +
                "JOIN berths br ON br.coach_id=c.coach_id " +
                "LEFT JOIN passengers p ON p.allotted_berth_id=br.berth_id " +
                "LEFT JOIN bookings b ON b.pnr=p.pnr AND b.journey_date=? AND b.train_id=? AND b.class_type=c.coach_type AND b.booking_status <> 'CANCELLED' " +
                "WHERE c.train_id=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, java.sql.Date.valueOf(journeyDate));
            ps.setLong(2, trainId);
            ps.setLong(3, trainId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long coachId = rs.getLong("coach_id");
                    CoachManifest cm = byCoachId.get(coachId);
                    if (cm == null) continue;

                    long berthId = rs.getLong("berth_id");
                    int berthNumber = rs.getInt("berth_number");
                    String berthType = rs.getString("berth_type");

                    BerthManifest bm = cm.berths.computeIfAbsent(berthId, k -> new BerthManifest(berthId, berthNumber, berthType));

                    String passengerName = rs.getString("passenger_name");
                    String passengerStatus = rs.getString("passenger_status");
                    String bookingStatus = rs.getString("booking_status");
                    if (passengerName == null || bookingStatus == null) {
                        // No valid booking occupant for this date (or booking was cancelled).
                        continue;
                    }

                    if ("CONFIRMED".equalsIgnoreCase(passengerStatus)) {
                        bm.confirmedNames.add(passengerName);
                    } else if ("RAC".equalsIgnoreCase(passengerStatus)) {
                        bm.racNames.add(passengerName);
                    }
                }
            }
        }

        // Waitlist passengers (not allocated to a berth yet)
        Map<String, List<String>> waitlistByClass = new HashMap<>();
        String sqlWait =
                "SELECT b.class_type, p.name " +
                "FROM bookings b " +
                "JOIN passengers p ON p.pnr=b.pnr " +
                "WHERE b.train_id=? AND b.journey_date=? AND b.booking_status='WAITLIST' " +
                "  AND p.allotted_status='WAITLIST' ";
        if (classType != null && !classType.isBlank() && !"ALL".equalsIgnoreCase(classType)) {
            sqlWait += " AND b.class_type=? ";
        }
        sqlWait += " ORDER BY b.booked_at ASC, p.passenger_id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sqlWait)) {
            ps.setLong(1, trainId);
            ps.setDate(2, java.sql.Date.valueOf(journeyDate));
            if (classType != null && !classType.isBlank() && !"ALL".equalsIgnoreCase(classType)) {
                ps.setString(3, classType);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String ct = rs.getString("class_type");
                    waitlistByClass.computeIfAbsent(ct, k -> new ArrayList<>()).add(rs.getString("name"));
                }
            }
        }

        for (CoachManifest cm : byCoachId.values()) {
            cm.waitlistNames = waitlistByClass.getOrDefault(cm.coachType, List.of());
        }

        return new ArrayList<>(byCoachId.values());
    }

    public static class CoachManifest {
        public final long coachId;
        public final String coachType;
        public Map<Long, BerthManifest> berths = new HashMap<>();
        public List<String> waitlistNames = List.of();

        public CoachManifest(long coachId, String coachType) {
            this.coachId = coachId;
            this.coachType = coachType;
        }
    }

    public static class BerthManifest {
        public final long berthId;
        public final int berthNumber;
        public final String berthType;
        public List<String> confirmedNames = new ArrayList<>();
        public List<String> racNames = new ArrayList<>();

        public BerthManifest(long berthId, int berthNumber, String berthType) {
            this.berthId = berthId;
            this.berthNumber = berthNumber;
            this.berthType = berthType;
        }
    }
}

