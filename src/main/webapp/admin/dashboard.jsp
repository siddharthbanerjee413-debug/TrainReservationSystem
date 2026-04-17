<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Admin Dashboard</title>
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
                    <a class="list-group-item list-group-item-action bg-transparent text-white" href="${pageContext.request.contextPath}/customer/dashboard">Customer View</a>
                </div>
            </div>
        </nav>

        <main class="col-12 col-md-9 col-lg-10 px-4 py-4">
            <div class="d-flex align-items-center justify-content-between mb-3">
                <div>
                    <h3 class="m-0"><span class="accent">Admin</span> Dashboard</h3>
                    <div class="small opacity-75">Logged in as: <b>${sessionScope.userName}</b></div>
                </div>
                <div class="small opacity-75">Today: <%= new java.util.Date() %></div>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-12 col-md-6 col-xl-3">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="small opacity-75">Total Trains</div>
                            <div class="fs-3 fw-bold text-success">${totalTrains}</div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-md-6 col-xl-3">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="small opacity-75">Total Bookings Today</div>
                            <div class="fs-3 fw-bold text-warning">${totalBookingsToday}</div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-md-6 col-xl-3">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="small opacity-75">Total Revenue Today</div>
                            <div class="fs-3 fw-bold text-info">${totalRevenueToday}</div>
                        </div>
                    </div>
                </div>
                <div class="col-12 col-md-6 col-xl-3">
                    <div class="card shadow-sm h-100">
                        <div class="card-body">
                            <div class="small opacity-75">Active Waitlists</div>
                            <div class="fs-3 fw-bold text-danger">${activeWaitlists}</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row g-3">
                <div class="col-12 col-lg-6">
                    <div class="card p-3 shadow-sm">
                        <div class="d-flex align-items-center justify-content-between mb-2">
                            <h5 class="m-0">Top 5 Most Popular Routes</h5>
                        </div>
                        <canvas id="topRoutesChart" height="180"></canvas>
                    </div>
                </div>
                <div class="col-12 col-lg-6">
                    <div class="card p-3 shadow-sm">
                        <div class="d-flex align-items-center justify-content-between mb-2">
                            <h5 class="m-0">Bookings Over Last 7 Days</h5>
                        </div>
                        <canvas id="bookings7DaysChart" height="180"></canvas>
                    </div>
                </div>
            </div>
        </main>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.1/dist/chart.umd.min.js"></script>
<script>
    const topRouteLabels = [${topRoutesLabelsJson}];
    const topRouteCounts = [${topRoutesCountsJson}];

    const dailyLabels = [${dailyLabelsJson}];
    const dailyCounts = [${dailyCountsJson}];

    new Chart(document.getElementById('topRoutesChart'), {
        type: 'bar',
        data: {
            labels: topRouteLabels,
            datasets: [{
                label: 'Bookings',
                data: topRouteCounts,
                backgroundColor: 'rgba(255,138,0,0.7)',
                borderColor: 'rgba(255,138,0,1)',
                borderWidth: 1
            }]
        },
        options: {
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });

    new Chart(document.getElementById('bookings7DaysChart'), {
        type: 'line',
        data: {
            labels: dailyLabels,
            datasets: [{
                label: 'Bookings',
                data: dailyCounts,
                borderColor: 'rgba(255,138,0,1)',
                backgroundColor: 'rgba(255,138,0,0.25)',
                tension: 0.25
            }]
        },
        options: {
            plugins: { legend: { display: false } },
            scales: { y: { beginAtZero: true } }
        }
    });
</script>
</body>
</html>

