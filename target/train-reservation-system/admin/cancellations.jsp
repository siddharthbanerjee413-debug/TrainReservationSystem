<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Cancellation Requests</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .accent { color:#ff8a00; }
    </style>
</head>
<body>
<div class="container-fluid">
    <div class="row">
        <nav class="col-12 col-md-3 col-lg-2 px-0 bg-dark bg-opacity-10" style="min-height:100vh;">
            <div class="p-3">
                <div class="text-white mb-3">
                    <div class="fw-bold"><span class="accent">Train</span> Reservation</div>
                    <div class="small opacity-75">Admin Panel</div>
                </div>
                <div class="list-group list-group-flush">
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/admin/dashboard">Dashboard</a>
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/admin/trains">Trains</a>
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/admin/stations">Stations</a>
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/admin/fare">Fare Engine</a>
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/admin/bookings">Bookings</a>
                </div>
            </div>
        </nav>

        <main class="col-12 col-md-9 col-lg-10 px-4 py-4">
            <div class="d-flex align-items-center justify-content-between mb-3">
                <div>
                    <h3 class="m-0"><span class="accent">Cancellation</span> Requests</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="card shadow-sm p-3">
                <h5 class="mb-3">Pending Refunds</h5>
                <div class="table-responsive">
                    <table class="table table-dark table-striped align-middle">
                        <thead>
                        <tr>
                            <th>Cancel ID</th>
                            <th>PNR</th>
                            <th>Train</th>
                            <th>Journey</th>
                            <th>Class</th>
                            <th>Requested At</th>
                            <th>Refund (seed)</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="c" items="${cancellations}">
                            <tr>
                                <td>${c.cancelId}</td>
                                <td class="fw-bold">${c.pnr}</td>
                                <td>${c.trainNumber} (${c.trainName})</td>
                                <td>${c.journeyDate}</td>
                                <td>${c.classType}</td>
                                <td>${c.cancelledAt}</td>
                                <td>${c.refundAmount}</td>
                                <td class="text-nowrap">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/cancellations" onsubmit="return confirm('Process this cancellation?')">
                                        <input type="hidden" name="action" value="process"/>
                                        <input type="hidden" name="cancelId" value="${c.cancelId}"/>
                                        <button class="btn btn-sm btn-warning" type="submit">Process</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty cancellations}">
                            <tr>
                                <td colspan="8" class="opacity-75">No pending cancellation requests.</td>
                            </tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>

