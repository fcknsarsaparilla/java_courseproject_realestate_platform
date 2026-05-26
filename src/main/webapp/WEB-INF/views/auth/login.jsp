<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Вход"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-5">
        <div class="card shadow-sm border-0">
            <div class="card-body p-5">
                <h2 class="text-center mb-4 fw-bold">
                    <i class="bi bi-door-open text-primary"></i> Вход
                </h2>

                <c:if test="${not empty param.logout}">
                    <div class="alert alert-info">Вы вышли из системы</div>
                </c:if>
                <c:if test="${param.error == 'blocked'}">
                    <div class="alert alert-danger">Ваш аккаунт заблокирован</div>
                </c:if>

                <form method="POST" action="${pageContext.request.contextPath}/login" novalidate>
                    <input type="hidden" name="_csrf" value="${csrfToken}">

                    <div class="mb-3">
                        <label class="form-label fw-semibold">Email</label>
                        <input type="email" class="form-control" name="email"
                               placeholder="your@email.com" required autocomplete="email">
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-semibold">Пароль</label>
                        <input type="password" class="form-control" name="password"
                               placeholder="••••••••" required autocomplete="current-password">
                    </div>
                    <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                        <i class="bi bi-box-arrow-in-right me-2"></i>Войти
                    </button>
                </form>

                <hr class="my-4">
                <p class="text-center mb-0">
                    Нет аккаунта?
                    <a href="${pageContext.request.contextPath}/register" class="fw-semibold">
                        Зарегистрироваться
                    </a>
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
