<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Customer Login</title>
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
        <div class="col-12 col-md-5">
            <div class="card shadow">
                <div class="card-body p-4">
                    <h3 class="mb-3 text-center"><span class="accent">Train</span> Reservation - Customer</h3>

                    <c:if test="${not empty param.reset and param.reset eq 'success'}">
                        <div class="alert alert-success">Password updated successfully. Please login.</div>
                    </c:if>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger">${error}</div>
                    </c:if>

                    <form method="post" action="${pageContext.request.contextPath}/customer/login">
                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input class="form-control" type="email" name="email" required
                                   value="${email != null ? email : ''}">
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Password</label>
                            <input class="form-control" type="password" name="password" required>
                        </div>

                        <div class="mb-3">
                            <label class="form-label">CAPTCHA: What is ${sessionScope.captchaA} + ${sessionScope.captchaB} ?</label>
                            <input class="form-control" type="text" name="captchaAnswer" required>
                        </div>

                        <button class="btn btn-warning w-100" type="submit">Login</button>
                    </form>

                    <div class="mt-3 text-center">
                        <a href="${pageContext.request.contextPath}/customer/forgot-password" class="link-warning">Forgot Password?</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>

