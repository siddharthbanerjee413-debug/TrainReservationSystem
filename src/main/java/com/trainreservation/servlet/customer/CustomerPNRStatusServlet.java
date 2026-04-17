package com.trainreservation.servlet.customer;

import com.trainreservation.dao.BookingsDAO;
import com.trainreservation.dao.PassengersDAO;
import com.trainreservation.model.Booking;
import com.trainreservation.model.Passenger;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/customer/pnr-status")
public class CustomerPNRStatusServlet extends HttpServlet {

    private BookingsDAO bookingsDAO = new BookingsDAO();
    private PassengersDAO passDAO   = new PassengersDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.getRequestDispatcher("/customer/pnr-status.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pnr = req.getParameter("pnr");
        if (pnr != null && !pnr.trim().isEmpty()) {
            try {
                Booking booking = bookingsDAO.findByPnr(pnr.trim());
                List<Passenger> passengers = new ArrayList<>();
                if (booking != null) {
                    passengers = passDAO.findByPnr(pnr.trim());
                }
                req.setAttribute("booking",    booking);
                req.setAttribute("passengers", passengers);
                req.setAttribute("pnr",        pnr.trim());
            } catch (Exception e) {
                req.setAttribute("error", "Error checking PNR: " + e.getMessage());
            }
        }
        req.getRequestDispatcher("/customer/pnr-status.jsp").forward(req, resp);
    }
}
