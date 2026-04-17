<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String userName = (String) session.getAttribute("userName");
if (userName == null) {
    response.sendRedirect(request.getContextPath() + "/customer/login");
    return;
}
java.util.List stations = (java.util.List) request.getAttribute("stations");
java.util.List trains = (java.util.List) request.getAttribute("trains");
String source = request.getParameter("source");
String destination = request.getParameter("destination");
String journeyDate = request.getParameter("journeyDate");
String classType = request.getParameter("classType");
%>
<!DOCTYPE html>
<html>
<head>
    <title>Search Trains</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar { background-color: #112240; }
        .card { background-color: #112240; border: none; color: white; }
        .form-control, .form-select { background-color: #1a2f4e; color: white; border-color: #2a4f7e; }
        .form-control:focus, .form-select:focus { background-color: #1a2f4e; color: white; }
        .train-card { background-color: #112240; border: 1px solid #2a4f7e; border-radius: 10px; padding: 20px; margin-bottom: 15px; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold text-warning">🔍 Search Trains</span>
    <div>
        <a href="${pageContext.request.contextPath}/customer/my-bookings" class="btn btn-outline-warning btn-sm me-2">My Bookings</a>
        <a href="${pageContext.request.contextPath}/customer/logout" class="btn btn-danger btn-sm">Logout</a>
    </div>
</nav>
<div class="container mt-4">
    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
    <div class="alert alert-danger"><%= error %></div>
    <% } %>
    <div class="card p-4 mb-4">
        <h5 class="text-warning mb-3">Find Your Train</h5>
        <form method="post">
            <div class="row g-3">
                <div class="col-md-3">
                    <label class="form-label">From Station</label>
                    <select name="source" class="form-select" required>
                        <option value="">-- Select --</option>
                        <% if (stations != null) {
                            for (Object obj : stations) {
                                com.trainreservation.model.Station s = (com.trainreservation.model.Station) obj;
                                String selected = s.getStation_code().equals(source) ? "selected" : ""; %>
                        <option value="<%= s.getStation_code() %>" <%= selected %>><%= s.getStation_name() %> (<%= s.getStation_code() %>)</option>
                        <% }} %>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">To Station</label>
                    <select name="destination" class="form-select" required>
                        <option value="">-- Select --</option>
                        <% if (stations != null) {
                            for (Object obj : stations) {
                                com.trainreservation.model.Station s = (com.trainreservation.model.Station) obj;
                                String selected = s.getStation_code().equals(destination) ? "selected" : ""; %>
                        <option value="<%= s.getStation_code() %>" <%= selected %>><%= s.getStation_name() %> (<%= s.getStation_code() %>)</option>
                        <% }} %>
                    </select>
                </div>
                <div class="col-md-3">
                    <label class="form-label">Journey Date</label>
                    <input type="date" name="journeyDate" class="form-control"
                           value="<%= journeyDate != null ? journeyDate : "" %>"
                           min="<%= java.time.LocalDate.now().toString() %>" required>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Class</label>
                    <select name="classType" class="form-select">
                        <option value="">All Classes</option>
                        <option value="SL" <%= "SL".equals(classType) ? "selected" : "" %>>Sleeper</option>
                        <option value="3AC" <%= "3AC".equals(classType) ? "selected" : "" %>>3AC</option>
                        <option value="2AC" <%= "2AC".equals(classType) ? "selected" : "" %>>2AC</option>
                        <option value="1AC" <%= "1AC".equals(classType) ? "selected" : "" %>>1AC</option>
                    </select>
                </div>
                <div class="col-md-1 d-flex align-items-end">
                    <button type="submit" class="btn btn-warning w-100 fw-bold">Go</button>
                </div>
            </div>
        </form>
    </div>

    <% if (source != null && !source.isEmpty()) { %>
        <% if (trains == null || trains.isEmpty()) { %>
        <div class="alert alert-warning">
            No trains found for this route. Make sure routes are added in Admin Panel.
        </div>
        <% } else { %>
        <h5 class="text-warning mb-3">Available Trains</h5>
        <% for (Object obj : trains) {
            com.trainreservation.model.Train t = (com.trainreservation.model.Train) obj; %>
        <div class="train-card">
            <div class="row align-items-center">
                <div class="col-md-4">
                    <h5 class="text-warning mb-1"><%= t.getTrain_name() %></h5>
                    <small class="text-muted">#<%= t.getTrain_number() %> · <%= t.getTrain_type() %></small>
                </div>
                <div class="col-md-3 text-center">
                    <span class="fw-bold"><%= source %></span>
                    <span class="mx-2 text-warning">→</span>
                    <span class="fw-bold"><%= destination %></span>
                </div>
                <div class="col-md-2 text-center">
                    <span class="badge bg-success fs-6">Available</span>
                </div>
                <div class="col-md-3 text-end">
                    <a href="${pageContext.request.contextPath}/customer/booking?trainId=<%= t.getTrain_id() %>&journeyDate=<%= journeyDate %>&source=<%= source %>&destination=<%= destination %>&classType=<%= classType != null ? classType : "SL" %>"
                       class="btn btn-warning fw-bold">Book Now</a>
                </div>
            </div>
        </div>
        <% } %>
        <% } %>
    <% } %>
</div>
</body>
</html>

