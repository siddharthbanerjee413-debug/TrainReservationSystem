<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Fare Engine</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .card { background:#0b2a57; border:1px solid rgba(255,255,255,0.15); }
        .accent { color:#ff8a00; }
        input[type='number'] { background: rgba(0,0,0,0.25); color:#fff; border:1px solid rgba(255,255,255,0.15); }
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
                    <h3 class="m-0"><span class="accent">Fare</span> Engine</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="row g-3">
                <div class="col-12 col-lg-5">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">Configure Fare</h5>
                        <form method="post" action="${pageContext.request.contextPath}/admin/fare">
                            <div class="table-responsive">
                                <table class="table table-dark table-striped align-middle">
                                    <thead>
                                    <tr>
                                        <th>Train Type</th>
                                        <th>Class</th>
                                        <th>Base/ km</th>
                                        <th>Multiplier</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach var="fc" items="${fareConfigs}">
                                        <tr>
                                            <td>${fc.train_type}</td>
                                            <td>${fc.class_type}</td>
                                            <td>
                                                <input type="number" step="0.01" class="form-control form-control-sm"
                                                       name="baseRate_${fc.config_id}" value="${fc.base_rate_per_km}" required>
                                            </td>
                                            <td>
                                                <input type="number" step="0.01" class="form-control form-control-sm"
                                                       name="multiplier_${fc.config_id}" value="${fc.class_multiplier}" required>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                            <button class="btn btn-warning w-100" type="submit">Update Fare Config</button>
                        </form>
                    </div>
                </div>

                <div class="col-12 col-lg-7">
                    <div class="card shadow-sm p-3 h-100">
                        <h5 class="mb-3">Fare Preview</h5>
                        <form class="row g-2 align-items-end mb-2" method="get" action="${pageContext.request.contextPath}/admin/fare">
                            <div class="col-12 col-md-5">
                                <label class="form-label">Distance (km)</label>
                                <input class="form-control" type="number" name="distanceKm" value="${distanceKm}" min="1" step="1" required>
                            </div>
                            <div class="col-12 col-md-3">
                                <button class="btn btn-warning w-100" type="submit">Preview</button>
                            </div>
                            <div class="col-12 col-md-4 small opacity-75">
                                Formula: `fare = distance_km x base_rate x class_multiplier`
                            </div>
                        </form>

                        <div class="table-responsive">
                            <table class="table table-dark table-striped align-middle">
                                <thead>
                                <tr>
                                    <th>Train Type</th>
                                    <th>Class</th>
                                    <th>Base/km</th>
                                    <th>Multiplier</th>
                                    <th>Fare</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="row" items="${previewRows}">
                                    <tr>
                                        <td>${row.trainType}</td>
                                        <td>${row.classType}</td>
                                        <td>${row.baseRatePerKm}</td>
                                        <td>${row.multiplier}</td>
                                        <td class="fw-bold text-success">${row.fare}</td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                        <div class="small opacity-75 mt-2">
                            GST + Service charge are applied later in customer booking summary.
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>

