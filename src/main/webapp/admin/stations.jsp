<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Stations & Route Management</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .card { background:#0b2a57; border:1px solid rgba(255,255,255,0.15); }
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
                    <h3 class="m-0"><span class="accent">Station</span> Management</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="row g-3 mb-3">
                <div class="col-12 col-lg-5">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">${editingStation != null ? 'Edit Station' : 'Add Station'}</h5>
                        <form method="post" action="${pageContext.request.contextPath}/admin/stations">
                            <input type="hidden" name="action" value="save"/>
                            <c:if test="${editingStation != null}">
                                <input type="hidden" name="stationId" value="${editingStation.station_id}"/>
                            </c:if>
                            <div class="mb-3">
                                <label class="form-label">Station Name</label>
                                <input class="form-control" name="stationName" value="${editingStation != null ? editingStation.station_name : ''}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Station Code</label>
                                <input class="form-control" name="stationCode" value="${editingStation != null ? editingStation.station_code : ''}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">City</label>
                                <input class="form-control" name="city" value="${editingStation != null ? editingStation.city : ''}" required>
                            </div>
                            <button class="btn btn-warning w-100" type="submit">Save</button>
                        </form>
                    </div>
                </div>
                <div class="col-12 col-lg-7">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">All Stations</h5>
                        <div class="table-responsive">
                            <table class="table table-dark table-striped align-middle">
                                <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Code</th>
                                    <th>City</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="s" items="${stations}">
                                    <tr>
                                        <td>${s.station_name}</td>
                                        <td>${s.station_code}</td>
                                        <td>${s.city}</td>
                                        <td class="text-nowrap">
                                            <a class="btn btn-sm btn-outline-light" href="${pageContext.request.contextPath}/admin/stations?stationId=${s.station_id}">Edit</a>
                                            <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/stations" onsubmit="return confirm('Delete this station?')">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="stationId" value="${s.station_id}"/>
                                                <button class="btn btn-sm btn-danger" type="submit">Delete</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <hr class="border-light opacity-25"/>
                        <h6 class="mb-2">Route Builder</h6>
                        <form method="get" action="${pageContext.request.contextPath}/admin/routes" class="row g-2 align-items-end">
                            <div class="col-12 col-sm-7">
                                <label class="form-label">Train</label>
                                <select class="form-select" name="trainId" required>
                                    <c:forEach var="t" items="${trains}">
                                        <option value="${t.train_id}">${t.train_number} - ${t.train_name}</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="col-12 col-sm-5">
                                <button class="btn btn-warning w-100" type="submit">Manage Route</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>

