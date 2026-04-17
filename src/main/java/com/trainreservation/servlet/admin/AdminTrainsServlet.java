package com.trainreservation.servlet.admin;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import com.trainreservation.dao.TrainsDAO;
import com.trainreservation.model.Train;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin/trains")
public class AdminTrainsServlet extends HttpServlet {

    private final TrainsDAO trainsDAO = new TrainsDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            String trainIdStr = request.getParameter("trainId");
            Train editing = null;
            if (trainIdStr != null && !trainIdStr.isBlank()) {
                long trainId = Long.parseLong(trainIdStr);
                editing = trainsDAO.findById(trainId);
            }
            request.setAttribute("trains", trainsDAO.findAll());
            request.setAttribute("editingTrain", editing);
        } catch (Exception e) {
            request.setAttribute("error", "Unable to load trains: " + e.getMessage());
        }

        request.getRequestDispatcher("/admin/trains.jsp").forward(request, response);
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
                long trainId = Long.parseLong(request.getParameter("trainId"));
                trainsDAO.delete(trainId);
                response.sendRedirect(request.getContextPath() + "/admin/trains");
                return;
            }

            if ("toggle".equalsIgnoreCase(action)) {
                long trainId = Long.parseLong(request.getParameter("trainId"));
                Train t = trainsDAO.findById(trainId);
                if (t != null) {
                    t.setIs_active(!t.isIs_active());
                    trainsDAO.update(t);
                }
                response.sendRedirect(request.getContextPath() + "/admin/trains");
                return;
            }

            Train train = new Train();
            String trainIdStr = request.getParameter("trainId");
            if (trainIdStr != null && !trainIdStr.isBlank()) {
                train.setTrain_id(Long.parseLong(trainIdStr));
            }

            train.setTrain_number(trimToNull(request.getParameter("trainNumber")));
            train.setTrain_name(trimToNull(request.getParameter("trainName")));
            train.setTrain_type(trimToNull(request.getParameter("trainType")));
            train.setDays_running(buildDaysRunning(request));
            train.setIs_active(request.getParameter("isActive") != null);

            if (train.getTrain_id() == null) {
                trainsDAO.create(train);
            } else {
                trainsDAO.update(train);
            }

            response.sendRedirect(request.getContextPath() + "/admin/trains");
        } catch (Exception e) {
            request.setAttribute("error", "Unable to save train: " + e.getMessage());
            doGet(request, response);
        }
    }

    private String buildDaysRunning(HttpServletRequest request) {
        Set<String> days = new HashSet<>();
        if (request.getParameter("mon") != null) days.add("Mon");
        if (request.getParameter("tue") != null) days.add("Tue");
        if (request.getParameter("wed") != null) days.add("Wed");
        if (request.getParameter("thu") != null) days.add("Thu");
        if (request.getParameter("fri") != null) days.add("Fri");
        if (request.getParameter("sat") != null) days.add("Sat");
        if (request.getParameter("sun") != null) days.add("Sun");
        if (days.isEmpty()) return "";
        String[] order = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        return String.join(",", Arrays.stream(order).filter(days::contains).toList());
    }

    private String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
