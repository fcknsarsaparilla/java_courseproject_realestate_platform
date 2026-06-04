<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Редактировать объявление"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-lg-8">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-5">
                <h2 class="mb-4 fw-bold">
                    <i class="bi bi-pencil-square text-primary me-2"></i>Редактировать объявление
                </h2>

                <form method="POST" action="${pageContext.request.contextPath}/property/edit" novalidate>
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <input type="hidden" name="id" value="${property.id}">

                    <div class="row g-3">
                        <div class="col-12">
                            <label class="form-label fw-semibold">Заголовок *</label>
                            <input type="text" class="form-control" name="title"
                                   value="${property.title}" required maxlength="512">
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Тип *</label>
                            <select class="form-select" name="propertyType" required>
                                <c:forEach var="type" items="${propertyTypes}">
                                    <option value="${type}" ${property.propertyType == type ? 'selected' : ''}>
                                        ${type.displayName}
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Валюта</label>
                            <select class="form-select" name="currency">
                                <option value="BYN" ${property.currency == 'BYN' ? 'selected' : ''}>Br (бел. рубли)</option>
                                <option value="USD" ${property.currency == 'USD' ? 'selected' : ''}>$ (доллары)</option>
                            </select>
                        </div>
                        <div class="col-md-4">
                            <label class="form-label fw-semibold">Цена *</label>
                            <input type="number" class="form-control" name="price"
                                   value="${property.price}" required min="1">
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Город *</label>
                            <input type="text" class="form-control" name="city"
                                   value="${property.city}" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label fw-semibold">Адрес *</label>
                            <input type="text" class="form-control" name="address"
                                   value="${property.address}" required>
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Площадь (м²) *</label>
                            <input type="number" class="form-control" name="area"
                                   value="${property.area}" required min="1" step="0.1">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Комнат</label>
                            <input type="number" class="form-control" name="rooms"
                                   value="${property.rooms}" min="0">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Этаж</label>
                            <input type="number" class="form-control" name="floor"
                                   value="${property.floor}" min="1">
                        </div>
                        <div class="col-md-3">
                            <label class="form-label fw-semibold">Этажность</label>
                            <input type="number" class="form-control" name="totalFloors"
                                   value="${property.totalFloors}" min="1">
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Описание</label>
                            <textarea class="form-control" name="description" rows="5">${property.description}</textarea>
                        </div>
                        <div class="col-12">
                            <label class="form-label fw-semibold">Фотографии (до 5 URL)</label>
                            <textarea class="form-control" name="photoUrls" rows="5"><c:forEach var="url" items="${property.photoUrlArray}">${url}
</c:forEach></textarea>
                        </div>
                        <div class="col-12 d-flex gap-2">
                            <button type="submit" class="btn btn-primary px-5 py-2">
                                <i class="bi bi-check-lg me-2"></i>Сохранить
                            </button>
                            <a href="${pageContext.request.contextPath}/property/view?id=${property.id}"
                               class="btn btn-outline-secondary">Отмена</a>
                        </div>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
