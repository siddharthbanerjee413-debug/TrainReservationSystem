package com.trainreservation.servlet.customer;

import com.trainreservation.dao.StationsDAO;
import com.trainreservation.dao.TrainsDAO;
import com.trainreservation.model.Station;
import com.trainreservation.model.Train;
import com.trainreservation.util.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/customer/search")
public class CustomerSearchServlet extends HttpServlet {

    private StationsDAO stationsDAO = new StationsDAO();
    private TrainsDAO trainsDAO = new TrainsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        try {
            req.setAttribute("stations", stationsDAO.findAll());
        } catch (Exception e) {
            req.setAttribute("stations", new ArrayList<>());
        }
        req.getRequestDispatcher("/customer/search.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        String sourceCode  = req.getParameter("source");
        String destCode    = req.getParameter("destination");
        String dateStr     = req.getParameter("journeyDate");
        String classType   = req.getParameter("classType");

        try {
            List<Station> stations = stationsDAO.findAll();
            req.setAttribute("stations", stations);

            if (sourceCode == null || sourceCode.isEmpty() ||
                destCode == null || destCode.isEmpty() ||
                dateStr == null || dateStr.isEmpty()) {
                req.setAttribute("error", "Please fill all fields.");
                req.getRequestDispatcher("/customer/search.jsp").forward(req, resp);
                return;
            }

            List<Train> trains = searchTrains(sourceCode, destCode);
            req.setAttribute("trains",      trains);
            req.setAttribute("source",      sourceCode);
            req.setAttribute("destination", destCode);
            req.setAttribute("journeyDate", dateStr);
            req.setAttribute("classType",   classType);

        } catch (Exception e) {
            req.setAttribute("error", "Search error: " + e.getMessage());
        }
        req.getRequestDispatcher("/customer/search.jsp").forward(req, resp);
    }

    private List<Train> searchTrains(String sourceCode, String destCode) throws Exception {
        String sql = "SELECT DISTINCT t.* FROM trains t " +
                     "JOIN routes r1 ON r1.train_id = t.train_id " +
                     "JOIN routes r2 ON r2.train_id = t.train_id " +
                     "JOIN stations s1 ON s1.station_id = r1.station_id " +
                     "JOIN stations s2 ON s2.station_id = r2.station_id " +
                     "WHERE s1.station_code = ? AND s2.station_code = ? " +
                     "AND r1.stop_number < r2.stop_number " +
                     "AND t.is_active = 1";
        List<Train> result = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, sourceCode);
            ps.setString(2, destCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Train t = new Train();
                    t.setTrain_id(rs.getLong("train_id"));
                    t.setTrain_number(rs.getString("train_number"));
                    t.setTrain_name(rs.getString("train_name"));
                    t.setTrain_type(rs.getString("train_type"));
                    t.setDays_running(rs.getString("days_running"));
                    t.setIs_active(rs.getBoolean("is_active"));
                    result.add(t);
                }
            }
        }
        return result;
    }
}