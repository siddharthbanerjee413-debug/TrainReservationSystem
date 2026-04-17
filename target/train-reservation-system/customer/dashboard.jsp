<%@ page language="java" contentType="text/html; charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html>
<head>
    <title>Customer Dashboard</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar-brand { color: #FFA500 !important; font-weight: bold; }
        .card { background-color: #112240; border: none; color: white; }
        .btn-warning { background-color: #FFA500; border: none; color: #0a1628; font-weight: bold; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark" style="background-color:#112240;">
    <div class="container">
        <span class="navbar-brand">🚆 Train Customer</span>
        <div>
            <span class="text-white me-3">Logged in as: <b>${sessionScope.userName}</b></span>
            <a href="${pageContext.request.contextPath}/customer/my-bookings" class="btn btn-outline-warning btn-sm me-2">My Bookings</a>
            <a href="${pageContext.request.contextPath}/customer/logout" class="btn btn-danger btn-sm">Logout</a>
        </div>
    </div>
</nav>
<div class="container mt-5">
    <div class="text-center mb-5">
        <h2 class="text-warning">Welcome, ${sessionScope.userName}! 👋</h2>
        <p class="text-muted">Where would you like to travel today?</p>
    </div>
    <div class="row g-4 justify-content-center">
        <div class="col-md-4">
            <div class="card p-4 text-center shadow">
                <div style="font-size:48px">🔍</div>
                <h5 class="mt-3">Search Trains</h5>
                <p class="text-muted small">Find trains between stations</p>
                <a href="${pageContext.request.contextPath}/customer/search" class="btn btn-warning mt-2">Search Now</a>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card p-4 text-center shadow">
                <div style="font-size:48px">🎫</div>
                <h5 class="mt-3">My Bookings</h5>
                <p class="text-muted small">View and manage your tickets</p>
                <a href="${pageContext.request.contextPath}/customer/my-bookings" class="btn btn-warning mt-2">View Bookings</a>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card p-4 text-center shadow">
                <div style="font-size:48px">📋</div>
                <h5 class="mt-3">PNR Status</h5>
                <p class="text-muted small">Check your PNR status</p>
                <a href="${pageContext.request.contextPath}/customer/pnr-status" class="btn btn-warning mt-2">Check PNR</a>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>