<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Разместить объявление"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-5">
                <h2 class="mb-4 fw-bold"><i class="bi bi-plus-circle text-primary me-2"></i>Новое объявление</h2>

                <form method="POST" action="${pageContext.request.contextPath}/property/create" novalidate>
                    <input type="hidden" name="_csrf" value="${csrfToken}">

                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label fw-semibold">Заголовок *</label>
                            <input type="text" class="form-control" name="title"
                                   required maxlength="512" placeholder="Например: 2-комн. квартира в центре Минска">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Тип недвижимости *</label>
                            <select class="form-select" name="propertyType" required>
                                <c:forEach var="type" items="${propertyTypes}">
                                    <option value="${type}">${type.displayName}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Валюта</label>
                            <select class="form-select" name="currency">
                                <option value="BYN">Br (бел. рубли)</option>
                                <option value="USD">$ (доллары)</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Цена *</label>
                            <input type="number" class="form-control" name="price"
                                   required min="1" step="1" placeholder="5000000">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Город *</label>
                            <input type="text" class="form-control" name="city"
                                   required placeholder="Минск">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Адрес *</label>
                            <input type="text" class="form-control" name="address"
                                   required placeholder="ул. Тверская, д. 1">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Площадь (м²) *</label>
                            <input type="number" class="form-control" name="area"
                                   required min="1" step="0.1" placeholder="60.5">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Комнат</label>
                            <input type="number" class="form-control" name="rooms"
                                   min="0" placeholder="2">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Этаж</label>
                            <input type="number" class="form-control" name="floor"
                                   min="1" placeholder="5">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Этажность</label>
                            <input type="number" class="form-control" name="totalFloors"
                                   min="1" placeholder="12">
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Описание</label>
                            <textarea class="form-control" name="description" rows="5"
                                      placeholder="Подробное описание объекта..."></textarea>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Фотографии (до 5 URL, каждый с новой строки)</label>
                            <textarea class="form-control" name="photoUrls" rows="5"
                                      placeholder="https://example.com/photo1.jpg&#10;https://example.com/photo2.jpg"></textarea>
                            <div class="form-text">Вставьте ссылки на фотографии объекта</div>
                        </div>
                        <div class="col-12 d-flex gap-2">
                            <button type="submit" class="btn btn-primary px-5 py-2">
                                <i class="bi bi-check-lg me-2"></i>Опубликовать
                            </button>
                            <a href="${pageContext.request.contextPath}/profile"
                               class="btn btn-outline-secondary px-4">Отмена</a>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
