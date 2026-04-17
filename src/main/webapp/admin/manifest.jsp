<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Passenger Manifest</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .accent { color:#ff8a00; }
        .seat-box { border: 1px solid rgba(255,255,255,0.15); border-radius: 10px; padding: 10px; }
        .cnf { color:#ff4d4d; font-weight:700; }
        .rac { color:#ffd54a; font-weight:700; }
        .avl { color:#7CFFB2; }
        @media print { body { background:white !important; color:black !important; } }
    </style>
</head>
<body>
<div class="container py-4">
    <div class="d-flex justify-content-between align-items-start mb-3">
        <div>
            <h3 class="m-0"><span class="accent">Manifest</span> - ${train.train_number} (${train.train_name})</h3>
            <div class="opacity-75">Journey Date: ${journeyDate}</div>
        </div>
        <div class="text-end">
            <button class="btn btn-warning" onclick="window.print()">Print</button>
            <a class="btn btn-outline-light ms-2" href="${pageContext.request.contextPath}/admin/bookings">Back</a>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-danger">${error}</div>
    </c:if>

    <c:forEach var="cm" items="${manifests}">
        <div class="seat-box mb-4">
            <h5 class="mb-2">Coach: ${cm.coachType} (Coach ID: ${cm.coachId})</h5>

            <div class="table-responsive">
                <table class="table table-dark table-sm align-middle">
                    <thead>
                    <tr>
                        <th>Berth #</th>
                        <th>Type</th>
                        <th>Confirmed</th>
                        <th>RAC</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="entry" items="${cm.berths}">
                        <c:set var="bm" value="${entry.value}"/>
                        <tr>
                            <td>${bm.berthNumber}</td>
                            <td>${bm.berthType}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty bm.confirmedNames}">
                                        <div class="cnf">${bm.confirmedNames[0]}</div>
                                    </c:when>
                                    <c:otherwise><span class="avl">-</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty bm.racNames}">
                                        <div class="rac">${bm.racNames[0]}</div>
                                        <c:if test="${fn:length(bm.racNames) > 1}"><div class="rac">${bm.racNames[1]}</div></c:if>
                                    </c:when>
                                    <c:otherwise><span class="avl">-</span></c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>

            <c:if test="${not empty cm.waitlistNames}">
                <div class="mt-3">
                    <div class="fw-bold mb-1">Waitlist (WL)</div>
                    <ul class="mb-0">
                        <c:forEach var="name" items="${cm.waitlistNames}">
                            <li>${name}</li>
                        </c:forEach>
                    </ul>
                </div>
            </c:if>
        </div>
    </c:forEach>
</div>
</body>
</html>

