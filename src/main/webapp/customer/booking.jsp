<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
String userName = (String) session.getAttribute("userName");
if (userName == null) {
    response.sendRedirect(request.getContextPath() + "/customer/login");
    return;
}
String trainId = request.getAttribute("trainId") != null ? 
    (String)request.getAttribute("trainId") : request.getParameter("trainId");
String journeyDate = request.getAttribute("journeyDate") != null ? 
    (String)request.getAttribute("journeyDate") : request.getParameter("journeyDate");
String source = request.getAttribute("source") != null ? 
    (String)request.getAttribute("source") : request.getParameter("source");
String destination = request.getAttribute("destination") != null ? 
    (String)request.getAttribute("destination") : request.getParameter("destination");
String classType = request.getAttribute("classType") != null ? 
    (String)request.getAttribute("classType") : request.getParameter("classType");
if (classType == null || classType.isEmpty()) classType = "SL";
%>
<!DOCTYPE html>
<html>
<head>
    <title>Book Ticket</title>
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css">
    <style>
        body { background-color: #0a1628; color: white; }
        .navbar { background-color: #112240; }
        .card { background-color: #112240; border: 1px solid #2a4f7e; color: white; }
        .form-control, .form-select { background-color: #1a2f4e; color: white; border-color: #2a4f7e; }
        .form-control:focus, .form-select:focus { background-color: #1a2f4e; color: white; }
        .form-label { color: #adb5bd; }
        .passenger-card { background-color: #0d1f3c; border: 1px solid #2a4f7e; border-radius: 8px; padding: 15px; margin-bottom: 15px; }
    </style>
</head>
<body>
<nav class="navbar navbar-dark px-4 py-3">
    <span class="navbar-brand fw-bold text-warning">🎫 Book Ticket</span>
    <a href="${pageContext.request.contextPath}/customer/search" class="btn btn-outline-warning btn-sm">Back to Search</a>
</nav>
<div class="container mt-4">
    <% String error = (String) request.getAttribute("error");
       if (error != null) { %>
    <div class="alert alert-danger"><%= error %></div>
    <% } %>

    <div class="card p-3 mb-4">
        <h6 class="text-warning">Journey Details</h6>
        <div class="row">
            <div class="col-md-3"><strong>From:</strong> <%= source %></div>
            <div class="col-md-3"><strong>To:</strong> <%= destination %></div>
            <div class="col-md-3"><strong>Date:</strong> <%= journeyDate %></div>
            <div class="col-md-3"><strong>Class:</strong> <%= classType %></div>
        </div>
    </div>

    <form method="post" action="${pageContext.request.contextPath}/customer/booking">
        <input type="hidden" name="trainId" value="<%= trainId %>">
        <input type="hidden" name="journeyDate" value="<%= journeyDate %>">
        <input type="hidden" name="source" value="<%= source %>">
        <input type="hidden" name="destination" value="<%= destination %>">
        <input type="hidden" name="classType" value="<%= classType %>">

        <div class="card p-4 mb-4">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h5 class="text-warning mb-0">Passenger Details</h5>
                <button type="button" class="btn btn-outline-warning btn-sm" onclick="addPassenger()">+ Add Passenger</button>
            </div>
            <div id="passengerList">
                <div class="passenger-card">
                    <div class="row g-2">
                        <div class="col-md-3">
                            <label class="form-label">Full Name</label>
                            <input type="text" name="passengerName" class="form-control" placeholder="Full Name" required>
                        </div>
                        <div class="col-md-1">
                            <label class="form-label">Age</label>
                            <input type="number" name="passengerAge" class="form-control" placeholder="Age" min="1" max="120" required>
                        </div>
                        <div class="col-md-2">
                            <label class="form-label">Gender</label>
                            <select name="passengerGender" class="form-select" required>
                                <option value="">Select</option>
                                <option value="Male">Male</option>
                                <option value="Female">Female</option>
                                <option value="Other">Other</option>
                            </select>
                        </div>
                        <div class="col-md-2">
                            <label class="form-label">Berth Preference</label>
                            <select name="berthPreference" class="form-select">
                                <option value="NoPreference">No Preference</option>
                                <option value="Lower">Lower</option>
                                <option value="Middle">Middle</option>
                                <option value="Upper">Upper</option>
                                <option value="SideLower">Side Lower</option>
                                <option value="SideUpper">Side Upper</option>
                            </select>
                        </div>
                        <div class="col-md-2 d-flex align-items-end gap-2">
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" name="isSeniorCitizen">
                                <label class="form-check-label small">Senior</label>
                            </div>
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" name="isDisabled">
                                <label class="form-check-label small">Disabled</label>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="card p-4 mb-4">
            <h5 class="text-warning mb-3">Fare Summary</h5>
            <div class="row">
                <div class="col-md-4">
                    <p class="mb-1">Base Fare per passenger: <strong>₹500</strong></p>
                    <p class="mb-1">GST (5%): <strong>₹25</strong></p>
                    <p class="mb-1">Service Charge: <strong>₹30</strong></p>
                    <hr class="border-secondary">
                    <p class="mb-0 text-warning fw-bold fs-5">Total: ₹555 per passenger</p>
                </div>
            </div>
        </div>

        <div class="d-flex gap-3">
            <button type="submit" class="btn btn-warning px-5 fw-bold">✅ Confirm Booking</button>
            <a href="${pageContext.request.contextPath}/customer/search" class="btn btn-outline-secondary px-4">Cancel</a>
        </div>
    </form>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
<script>
let count = 1;
function addPassenger() {
    if (count >= 6) { alert('Maximum 6 passengers per booking.'); return; }
    count++;
    const div = document.createElement('div');
    div.className = 'passenger-card';
    div.innerHTML = `
        <div class="row g-2">
            <div class="col-md-3">
                <label class="form-label">Full Name</label>
                <input type="text" name="passengerName" class="form-control" placeholder="Full Name" required>
            </div>
            <div class="col-md-1">
                <label class="form-label">Age</label>
                <input type="number" name="passengerAge" class="form-control" placeholder="Age" min="1" max="120" required>
            </div>
            <div class="col-md-2">
                <label class="form-label">Gender</label>
                <select name="passengerGender" class="form-select" required>
                    <option value="">Select</option>
                    <option value="Male">Male</option>
                    <option value="Female">Female</option>
                    <option value="Other">Other</option>
                </select>
            </div>
            <div class="col-md-2">
                <label class="form-label">Berth Preference</label>
                <select name="berthPreference" class="form-select">
                    <option value="NoPreference">No Preference</option>
                    <option value="Lower">Lower</option>
                    <option value="Middle">Middle</option>
                    <option value="Upper">Upper</option>
                    <option value="SideLower">Side Lower</option>
                    <option value="SideUpper">Side Upper</option>
                </select>
            </div>
            <div class="col-md-2 d-flex align-items-end gap-2">
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" name="isSeniorCitizen">
                    <label class="form-check-label small">Senior</label>
                </div>
                <div class="form-check">
                    <input class="form-check-input" type="checkbox" name="isDisabled">
                    <label class="form-check-label small">Disabled</label>
                </div>
            </div>
            <div class="col-md-2 d-flex align-items-end">
                <button type="button" class="btn btn-outline-danger btn-sm w-100" 
                    onclick="this.closest('.passenger-card').remove(); count--;">Remove</button>
            </div>
        </div>`;
    document.getElementById('passengerList').appendChild(div);
}
</script>
</body>
</html>