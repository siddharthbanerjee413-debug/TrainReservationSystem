package com.trainreservation.servlet.admin;

import com.trainreservation.dao.RoutesDAO;
import com.trainreservation.dao.StationsDAO;
import com.trainreservation.dao.TrainsDAO;
import com.trainreservation.model.Route;
import com.trainreservation.model.Station;
import com.trainreservation.model.Train;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Time;
import java.util.List;

@WebServlet("/admin/routes")
public class AdminRoutesServlet extends HttpServlet {

    private final RoutesDAO routesDAO = new RoutesDAO();
    private final StationsDAO stationsDAO = new StationsDAO();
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
            response.sendRedirect(request.getContextPath() + "/admin/stations");
            return;
        }

        long trainId = Long.parseLong(trainIdStr);
        List<Route> stops;
        List<Train> trains;
        List<Station> stations;
        Route editingStop = null;
        String editingStopStationCode = null;
        String editingArrivalHHmm = null;
        String editingDepartureHHmm = null;

        String routeIdStr = request.getParameter("routeId");
        if (routeIdStr != null && !routeIdStr.isBlank()) {
            try {
                editingStop = routesDAO.findById(Long.parseLong(routeIdStr));
                if (editingStop != null && editingStop.getStation_id() != null) {
                    Station st = stationsDAO.findById(editingStop.getStation_id());
                    if (st != null) editingStopStationCode = st.getStation_code();
                }
                if (editingStop != null && editingStop.getArrival_time() != null) {
                    editingArrivalHHmm = editingStop.getArrival_time().toLocalTime().toString();
                    if (editingArrivalHHmm != null && editingArrivalHHmm.length() >= 5) editingArrivalHHmm = editingArrivalHHmm.substring(0, 5);
                }
                if (editingStop != null && editingStop.getDeparture_time() != null) {
                    editingDepartureHHmm = editingStop.getDeparture_time().toLocalTime().toString();
                    if (editingDepartureHHmm != null && editingDepartureHHmm.length() >= 5) editingDepartureHHmm = editingDepartureHHmm.substring(0, 5);
                }
            } catch (Exception ignored) {
                editingStop = null;
            }
        }

        try {
            stops = routesDAO.findByTrainId(trainId);
            trains = trainsDAO.findAll();
            stations = stationsDAO.findAll();

            request.setAttribute("trainId", trainId);
            request.setAttribute("routeStops", stops);
            request.setAttribute("trains", trains);
            request.setAttribute("stations", stations);
            request.setAttribute("editingStop", editingStop);
            request.setAttribute("editingStopStationCode", editingStopStationCode);
            request.setAttribute("editingArrivalHHmm", editingArrivalHHmm);
            request.setAttribute("editingDepartureHHmm", editingDepartureHHmm);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to load route.");
        }

        request.getRequestDispatcher("/admin/routes.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "saveStop";

        try {
            if ("deleteStop".equalsIgnoreCase(action)) {
                long routeId = Long.parseLong(request.getParameter("routeId"));
                routesDAO.delete(routeId);
                response.sendRedirect(request.getContextPath() + "/admin/routes?trainId=" + request.getParameter("trainId"));
                return;
            }

            String trainIdStr = request.getParameter("trainId");
            long trainId = Long.parseLong(trainIdStr);
            String routeIdStr = request.getParameter("routeId");

            String stationCode = trimToNull(request.getParameter("stationCode"));
            Station st = stationsDAO.findByCode(stationCode);
            if (st == null) throw new IllegalArgumentException("Invalid station code.");

            int stopNumber = Integer.parseInt(request.getParameter("stopNumber").trim());
            Time arrival = parseTime(request.getParameter("arrivalTime"));
            Time departure = parseTime(request.getParameter("departureTime"));
            int distanceFromSource = Integer.parseInt(request.getParameter("distanceFromSource").trim());

            Route r = new Route();
            if (routeIdStr != null && !routeIdStr.isBlank()) {
                r.setRoute_id(Long.parseLong(routeIdStr));
            }
            r.setTrain_id(trainId);
            r.setStation_id(st.getStation_id());
            r.setStop_number(stopNumber);
            r.setArrival_time(arrival);
            r.setDeparture_time(departure);
            r.setDistance_from_source(distanceFromSource);

            if (r.getRoute_id() == null) {
                routesDAO.create(r);
            } else {
                routesDAO.update(r);
            }

            response.sendRedirect(request.getContextPath() + "/admin/routes?trainId=" + trainId);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to save route stop: " + e.getMessage());
            doGet(request, response);
        }
    }

    private Time parseTime(String hhmm) {
        String t = trimToNull(hhmm);
        if (t == null) return null;
        if (t.length() == 5) {
            return Time.valueOf(t + ":00");
        }
        return Time.valueOf(t);
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}

