<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
com.trainreservation.model.Booking booking =
    (com.trainreservation.model.Booking) request.getAttribute("booking");
java.util.List passengers =
    (java.util.List) request.getAttribute("passengers");

// Fetch train and route details
String trainName = "N/A", trainNumber = "N/A";
String sourceStation = "N/A", destStation = "N/A";
String departureTime = "N/A", arrivalTime = "N/A";

if (booking != null) {
    try (java.sql.Connection con = com.trainreservation.util.DBConnection.getConnection()) {

        // Get train details
        java.sql.PreparedStatement ps1 = con.prepareStatement(
            "SELECT train_name, train_number FROM trains WHERE train_id = ?");
        ps1.setLong(1, booking.getTrain_id());
        java.sql.ResultSet rs1 = ps1.executeQuery();
        if (rs1.next()) {
            trainName = rs1.getString("train_name");
            trainNumber = rs1.getString("train_number");
        }
        rs1.close(); ps1.close();

        // Get source station (first stop)
        java.sql.PreparedStatement ps2 = con.prepareStatement(
            "SELECT s.station_name, r.departure_time FROM routes r " +
            "JOIN stations s ON s.station_id = r.station_id " +
            "WHERE r.train_id = ? ORDER BY r.stop_number ASC LIMIT 1");
        ps2.setLong(1, booking.getTrain_id());
        java.sql.ResultSet rs2 = ps2.executeQuery();
        if (rs2.next()) {
            sourceStation = rs2.getString("station_name");
            departureTime = rs2.getString("departure_time");
        }
        rs2.close(); ps2.close();

        // Get destination station (last stop)
        java.sql.PreparedStatement ps3 = con.prepareStatement(
            "SELECT s.station_name, r.arrival_time FROM routes r " +
            "JOIN stations s ON s.station_id = r.station_id " +
            "WHERE r.train_id = ? ORDER BY r.stop_number DESC LIMIT 1");
        ps3.setLong(1, booking.getTrain_id());
        java.sql.ResultSet rs3 = ps3.executeQuery();
        if (rs3.next()) {
            destStation = rs3.getString("station_name");
            arrivalTime = rs3.getString("arrival_time");
        }
        rs3.close(); ps3.close();

    } catch (Exception ex) {
        trainName = "Train details unavailable";
    }
}
%>
<!DOCTYPE html>
<html>
<head>
    <title>Your Ticket</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .ticket-box { border: 2px dashed #FFA500; border-radius: 12px; padding: 30px; background: #112240; }
        .table { color: white; }
        .table thead tr { background-color: #FFA500; color: #000; }
        .route-box { background-color: #0d1f3c; border-radius: 8px; padding: 15px; margin-bottom: 15px; }
        .station-name { font-size: 1.1rem; font-weight: bold; }
        .time-badge { background-color: #FFA500; color: #000; padding: 3px 10px; border-radius: 5px; font-weight: bold; }
        @media print { .no-print { display: none; } body { background-color: white; color: black; } .ticket-box { border-color: #000; background: white; } .table { color: black; } }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3 no-print" style="background-color:#112240;">
    <span class="navbar-brand fw-bold text-warning">🎫 Booking Confirmed!</span>
    <a href="${pageContext.request.contextPath}/customer/my-bookings"
       class="btn btn-outline-warning btn-sm">My Bookings</a>
</nav>

<div class="container mt-4">
<% if (booking == null) { %>
    <div class="alert alert-danger">Booking not found!</div>
<% } else {
    String status = booking.getBooking_status();
    String badgeClass = "bg-success";
    if ("RAC".equals(status))           badgeClass = "bg-warning text-dark";
    else if ("WAITLIST".equals(status)) badgeClass = "bg-secondary";
    else if ("CANCELLED".equals(status)) badgeClass = "bg-danger";
%>
<div class="ticket-box">

    <!-- Header Row -->
    <div class="row mb-3 align-items-center">
        <div class="col-md-8">
            <h3 class="text-warning fw-bold mb-1">🚆 Train Ticket</h3>
            <h5 class="mb-0">PNR: <span class="badge bg-dark fs-5 px-3"><%= booking.getPnr() %></span></h5>
        </div>
        <div class="col-md-4 text-end">
            <span class="badge <%= badgeClass %> fs-5 px-4 py-2"><%= status %></span>
        </div>
    </div>

    <hr class="border-warning">

    <!-- Train Info -->
    <div class="row mb-3">
        <div class="col-md-6">
            <small class="text-muted d-block">Train</small>
            <span class="fw-bold fs-5 text-warning"><%= trainName %></span>
            <span class="text-muted ms-2">(#<%= trainNumber %>)</span>
        </div>
        <div class="col-md-3">
            <small class="text-muted d-block">Class</small>
            <span class="fw-bold fs-5"><%= booking.getClass_type() %></span>
        </div>
        <div class="col-md-3">
            <small class="text-muted d-block">Journey Date</small>
            <span class="fw-bold fs-5"><%= booking.getJourney_date() %></span>
        </div>
    </div>

    <!-- Route Box -->
    <div class="route-box">
        <div class="row align-items-center text-center">
            <div class="col-md-4">
                <div class="station-name text-warning"><%= sourceStation %></div>
                <div class="mt-1"><span class="time-badge">🕐 DEP: <%= departureTime %></span></div>
            </div>
            <div class="col-md-4">
                <div style="font-size: 2rem;">🚆 ────────→</div>
                <small class="text-muted">Journey</small>
            </div>
            <div class="col-md-4">
                <div class="station-name text-warning"><%= destStation %></div>
                <div class="mt-1"><span class="time-badge">🕐 ARR: <%= arrivalTime %></span></div>
            </div>
        </div>
    </div>

    <!-- Fare Info -->
    <div class="row mb-3">
        <div class="col-md-4">
            <small class="text-muted d-block">Total Fare</small>
            <span class="fw-bold fs-4 text-warning">&#8377;<%= booking.getTotal_fare() %></span>
        </div>
        <div class="col-md-4">
            <small class="text-muted d-block">Booked On</small>
            <span class="fw-bold"><%= booking.getBooked_at() %></span>
        </div>
    </div>

    <hr class="border-warning">

    <!-- Passenger Table -->
    <h6 class="text-warning mb-3">👥 Passenger Details</h6>
    <table class="table table-dark table-bordered">
        <thead>
            <tr style="background-color:#FFA500; color:#000;">
                <th>#</th>
                <th>Name</th>
                <th>Age</th>
                <th>Gender</th>
                <th>Coach &amp; Berth</th>
                <th>Status</th>
            </tr>
        </thead>
        <tbody>
        <% if (passengers != null) {
            int i = 1;
            for (Object obj : passengers) {
                com.trainreservation.model.Passenger p =
                    (com.trainreservation.model.Passenger) obj;

                String pStatus = p.getAllotted_status();
                if (pStatus == null || pStatus.isEmpty()) pStatus = "CONFIRMED";
                String pBadge = "bg-success";
                if ("RAC".equals(pStatus))           pBadge = "bg-warning text-dark";
                else if ("WAITLIST".equals(pStatus)) pBadge = "bg-secondary";

                String coachBerth = "Not assigned";
                if (p.getAllotted_berth_id() != null) {
                    try (java.sql.Connection con2 =
                             com.trainreservation.util.DBConnection.getConnection();
                         java.sql.PreparedStatement ps4 = con2.prepareStatement(
                             "SELECT c.coach_name, b.berth_number, b.berth_type " +
                             "FROM berths b " +
                             "JOIN coaches c ON c.coach_id = b.coach_id " +
                             "WHERE b.berth_id = ?")) {
                        ps4.setLong(1, p.getAllotted_berth_id());
                        java.sql.ResultSet rs4 = ps4.executeQuery();
                        if (rs4.next()) {
                            coachBerth = rs4.getString("coach_name") +
                                         " — Berth " + rs4.getInt("berth_number") +
                                         " (" + rs4.getString("berth_type") + ")";
                        }
                        rs4.close();
                    } catch (Exception ex2) {
                        coachBerth = "Berth #" + p.getAllotted_berth_id();
                    }
                }
        %>
            <tr>
                <td><%= i++ %></td>
                <td><strong><%= p.getName() %></strong></td>
                <td><%= p.getAge() %></td>
                <td><%= p.getGender() %></td>
                <td><span class="text-warning fw-bold"><%= coachBerth %></span></td>
                <td><span class="badge <%= pBadge %>"><%= pStatus %></span></td>
            </tr>
        <% }} %>
        </tbody>
    </table>

</div>

<!-- Buttons -->
<div class="mt-3 no-print d-flex gap-2 flex-wrap">
    <button onclick="window.print()" class="btn btn-warning fw-bold px-4">
        🖨️ Print Ticket
    </button>
    <a href="${pageContext.request.contextPath}/customer/search"
       class="btn btn-outline-warning px-4">
        🔍 Search More Trains
    </a>
    <a href="${pageContext.request.contextPath}/customer/my-bookings"
       class="btn btn-outline-secondary px-4">
        📋 My Bookings
    </a>
</div>

<% } %>
</div>
</body>
</html>