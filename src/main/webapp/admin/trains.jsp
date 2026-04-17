<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Train Master Management</title>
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
                    <h3 class="m-0"><span class="accent">Train</span> Master</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
            </div>

            <c:if test="${not empty error}">
                <div class="alert alert-danger">${error}</div>
            </c:if>

            <div class="row g-3 mb-3">
                <div class="col-12 col-lg-5">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">${editingTrain != null ? 'Edit Train' : 'Add Train'}</h5>
                        <form method="post" action="${pageContext.request.contextPath}/admin/trains">
                            <input type="hidden" name="action" value="save"/>
                            <c:if test="${editingTrain != null}">
                                <input type="hidden" name="trainId" value="${editingTrain.train_id}"/>
                            </c:if>

                            <div class="mb-3">
                                <label class="form-label">Train Number</label>
                                <input class="form-control" name="trainNumber" value="${editingTrain != null ? editingTrain.train_number : ''}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Train Name</label>
                                <input class="form-control" name="trainName" value="${editingTrain != null ? editingTrain.train_name : ''}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">Train Type</label>
                                <select class="form-select" name="trainType" required>
                                    <option value="Express" ${editingTrain != null && editingTrain.train_type=='Express' ? 'selected' : ''}>Express</option>
                                    <option value="Superfast" ${editingTrain != null && editingTrain.train_type=='Superfast' ? 'selected' : ''}>Superfast</option>
                                    <option value="Passenger" ${editingTrain != null && editingTrain.train_type=='Passenger' ? 'selected' : ''}>Passenger</option>
                                </select>
                            </div>

                            <div class="mb-3">
                                <label class="form-label d-block mb-2">Days Running</label>
                                <div class="d-flex flex-wrap gap-2">
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="mon" value="Mon"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Mon') ? 'checked' : ''}>
                                        Mon
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="tue" value="Tue"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Tue') ? 'checked' : ''}>
                                        Tue
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="wed" value="Wed"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Wed') ? 'checked' : ''}>
                                        Wed
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="thu" value="Thu"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Thu') ? 'checked' : ''}>
                                        Thu
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="fri" value="Fri"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Fri') ? 'checked' : ''}>
                                        Fri
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="sat" value="Sat"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Sat') ? 'checked' : ''}>
                                        Sat
                                    </label>
                                    <label class="btn btn-sm btn-outline-light">
                                        <input type="checkbox" name="sun" value="Sun"
                                               ${editingTrain != null && editingTrain.days_running != null && fn:contains(editingTrain.days_running,'Sun') ? 'checked' : ''}>
                                        Sun
                                    </label>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-check-label">
                                    <input class="form-check-input" type="checkbox" name="isActive" value="1"
                                           ${editingTrain == null || editingTrain.is_active ? 'checked' : ''}>
                                    Active
                                </label>
                            </div>

                            <button class="btn btn-warning w-100" type="submit">Save</button>
                        </form>
                    </div>
                </div>

                <div class="col-12 col-lg-7">
                    <div class="card shadow-sm p-3">
                        <h5 class="mb-3">All Trains</h5>
                        <div class="table-responsive">
                            <table class="table table-dark table-striped align-middle">
                                <thead>
                                <tr>
                                    <th>Number</th>
                                    <th>Name</th>
                                    <th>Type</th>
                                    <th>Days</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach var="t" items="${trains}">
                                    <tr>
                                        <td>${t.train_number}</td>
                                        <td>${t.train_name}</td>
                                        <td>${t.train_type}</td>
                                        <td>${t.days_running}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${t.is_active}"><span class="text-success fw-bold">Active</span></c:when>
                                                <c:otherwise><span class="text-danger fw-bold">Inactive</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="text-nowrap">
                                            <a class="btn btn-sm btn-outline-light" href="${pageContext.request.contextPath}/admin/trains?trainId=${t.train_id}">Edit</a>
                                            <a class="btn btn-sm btn-outline-success ms-1" href="${pageContext.request.contextPath}/admin/coach-berths?trainId=${t.train_id}">Coaches/Berths</a>
                                            <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/trains" onsubmit="return confirm('Delete this train?')">
                                                <input type="hidden" name="action" value="delete"/>
                                                <input type="hidden" name="trainId" value="${t.train_id}"/>
                                                <button class="btn btn-sm btn-danger" type="submit">Delete</button>
                                            </form>
                                            <form class="d-inline" method="post" action="${pageContext.request.contextPath}/admin/trains">
                                                <input type="hidden" name="action" value="toggle"/>
                                                <input type="hidden" name="trainId" value="${t.train_id}"/>
                                                <button class="btn btn-sm btn-warning" type="submit">${t.is_active ? 'Deactivate' : 'Activate'}</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>
</body>
</html>

