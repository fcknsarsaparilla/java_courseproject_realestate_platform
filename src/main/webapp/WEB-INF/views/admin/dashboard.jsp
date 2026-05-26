<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Административная панель"/>
<%@ include file="../layout/header.jsp" %>

<h1 class="mb-4 fw-bold"><i class="bi bi-shield-check text-danger me-2"></i>Панель администратора</h1>

<div class="row g-4 mb-4">
    <div class="col-md-4">
        <div class="card border-0 shadow-sm bg-primary text-white">
            <div class="card-body p-4 text-center">
                <i class="bi bi-people-fill fs-1"></i>
                <h2 class="fw-bold mt-2">${totalUsers}</h2>
                <p class="mb-0">Пользователей</p>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card border-0 shadow-sm bg-success text-white">
            <div class="card-body p-4 text-center">
                <i class="bi bi-house-fill fs-1"></i>
                <h2 class="fw-bold mt-2">${totalProperties}</h2>
                <p class="mb-0">Объявлений</p>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card border-0 shadow-sm bg-warning text-dark">
            <div class="card-body p-4 text-center">
                <i class="bi bi-currency-exchange fs-1"></i>
                <h2 class="fw-bold mt-2">${totalTransactions}</h2>
                <p class="mb-0">Сделок</p>
            </div>
        </div>
    </div>
</div>

<div class="row g-3">
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/admin/users"
           class="btn btn-outline-primary btn-lg w-100">
            <i class="bi bi-people me-2"></i>Управление пользователями
        </a>
    </div>
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/admin/properties"
           class="btn btn-outline-success btn-lg w-100">
            <i class="bi bi-house me-2"></i>Управление объявлениями
        </a>
    </div>
    <div class="col-md-4">
        <a href="${pageContext.request.contextPath}/admin/audit"
           class="btn btn-outline-secondary btn-lg w-100">
            <i class="bi bi-journal-text me-2"></i>Журнал аудита
        </a>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
