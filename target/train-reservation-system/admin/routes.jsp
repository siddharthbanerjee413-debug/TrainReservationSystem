<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Route Management</title>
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
                    <h3 class="m-0"><span class="accent">Route</span> Builder</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="row g-3 mb-3">
                <div class="col-12 col-lg-6">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">Stops (Timeline)</h5>
                        <div class="list-group">
                            <c:forEach var="stop" items="${routeStops}">
                                <div class="list-group-item bg-transparent text-white">
                                    <div class="d-flex justify-content-between align-items-start">
                                        <div>
                                            <div class="fw-bold">Stop ${stop.stop_number}</div>
                                            <div class="small opacity-75">Station ID: ${stop.station_id}</div>
                                        </div>
                                        <div class="text-end small">
                                            <div>Arr: ${stop.arrival_time}</div>
                                            <div>Dep: ${stop.departure_time}</div>
                                            <div>Dist: ${stop.distance_from_source} km</div>
                                        </div>
                                    </div>
                                    <div class="mt-2 text-nowrap">
                                        <a class="btn btn-sm btn-outline-light" href="${pageContext.request.contextPath}/admin/routes?trainId=${trainId}&routeId=${stop.route_id}">Edit</a>
                                        <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/routes" onsubmit="return confirm('Delete this stop?')">
                                            <input type="hidden" name="action" value="deleteStop"/>
                                            <input type="hidden" name="routeId" value="${stop.route_id}"/>
                                            <input type="hidden" name="trainId" value="${trainId}"/>
                                            <button class="btn btn-sm btn-danger" type="submit">Delete</button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-lg-6">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">${editingStop != null ? 'Edit Route Stop' : 'Add Route Stop'}</h5>
                        <form method="post" action="${pageContext.request.contextPath}/admin/routes">
                            <input type="hidden" name="trainId" value="${trainId}"/>
                            <input type="hidden" name="action" value="saveStop"/>
                            <c:if test="${editingStop != null}">
                                <input type="hidden" name="routeId" value="${editingStop.route_id}"/>
                            </c:if>

                            <div class="mb-3">
                                <label class="form-label">Station Code</label>
                                <input class="form-control" name="stationCode" value="${editingStopStationCode != null ? editingStopStationCode : ''}" list="stationCodes" required>
                                <datalist id="stationCodes">
                                    <c:forEach var="st" items="${stations}">
                                        <option value="${st.station_code}"></option>
                                    </c:forEach>
                                </datalist>
                                <div class="small opacity-75 mt-1">Enter station code (e.g., NDLS).</div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label">Stop Number</label>
                                <input class="form-control" type="number" name="stopNumber"
                                       value="${editingStop != null ? editingStop.stop_number : ''}" required>
                            </div>

                            <div class="mb-3">
                                <label class="form-label">Arrival Time</label>
                                <input class="form-control" type="time" name="arrivalTime"
                                       value="${editingArrivalHHmm != null ? editingArrivalHHmm : ''}">
                            </div>

                            <div class="mb-3">
                                <label class="form-label">Departure Time</label>
                                <input class="form-control" type="time" name="departureTime"
                                       value="${editingDepartureHHmm != null ? editingDepartureHHmm : ''}">
                            </div>

                            <div class="mb-3">
                                <label class="form-label">Distance From Source (km)</label>
                                <input class="form-control" type="number" name="distanceFromSource"
                                       value="${editingStop != null ? editingStop.distance_from_source : ''}" required>
                            </div>

                            <button class="btn btn-warning w-100" type="submit">Save Stop</button>
                        </form>
                        <div class="mt-2 small opacity-75">
                            Tip: keep `stopNumber` unique per train.
                        </div>
                    </div>
                </div>
            </div>

        </main>
    </div>
</div>
</body>
</html>

