package com.trainreservation.servlet.admin;

import com.trainreservation.dao.StationsDAO;
import com.trainreservation.dao.TrainsDAO;
import com.trainreservation.model.Station;
import com.trainreservation.model.Train;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/stations")
public class AdminStationsServlet extends HttpServlet {

    private final StationsDAO stationsDAO = new StationsDAO();
    private final TrainsDAO trainsDAO = new TrainsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String stationIdStr = request.getParameter("stationId");
        Station editing = null;
        if (stationIdStr != null && !stationIdStr.isBlank()) {
            editing = safeFindStation(stationIdStr);
        }

        try {
            List<Station> stations = stationsDAO.findAll();
            List<Train> trains = trainsDAO.findAll();
            request.setAttribute("stations", stations);
            request.setAttribute("trains", trains);
        } catch (SQLException e) {
            request.setAttribute("error", "Unable to load stations.");
        }
        request.setAttribute("editingStation", editing);
        request.getRequestDispatcher("/admin/stations.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "save";

        try {
            if ("delete".equalsIgnoreCase(action)) {
                long stationId = Long.parseLong(request.getParameter("stationId"));
                stationsDAO.delete(stationId);
                response.sendRedirect(request.getContextPath() + "/admin/stations");
                return;
            }

            Station station = new Station();
            String stationIdStr = request.getParameter("stationId");
            if (stationIdStr != null && !stationIdStr.isBlank()) {
                station.setStation_id(Long.parseLong(stationIdStr));
            }
            station.setStation_name(trimToNull(request.getParameter("stationName")));
            station.setStation_code(trimToNull(request.getParameter("stationCode")));
            station.setCity(trimToNull(request.getParameter("city")));

            if (station.getStation_id() == null) {
                stationsDAO.create(station);
            } else {
                stationsDAO.update(station);
            }
            response.sendRedirect(request.getContextPath() + "/admin/stations");
        } catch (Exception e) {
            request.setAttribute("error", "Unable to save station: " + e.getMessage());
            doGet(request, response);
        }
    }

    private Station safeFindStation(String stationIdStr) {
        try {
            return stationsDAO.findById(Long.parseLong(stationIdStr));
        } catch (Exception ignored) {
            return null;
        }
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}

