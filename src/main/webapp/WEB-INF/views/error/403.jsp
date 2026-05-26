<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="ru"><head><meta charset="UTF-8">
<title>403 — Доступ запрещён</title>
<link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
</head><body class="bg-light d-flex align-items-center justify-content-center" style="min-height:100vh">
<div class="text-center">
    <h1 class="display-1 fw-bold text-danger">403</h1>
    <h2 class="mb-3">Доступ запрещён</h2>
    <p class="text-muted mb-4">У вас нет прав для доступа к этой странице.</p>
    <a href="${pageContext.request.contextPath}/search" class="btn btn-primary">На главную</a>
</div>
</body></html>
