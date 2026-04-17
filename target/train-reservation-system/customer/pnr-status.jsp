<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>PNR Status</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar { background-color: #112240; }
        .card { background-color: #112240; border: none; color: white; }
        .form-control { background-color: #1a2f4e; color: white; border-color: #2a4f7e; }
        .form-control:focus { background-color: #1a2f4e; color: white; }
        .table { color: white; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold text-warning">📋 PNR Status</span>
    <div>
        <a href="${pageContext.request.contextPath}/customer/dashboard" class="btn btn-outline-warning btn-sm me-2">Dashboard</a>
        <a href="${pageContext.request.contextPath}/customer/logout" class="btn btn-danger btn-sm">Logout</a>
    </div>
</nav>
<div class="container mt-4" style="max-width:700px">
    <div class="card p-4 mb-4">
        <h5 class="text-warning mb-3">Check PNR Status</h5>
        <form method="post">
            <div class="row g-2">
                <div class="col-md-9">
                    <input type="text" name="pnr" class="form-control"
                           placeholder="Enter 10-digit PNR number"
                           value="<%= request.getAttribute("pnr") != null ? request.getAttribute("pnr") : "" %>"
                           maxlength="10" required>
                </div>
                <div class="col-md-3">
                    <button type="submit" class="btn btn-warning w-100 fw-bold">Check</button>
                </div>
            </div>
        </form>
    </div>

    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
    <div class="alert alert-danger"><%= error %></div>
    <% } %>

    <% com.trainreservation.model.Booking booking =
           (com.trainreservation.model.Booking) request.getAttribute("booking");
       if (request.getAttribute("pnr") != null && booking == null) { %>
    <div class="alert alert-warning">❌ No booking found for this PNR.</div>
    <% } %>

    <% if (booking != null) {
        java.util.List passengers = (java.util.List) request.getAttribute("passengers"); %>
    <div class="card p-4">
        <h5 class="text-warning mb-3">Booking Details</h5>
        <table class="table table-dark table-bordered mb-3">
            <tr><th>PNR</th><td><strong><%= booking.getPnr() %></strong></td></tr>
            <tr><th>Journey Date</th><td><%= booking.getJourney_date() %></td></tr>
            <tr><th>Class</th><td><%= booking.getClass_type() %></td></tr>
            <tr><th>Total Fare</th><td>₹<%= booking.getTotal_fare() %></td></tr>
            <tr><th>Status</th><td>
                <% String status = booking.getBooking_status(); %>
                <span class="badge <%= "CONFIRMED".equals(status) ? "bg-success" :
                                       "RAC".equals(status) ? "bg-warning text-dark" :
                                       "WAITLIST".equals(status) ? "bg-secondary" : "bg-danger" %>
                      fs-6"><%= status %></span>
            </td></tr>
        </table>

        <% if (passengers != null && !passengers.isEmpty()) { %>
        <h6 class="text-warning">Passengers</h6>
        <table class="table table-dark table-bordered">
            <thead class="table-warning text-dark">
                <tr><th>#</th><th>Name</th><th>Age</th><th>Gender</th><th>Berth</th><th>Status</th></tr>
            </thead>
            <tbody>
            <% int i = 1;
               for (Object obj : passengers) {
                   com.trainreservation.model.Passenger p = (com.trainreservation.model.Passenger) obj; %>
            <tr>
                <td><%= i++ %></td>
                <td><%= p.getName() %></td>
                <td><%= p.getAge() %></td>
                <td><%= p.getGender() %></td>
                <td><%= p.getBerth_preference() %></td>
                <td><span class="badge <%= "CONFIRMED".equals(p.getAllotted_status()) ? "bg-success" :
                                           "RAC".equals(p.getAllotted_status()) ? "bg-warning text-dark" : "bg-secondary" %>">
                    <%= p.getAllotted_status() %></span></td>
            </tr>
            <% } %>
            </tbody>
        </table>
        <% } %>
    </div>
    <% } %>
</div>
</body>
</html>