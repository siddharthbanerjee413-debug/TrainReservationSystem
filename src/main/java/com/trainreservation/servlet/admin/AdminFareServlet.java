package com.trainreservation.servlet.admin;

import com.trainreservation.dao.FareConfigDAO;
import com.trainreservation.model.FareConfig;
import com.trainreservation.service.FareCalculator;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/fare")
public class AdminFareServlet extends HttpServlet {

    private final FareConfigDAO fareConfigDAO = new FareConfigDAO();
    private final FareCalculator fareCalculator = new FareCalculator();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            List<FareConfig> configs = fareConfigDAO.findAll();
            request.setAttribute("fareConfigs", configs);

            String distanceStr = request.getParameter("distanceKm");
            BigDecimal distanceKm = new BigDecimal(distanceStr != null && !distanceStr.isBlank() ? distanceStr : "100");
            request.setAttribute("distanceKm", distanceKm);

            request.setAttribute("previewRows", buildPreview(configs, distanceKm));
        } catch (Exception e) {
            request.setAttribute("error", "Unable to load fare engine.");
        }

        request.getRequestDispatcher("/admin/fare.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !"ADMIN".equalsIgnoreCase(String.valueOf(session.getAttribute("role")))) {
            response.sendRedirect(request.getContextPath() + "/admin/login");
            return;
        }

        try {
            List<FareConfig> configs = fareConfigDAO.findAll();
            for (FareConfig fc : configs) {
                String baseStr = request.getParameter("baseRate_" + fc.getConfig_id());
                String multStr = request.getParameter("multiplier_" + fc.getConfig_id());
                if (baseStr != null && multStr != null) {
                    fc.setBase_rate_per_km(new BigDecimal(baseStr));
                    fc.setClass_multiplier(new BigDecimal(multStr));
                    fareConfigDAO.update(fc);
                }
            }
            response.sendRedirect(request.getContextPath() + "/admin/fare?distanceKm=100");
        } catch (Exception e) {
            request.setAttribute("error", "Unable to update fare engine: " + e.getMessage());
            doGet(request, response);
        }
    }

    private List<PreviewRow> buildPreview(List<FareConfig> configs, BigDecimal distanceKm) {
        // Keep simple: build list of rows with computed fare.
        return configs.stream().map(fc -> {
            BigDecimal fare = fareCalculator.computeBaseFare(distanceKm, fc);
            PreviewRow row = new PreviewRow();
            row.trainType = fc.getTrain_type();
            row.classType = fc.getClass_type();
            row.baseRatePerKm = fc.getBase_rate_per_km();
            row.multiplier = fc.getClass_multiplier();
            row.fare = fare;
            return row;
        }).toList();
    }

    public static class PreviewRow {
        public String trainType;
        public String classType;
        public BigDecimal baseRatePerKm;
        public BigDecimal multiplier;
        public BigDecimal fare;
    }
}

