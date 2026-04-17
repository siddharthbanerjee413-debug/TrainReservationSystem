<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Booking Oversight</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .accent { color:#ff8a00; }
        .table td, .table th { vertical-align: middle; }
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
                    <h3 class="m-0"><span class="accent">Booking</span> Oversight</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="card shadow-sm p-3 mb-3">
                <h5 class="mb-3">Filters</h5>
                <form method="get" action="${pageContext.request.contextPath}/admin/bookings" class="row g-2 align-items-end">
                    <div class="col-12 col-md-3">
                        <label class="form-label">From Date</label>
                        <input type="date" name="fromDate" class="form-control" value="${fromDate}">
                    </div>
                    <div class="col-12 col-md-3">
                        <label class="form-label">To Date</label>
                        <input type="date" name="toDate" class="form-control" value="${toDate}">
                    </div>
                    <div class="col-12 col-md-2">
                        <label class="form-label">Train</label>
                        <input class="form-control" name="trainNumber" placeholder="e.g., 12401" value="${trainNumber}">
                    </div>
                    <div class="col-12 col-md-2">
                        <label class="form-label">Status</label>
                        <select class="form-select" name="status">
                            <option value="" ${status==null ? 'selected':''}>All</option>
                            <option value="CONFIRMED" ${status=='CONFIRMED' ? 'selected':''}>CONFIRMED</option>
                            <option value="RAC" ${status=='RAC' ? 'selected':''}>RAC</option>
                            <option value="WAITLIST" ${status=='WAITLIST' ? 'selected':''}>WAITLIST</option>
                        </select>
                    </div>
                    <div class="col-12 col-md-2">
                        <label class="form-label">PNR</label>
                        <input class="form-control" name="pnr" placeholder="10-digit PNR" value="${pnr}">
                    </div>
                    <div class="col-12 col-md-12">
                        <button class="btn btn-warning w-100" type="submit">Apply Filters</button>
                    </div>
                </form>
            </div>

            <div class="card shadow-sm p-3">
                <div class="d-flex justify-content-between align-items-center mb-2">
                    <h5 class="m-0">All Bookings</h5>
                    <div class="small opacity-75">Showing active bookings only (CANCELLED excluded).</div>
                </div>

                <div class="table-responsive">
                    <table class="table table-dark table-striped">
                        <thead>
                        <tr>
                            <th>PNR</th>
                            <th>Train</th>
                            <th>Journey</th>
                            <th>Class</th>
                            <th>Fare</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="b" items="${bookings}">
                            <tr>
                                <td class="fw-bold">${b.pnr}</td>
                                <td>${b.trainNumber} (${b.trainName})</td>
                                <td>${b.journeyDate}</td>
                                <td>${b.classType}</td>
                                <td>${b.totalFare}</td>
                                <td>
                                    <c:choose>
                                        <c:when test="${b.bookingStatus=='CONFIRMED'}"><span class="text-success fw-bold">${b.bookingStatus}</span></c:when>
                                        <c:when test="${b.bookingStatus=='RAC'}"><span class="text-warning fw-bold">${b.bookingStatus}</span></c:when>
                                        <c:otherwise><span class="text-info fw-bold">${b.bookingStatus}</span></c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-nowrap">
                                    <a class="btn btn-sm btn-outline-light" target="_blank"
                                       href="${pageContext.request.contextPath}/admin/manifest?trainId=${b.trainId}&journeyDate=${b.journeyDate}&classType=${b.classType}">Manifest</a>
                                    <c:if test="${b.pendingCancellation}">
                                        <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/cancellations">
                                            <input type="hidden" name="action" value="process"/>
                                            <input type="hidden" name="cancelId" value="${b.pendingCancelId}"/>
                                            <button class="btn btn-sm btn-warning" type="submit">Process</button>
                                        </form>
                                    </c:if>
                                    <c:if test="${b.bookingStatus=='WAITLIST'}">
                                        <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/promotions/wl-to-cnf">
                                            <input type="hidden" name="trainId" value="${b.trainId}"/>
                                            <input type="hidden" name="journeyDate" value="${b.journeyDate}"/>
                                            <input type="hidden" name="classType" value="${b.classType}"/>
                                            <button class="btn btn-sm btn-success" type="submit">WL -> CNF</button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty bookings}">
                            <tr><td colspan="7" class="opacity-75">No bookings found for given filters.</td></tr>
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

