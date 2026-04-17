<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String userName = (String) session.getAttribute("userName");
if (userName == null) {
    response.sendRedirect(request.getContextPath() + "/customer/login");
    return;
}
%>
<!DOCTYPE html>
<html>
<head>
    <title>My Bookings</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar { background-color: #112240; }
        .card { background-color: #112240; border: none; color: white; }
        .table { color: white; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold text-warning">🚆 My Bookings</span>
    <div>
        <a href="${pageContext.request.contextPath}/customer/search" class="btn btn-outline-warning btn-sm me-2">Search Trains</a>
        <a href="${pageContext.request.contextPath}/customer/logout" class="btn btn-danger btn-sm">Logout</a>
    </div>
</nav>
<div class="container mt-4">
    <% if (request.getParameter("cancelled") != null) { %>
    <div class="alert alert-success">✅ Ticket cancelled successfully!</div>
    <% } %>
    <%
    java.util.List bookings = (java.util.List) request.getAttribute("bookings");
    if (bookings == null || bookings.isEmpty()) { %>
        <div class="alert alert-info">No bookings found. <a href="${pageContext.request.contextPath}/customer/search" class="alert-link">Search for trains</a></div>
    <% } else { %>
        <table class="table table-dark table-bordered table-hover">
            <thead class="table-warning">
                <tr>
                    <th>PNR</th>
                    <th>Journey Date</th>
                    <th>Class</th>
                    <th>Fare</th>
                    <th>Status</th>
                    <th>Actions</th>
                </tr>
            </thead>
            <tbody>
            <% for (Object obj : bookings) {
                com.trainreservation.model.Booking b = (com.trainreservation.model.Booking) obj; %>
                <tr>
                    <td><strong><%= b.getPnr() %></strong></td>
                    <td><%= b.getJourney_date() %></td>
                    <td><%= b.getClass_type() %></td>
                    <td>₹<%= b.getTotal_fare() %></td>
                    <td><%= b.getBooking_status() %></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/customer/ticket?pnr=<%= b.getPnr() %>" class="btn btn-sm btn-outline-info">View</a>
                        <% if (!"CANCELLED".equals(b.getBooking_status())) { %>
                        <a href="${pageContext.request.contextPath}/customer/cancel?pnr=<%= b.getPnr() %>" class="btn btn-sm btn-outline-danger ms-1">Cancel</a>
                        <% } %>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>
    <% } %>
</div>
</body>
</html>