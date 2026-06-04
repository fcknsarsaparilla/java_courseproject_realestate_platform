<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="${property.title}"/>
<%@ include file="../layout/header.jsp" %>

<div class="row g-4">
    <!-- Основная информация -->
    <div class="col-lg-8">
        <!-- Фотогалерея -->
        <c:if test="${photos.length > 0}">
            <div id="photoCarousel" class="carousel slide mb-4 rounded overflow-hidden shadow-sm">
                <div class="carousel-inner">
                    <c:forEach var="photo" items="${photos}" varStatus="st">
                        <div class="carousel-item ${st.first ? 'active' : ''}">
                            <img src="${photo}" class="d-block w-100 property-detail-img"
                                 alt="Фото ${st.index + 1}"
                                 onerror="this.src='${pageContext.request.contextPath}/images/no-photo.svg'">
                        </div>
                    </c:forEach>
                </div>
                <c:if test="${photos.length > 1}">
                    <button class="carousel-control-prev" type="button"
                            data-bs-target="#photoCarousel" data-bs-slide="prev">
                        <span class="carousel-control-prev-icon"></span>
                    </button>
                    <button class="carousel-control-next" type="button"
                            data-bs-target="#photoCarousel" data-bs-slide="next">
                        <span class="carousel-control-next-icon"></span>
                    </button>
                </c:if>
            </div>
        </c:if>

        <div class="card border-0 shadow-sm">
            <div class="card-body p-4">
                <div class="d-flex justify-content-between align-items-start mb-3">
                    <div>
                        <span class="badge bg-primary me-2">${property.propertyType.displayName}</span>
                        <c:if test="${property.sold}">
                            <span class="badge bg-danger">Продано</span>
                        </c:if>
                        <c:if test="${not property.active and not property.sold}">
                            <span class="badge bg-warning text-dark">Снято с публикации</span>
                        </c:if>
                    </div>
                    <small class="text-muted">
                        <i class="bi bi-calendar3 me-1"></i>
                        <fmt:formatDate value="${property.createdAt}" pattern="dd.MM.yyyy"/>
                    </small>
                </div>

                <h1 class="h2 fw-bold mb-2"><c:out value="${property.title}"/></h1>
                <p class="text-muted mb-3">
                    <i class="bi bi-geo-alt-fill text-danger me-1"></i>
                    <c:out value="${property.city}"/>, <c:out value="${property.address}"/>
                </p>

                <!-- Характеристики -->
                <div class="row g-3 mb-4">
                    <div class="col-6 col-md-3 text-center border-end">
                        <div class="text-muted small">Площадь</div>
                        <div class="fw-bold">${property.area} м²</div>
                    </div>
                    <c:if test="${property.rooms != null}">
                        <div class="col-6 col-md-3 text-center border-end">
                            <div class="text-muted small">Комнат</div>
                            <div class="fw-bold">${property.rooms}</div>
                        </div>
                    </c:if>
                    <c:if test="${property.floor != null}">
                        <div class="col-6 col-md-3 text-center border-end">
                            <div class="text-muted small">Этаж</div>
                            <div class="fw-bold">${property.floor}/${property.totalFloors}</div>
                        </div>
                    </c:if>
                </div>

                <h5 class="fw-semibold">Описание</h5>
                <p class="text-muted"><c:out value="${property.description}"/></p>
            </div>
        </div>
    </div>

    <!-- Боковая панель -->
    <div class="col-lg-4">
        <!-- Цена -->
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body p-4 text-center">
                <div class="display-6 fw-bold text-success mb-1">
                    <fmt:formatNumber value="${property.price}" type="number" maxFractionDigits="0"/>
                    ${property.currency == 'USD' ? '$' : 'Br'}
                </div>
                <div class="text-muted small">
                    ≈ <fmt:formatNumber value="${property.price / property.area}" type="number" maxFractionDigits="0"/>
                    ${property.currency == 'USD' ? '$' : 'Br'}/м²
                </div>
            </div>
        </div>

        <!-- Продавец -->
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body p-3">
                <h6 class="fw-semibold mb-2"><i class="bi bi-person-badge me-2"></i>Продавец</h6>
                <div><c:out value="${property.seller.fullName}"/></div>
                <c:if test="${not empty property.seller.phone}">
                    <div class="text-muted small">
                        <i class="bi bi-telephone me-1"></i>
                        <c:out value="${property.seller.phone}"/>
                    </div>
                </c:if>
            </div>
        </div>

        <!-- Действия для авторизованных пользователей -->
        <c:if test="${not empty sessionScope.currentUser}">
            <c:set var="user" value="${sessionScope.currentUser}"/>

            <!-- Кнопки для покупателя -->
            <c:if test="${user.role == 'BUYER' and property.active and not property.sold}">
                <div class="d-grid gap-2">
                    <!-- Избранное -->
                    <form method="POST"
                          action="${pageContext.request.contextPath}/favorites/${isFavorite ? 'remove' : 'add'}">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="propertyId" value="${property.id}">
                        <button type="submit"
                                class="btn ${isFavorite ? 'btn-warning' : 'btn-outline-warning'} w-100">
                            <i class="bi bi-heart${isFavorite ? '-fill' : ''} me-2"></i>
                            ${isFavorite ? 'В избранном' : 'В избранное'}
                        </button>
                    </form>

                    <!-- Забронировать просмотр -->
                    <a href="${pageContext.request.contextPath}/viewing/request?propertyId=${property.id}"
                       class="btn btn-outline-primary">
                        <i class="bi bi-calendar-check me-2"></i>Записаться на просмотр
                    </a>

                    <!-- Предложение о покупке -->
                    <a href="${pageContext.request.contextPath}/transaction/offer?propertyId=${property.id}"
                       class="btn btn-success">
                        <i class="bi bi-currency-exchange me-2"></i>Сделать предложение
                    </a>
                </div>
            </c:if>

            <!-- Кнопки для продавца/владельца -->
            <c:if test="${(user.role == 'SELLER' or user.role == 'ADMIN')
                          and property.seller.id == user.id}">
                <div class="d-grid gap-2">
                    <a href="${pageContext.request.contextPath}/property/edit?id=${property.id}"
                       class="btn btn-outline-primary">
                        <i class="bi bi-pencil me-2"></i>Редактировать
                    </a>
                    <form method="POST"
                          action="${pageContext.request.contextPath}/property/${property.active ? 'deactivate' : 'activate'}">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="id" value="${property.id}">
                        <button type="submit"
                                class="btn ${property.active ? 'btn-outline-secondary' : 'btn-outline-success'} w-100">
                            <i class="bi bi-${property.active ? 'eye-slash' : 'eye'} me-2"></i>
                            ${property.active ? 'Снять с публикации' : 'Опубликовать'}
                        </button>
                    </form>
                </div>
            </c:if>

            <!-- Кнопки для ADMIN -->
            <c:if test="${user.role == 'ADMIN'}">
                <div class="d-grid gap-2 mt-2">
                    <form method="POST"
                          action="${pageContext.request.contextPath}/property/delete"
                          onsubmit="return confirm('Удалить объявление навсегда?')">
                        <input type="hidden" name="_csrf" value="${csrfToken}">
                        <input type="hidden" name="id" value="${property.id}">
                        <button type="submit" class="btn btn-danger w-100">
                            <i class="bi bi-trash me-2"></i>Удалить (Admin)
                        </button>
                    </form>
                </div>
            </c:if>
        </c:if>

        <c:if test="${empty sessionScope.currentUser}">
            <div class="alert alert-info mt-3 text-center">
                <a href="${pageContext.request.contextPath}/login">Войдите</a>, чтобы взаимодействовать с объявлением
            </div>
        </c:if>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
