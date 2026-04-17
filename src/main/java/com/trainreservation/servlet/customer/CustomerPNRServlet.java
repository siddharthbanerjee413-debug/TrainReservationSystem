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

@WebServlet("/customer/ticket")
public class CustomerPNRServlet extends HttpServlet {

    private BookingsDAO bookingsDAO = new BookingsDAO();
    private PassengersDAO passDAO   = new PassengersDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String pnr = req.getParameter("pnr");
        if (pnr == null || pnr.isEmpty()) {
            resp.sendRedirect(req.getContextPath() + "/customer/dashboard");
            return;
        }
        try {
            Booking booking = bookingsDAO.findByPnr(pnr);
            List<Passenger> passengers = passDAO.findByPnr(pnr);
            req.setAttribute("booking",    booking);
            req.setAttribute("passengers", passengers);
        } catch (Exception e) {
            req.setAttribute("error", "Could not load ticket: " + e.getMessage());
            req.setAttribute("passengers", new ArrayList<>());
        }
        req.getRequestDispatcher("/customer/ticket.jsp").forward(req, resp);
    }
}
