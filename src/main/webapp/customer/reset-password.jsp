<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Customer Reset Password</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
        body { background:#071a3a; color:#fff; }
        .card { background:#0b2a57; border:1px solid rgba(255,255,255,0.15); }
        .accent { color:#ff8a00; }
    </style>
</head>
<body>
<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-12 col-md-6">
            <div class="card shadow">
                <div class="card-body p-4">
                    <h3 class="mb-3 text-center"><span class="accent">Train</span> Reservation - Customer</h3>
                    <h5 class="mb-4 text-center">Reset Password</h5>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>

                    <c:if test="${empty error}">
                        <div class="alert alert-secondary">
                            Resetting password for <b>${email}</b>.
                        </div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/customer/reset-password">
                        <input type="hidden" name="token" value="${token}">
                        <div class="mb-3">
                            <label class="form-label">New Password</label>
                            <input class="form-control" type="password" name="newPassword" required minlength="6">
                        </div>
                        <button class="btn btn-warning w-100" type="submit">Update Password</button>
                    </form>

                    <div class="mt-3 text-center">
                        <a href="${pageContext.request.contextPath}/customer/login" class="link-warning">Back to Login</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>

