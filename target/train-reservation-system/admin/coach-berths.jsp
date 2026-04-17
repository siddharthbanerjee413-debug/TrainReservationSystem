<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Coach & Berth Setup</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .card { background:#0b2a57; border:1px solid rgba(255,255,255,0.15); }
        .accent { color:#ff8a00; }
        .seat {
            min-width: 64px;
            border-radius: 8px;
            padding: 8px 6px;
            border: 1px solid rgba(255,255,255,0.15);
            text-align: center;
            font-size: 12px;
            font-weight: 600;
        }
        .seat.available { background: rgba(25,135,84,0.25); }
        .seat.confirmed { background: rgba(220,53,69,0.35); }
        .seat.rac { background: rgba(255,193,7,0.35); }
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
                    <h3 class="m-0"><span class="accent">Coach</span> & Berth Setup</h3>
                    <div class="small opacity-75">
                        Train: <b>${train != null ? train.train_number : ''}</b> - ${train != null ? train.train_name : ''}
                    </div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="card shadow-sm p-3 mb-3">
                <div class="row g-3 align-items-end">
                    <div class="col-12 col-lg-5">
                        <label class="form-label">Journey Date (for occupancy coloring)</label>
                        <form method="get" action="${pageContext.request.contextPath}/admin/coach-berths" class="row g-2 align-items-end">
                            <input type="hidden" name="trainId" value="${param.trainId}">
                            <input type="hidden" name="coachId" value="${coachId}">
                            <div class="col-12 col-md-6">
                                <input class="form-control" type="date" name="journeyDate" value="${journeyDate}" required>
                            </div>
                            <div class="col-12 col-md-6">
                                <button class="btn btn-warning w-100" type="submit">Refresh</button>
                            </div>
                        </form>
                    </div>
                    <div class="col-12 col-lg-7">
                        <form method="post" action="${pageContext.request.contextPath}/admin/coach-berths" class="row g-2 align-items-end">
                            <input type="hidden" name="action" value="addCoach">
                            <input type="hidden" name="trainId" value="${param.trainId}">
                            <div class="col-12 col-md-6">
                                <label class="form-label">Add Coach</label>
                                <select class="form-select" name="coachType" required>
                                    <option value="SL">SL</option>
                                    <option value="3AC">3AC</option>
                                    <option value="2AC">2AC</option>
                                    <option value="1AC">1AC</option>
                                </select>
                            </div>
                            <div class="col-12 col-md-6">
                                <button class="btn btn-warning w-100" type="submit">Add & Generate Berths</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>

            <div class="row g-3">
                <div class="col-12 col-lg-4">
                    <div class="card shadow-sm p-3 mb-3">
                        <h5 class="mb-2">Coaches</h5>
                        <c:if test="${empty coaches}">
                            <div class="small opacity-75">No coaches yet.</div>
                        </c:if>
                        <div class="d-flex flex-column gap-2">
                            <c:forEach var="c" items="${coaches}">
                                <a class="btn btn-sm ${coachId == c.coach_id ? 'btn-warning' : 'btn-outline-light'}"
                                   href="${pageContext.request.contextPath}/admin/coach-berths?trainId=${param.trainId}&coachId=${c.coach_id}&journeyDate=${journeyDate}">
                                    ${c.coach_type} (Coach #${c.coach_id})
                                </a>
                            </c:forEach>
                        </div>

                        <hr class="border-light opacity-25 my-3"/>
                        <div class="small opacity-75">Legend:</div>
                        <div class="d-flex gap-2 align-items-center mt-2">
                            <div class="seat available" style="min-width:44px;">AVL</div>
                            <div class="seat rac" style="min-width:44px;">RAC</div>
                            <div class="seat confirmed" style="min-width:44px;">CNF</div>
                        </div>
                    </div>
                </div>

                <div class="col-12 col-lg-8">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-2">Berth Grid</h5>
                        <div class="row g-2">
                            <c:forEach var="b" items="${berths}">
                                <c:set var="st" value="${berthStatus[b.berth_id]}"/>
                                <div class="col-6 col-sm-4 col-md-3 col-lg-2">
                                    <div class="seat ${st == 'CONFIRMED' ? 'confirmed' : (st == 'RAC' ? 'rac' : 'available')}">
                                        #${b.berth_number}<br/>
                                        ${b.berth_type}
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>

