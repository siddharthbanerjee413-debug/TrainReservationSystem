package com.trainreservation.servlet.customer;

import com.trainreservation.dao.BookingsDAO;
import com.trainreservation.model.Booking;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/customer/my-bookings")
public class CustomerProfileServlet extends HttpServlet {

    private BookingsDAO bookingsDAO = new BookingsDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/customer/login");
            return;
        }
        try {
            long userId = ((Number) session.getAttribute("userId")).longValue();
            List<Booking> all = bookingsDAO.findAll();
            List<Booking> mine = new ArrayList<>();
            for (Booking b : all) {
                if (b.getUser_id() != null && b.getUser_id() == userId) {
                    mine.add(b);
                }
            }
            req.setAttribute("bookings",  mine);
            req.setAttribute("cancelled", "true".equals(req.getParameter("cancelled")));
        } catch (Exception e) {
            req.setAttribute("error", "Could not load bookings: " + e.getMessage());
            req.setAttribute("bookings", new ArrayList<>());
        }
        req.getRequestDispatcher("/customer/my-bookings.jsp").forward(req, resp);
    }
}
