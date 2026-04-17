<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String userName = (String) session.getAttribute("userName");
if (userName == null) {
    response.sendRedirect(request.getContextPath() + "/customer/login");
    return;
}
com.trainreservation.model.Booking booking =
    (com.trainreservation.model.Booking) request.getAttribute("booking");
Object refund = request.getAttribute("refund");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Cancel Ticket</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar { background-color: #112240; }
        .card { background-color: #112240; border: 1px solid #dc3545; color: white; }
        .table { color: white; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold text-danger">❌ Cancel Ticket</span>
    <a href="${pageContext.request.contextPath}/customer/my-bookings" class="btn btn-outline-warning btn-sm">Back</a>
</nav>
<div class="container mt-4" style="max-width:600px">
    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
    <div class="alert alert-danger"><%= error %></div>
    <% } %>

    <% if (booking == null) { %>
    <div class="alert alert-warning">Booking not found.</div>
    <% } else { %>
    <div class="card p-4">
        <h5 class="text-danger mb-3">Cancellation Summary</h5>
        <table class="table table-dark table-bordered">
            <tr><th>PNR</th><td><strong><%= booking.getPnr() %></strong></td></tr>
            <tr><th>Journey Date</th><td><%= booking.getJourney_date() %></td></tr>
            <tr><th>Class</th><td><%= booking.getClass_type() %></td></tr>
            <tr><th>Total Fare Paid</th><td>₹<%= booking.getTotal_fare() %></td></tr>
            <tr class="table-success">
                <th>Refund Amount</th>
                <td><strong class="text-success">₹<%= refund != null ? refund : "0.00" %></strong></td>
            </tr>
        </table>
        <div class="alert alert-warning">
            ⚠️ This action cannot be undone. Your berth will be released and refund processed.
        </div>
        <form method="post" action="${pageContext.request.contextPath}/customer/cancel">
            <input type="hidden" name="pnr" value="<%= booking.getPnr() %>">
            <div class="d-flex gap-2">
                <button type="submit" class="btn btn-danger flex-fill fw-bold">Confirm Cancellation</button>
                <a href="${pageContext.request.contextPath}/customer/my-bookings" class="btn btn-secondary flex-fill">Go Back</a>
            </div>
        </form>
    </div>
    <% } %>
</div>
</body>
</html>