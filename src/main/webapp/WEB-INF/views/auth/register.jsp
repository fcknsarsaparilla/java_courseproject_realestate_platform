<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Регистрация"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-6">
        <div class="card shadow-sm border-0">
            <div class="card-body p-5">
                <h2 class="text-center mb-4 fw-bold">
                    <i class="bi bi-person-plus text-primary"></i> Регистрация
                </h2>

                <form method="POST" action="${pageContext.request.contextPath}/register" novalidate>
                    <input type="hidden" name="_csrf" value="${csrfToken}">

                    <div class="mb-3">
                        <label class="form-label fw-semibold">ФИО <span class="text-danger">*</span></label>
                        <input type="text" class="form-control" name="fullName"
                               value="${formData.fullName}" required placeholder="Иванов Иван Иванович">
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Email <span class="text-danger">*</span></label>
                        <input type="email" class="form-control" name="email"
                               value="${formData.email}" required placeholder="ivan@example.com">
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Телефон</label>
                        <input type="tel" class="form-control" name="phone"
                               value="${formData.phone}" placeholder="+375-29-000-00-00">
                    </div>
                    <div class="mb-3">
                        <label class="form-label fw-semibold">Пароль <span class="text-danger">*</span></label>
                        <input type="password" class="form-control" name="password"
                               required minlength="6" placeholder="Минимум 6 символов">
                        <div class="form-text">Минимум 6 символов</div>
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-semibold">Я хочу</label>
                        <div class="d-flex gap-3">
                            <div class="form-check">
                                <input class="form-check-input" type="radio" name="role"
                                       value="BUYER" id="roleBuyer"
                                       ${empty formData or formData.role == 'BUYER' ? 'checked' : ''}>
                                <label class="form-check-label" for="roleBuyer">
                                    <i class="bi bi-search"></i> Покупать
                                </label>
                            </div>
                            <div class="form-check">
                                <input class="form-check-input" type="radio" name="role"
                                       value="SELLER" id="roleSeller"
                                       ${formData.role == 'SELLER' ? 'checked' : ''}>
                                <label class="form-check-label" for="roleSeller">
                                    <i class="bi bi-house"></i> Продавать
                                </label>
                            </div>
                        </div>
                    </div>
                    <button type="submit" class="btn btn-primary w-100 py-2 fw-semibold">
                        <i class="bi bi-person-check me-2"></i>Зарегистрироваться
                    </button>
                </form>

                <hr class="my-4">
                <p class="text-center mb-0">
                    Уже есть аккаунт?
                    <a href="${pageContext.request.contextPath}/login" class="fw-semibold">Войти</a>
                </p>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
