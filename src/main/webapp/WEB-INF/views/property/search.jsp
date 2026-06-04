<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Поиск объявлений"/>
<%@ include file="../layout/header.jsp" %>

<h1 class="mb-4 fw-bold">Поиск недвижимости</h1>

<!-- ===== Форма поиска ===== -->
<div class="card border-0 shadow-sm mb-4">
    <div class="card-body p-4">
        <form method="GET" action="${pageContext.request.contextPath}/search" id="searchForm">
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label">Поиск по тексту</label>
                    <input type="text" class="form-control" name="query"
                           value="${searchDto.query}" placeholder="Название, описание...">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Город</label>
                    <input type="text" class="form-control" name="city"
                           value="${searchDto.city}" placeholder="Минск, Гомель...">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Тип недвижимости</label>
                    <select class="form-select" name="type">
                        <option value="">Все типы</option>
                        <c:forEach var="type" items="${propertyTypes}">
                            <option value="${type}" ${searchDto.type == type ? 'selected' : ''}>
                                ${type.displayName}
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-2">
                    <label class="form-label">Комнат</label>
                    <input type="number" class="form-control" name="rooms"
                           value="${searchDto.rooms}" min="0" placeholder="Любое">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Цена от (Br)</label>
                    <input type="number" class="form-control" name="minPrice"
                           value="${searchDto.minPrice}" min="0" step="100000">
                </div>
                <div class="col-md-3">
                    <label class="form-label">Цена до (Br)</label>
                    <input type="number" class="form-control" name="maxPrice"
                           value="${searchDto.maxPrice}" min="0" step="100000">
                </div>
                <div class="col-md-2">
                    <label class="form-label">Площадь от (м²)</label>
                    <input type="number" class="form-control" name="minArea"
                           value="${searchDto.minArea}" min="0">
                </div>
                <div class="col-md-2">
                    <label class="form-label">Площадь до (м²)</label>
                    <input type="number" class="form-control" name="maxArea"
                           value="${searchDto.maxArea}" min="0">
                </div>
                <div class="col-md-2">
                    <label class="form-label">Сортировка</label>
                    <select class="form-select" name="sortBy">
                        <option value="date_desc" ${searchDto.sortBy == 'date_desc' ? 'selected' : ''}>Новые первые</option>
                        <option value="date_asc" ${searchDto.sortBy == 'date_asc' ? 'selected' : ''}>Старые первые</option>
                        <option value="price_asc" ${searchDto.sortBy == 'price_asc' ? 'selected' : ''}>Цена ↑</option>
                        <option value="price_desc" ${searchDto.sortBy == 'price_desc' ? 'selected' : ''}>Цена ↓</option>
                    </select>
                </div>
                <div class="col-12 d-flex gap-2">
                    <button type="submit" class="btn btn-primary px-4">
                        <i class="bi bi-search me-2"></i>Найти
                    </button>
                    <a href="${pageContext.request.contextPath}/search" class="btn btn-outline-secondary">
                        <i class="bi bi-x-circle me-1"></i>Сбросить
                    </a>
                </div>
            </div>
        </form>
    </div>
</div>

<!-- ===== Результаты поиска ===== -->
<div class="d-flex justify-content-between align-items-center mb-3">
    <h5 class="mb-0">Найдено: <strong>${result.totalCount}</strong> объявлений</h5>
</div>

<c:choose>
    <c:when test="${empty result.properties}">
        <div class="text-center py-5 text-muted">
            <i class="bi bi-house-slash fs-1"></i>
            <p class="mt-3 fs-5">По вашему запросу объявлений не найдено</p>
        </div>
    </c:when>
    <c:otherwise>
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4 mb-4">
            <c:forEach var="property" items="${result.properties}">
                <div class="col">
                    <div class="card h-100 border-0 shadow-sm property-card">
                        <!-- Фото -->
                        <c:set var="photos" value="${property.photoUrlArray}"/>
                        <c:choose>
                            <c:when test="${photos.length > 0}">
                                <img src="${photos[0]}" class="card-img-top property-img"
                                     alt="${property.title}" onerror="this.src='${pageContext.request.contextPath}/images/no-photo.svg'">
                            </c:when>
                            <c:otherwise>
                                <div class="property-img bg-light d-flex align-items-center justify-content-center">
                                    <i class="bi bi-house-door text-muted fs-1"></i>
                                </div>
                            </c:otherwise>
                        </c:choose>

                        <div class="card-body">
                            <!-- Тип и статус -->
                            <div class="d-flex justify-content-between mb-2">
                                <span class="badge bg-primary-subtle text-primary">
                                    ${property.propertyType.displayName}
                                </span>
                                <c:if test="${property.sold}">
                                    <span class="badge bg-danger">Продано</span>
                                </c:if>
                            </div>

                            <h5 class="card-title">
                                <a href="${pageContext.request.contextPath}/property/view?id=${property.id}"
                                   class="text-decoration-none text-dark stretched-link">
                                    <c:out value="${property.title}"/>
                                </a>
                            </h5>

                            <p class="text-muted small mb-2">
                                <i class="bi bi-geo-alt me-1"></i>
                                <c:out value="${property.city}"/>, <c:out value="${property.address}"/>
                            </p>

                            <div class="row text-muted small g-2 mb-3">
                                <div class="col-auto">
                                    <i class="bi bi-arrows-angle-expand me-1"></i>${property.area} м²
                                </div>
                                <c:if test="${property.rooms != null}">
                                    <div class="col-auto">
                                        <i class="bi bi-door-open me-1"></i>${property.rooms} комн.
                                    </div>
                                </c:if>
                                <c:if test="${property.floor != null}">
                                    <div class="col-auto">
                                        <i class="bi bi-building me-1"></i>${property.floor}/${property.totalFloors} эт.
                                    </div>
                                </c:if>
                            </div>

                            <div class="d-flex justify-content-between align-items-center">
                                <span class="fs-5 fw-bold text-success">
                                    <fmt:formatNumber value="${property.price}" type="number" maxFractionDigits="0"/>
                                    ${property.currency == 'USD' ? '$' : 'Br'}
                                </span>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <!-- ===== Пагинация ===== -->
        <c:if test="${result.totalPages > 1}">
            <nav>
                <ul class="pagination justify-content-center">
                    <c:if test="${result.hasPreviousPage}">
                        <li class="page-item">
                            <a class="page-link" href="?page=${result.page - 1}&query=${searchDto.query}&city=${searchDto.city}&type=${searchDto.type}&sortBy=${searchDto.sortBy}">
                                &laquo;
                            </a>
                        </li>
                    </c:if>
                    <c:forEach begin="1" end="${result.totalPages}" var="p">
                        <li class="page-item ${p == result.page ? 'active' : ''}">
                            <a class="page-link" href="?page=${p}&query=${searchDto.query}&city=${searchDto.city}&type=${searchDto.type}&sortBy=${searchDto.sortBy}">
                                ${p}
                            </a>
                        </li>
                    </c:forEach>
                    <c:if test="${result.hasNextPage}">
                        <li class="page-item">
                            <a class="page-link" href="?page=${result.page + 1}&query=${searchDto.query}&city=${searchDto.city}&type=${searchDto.type}&sortBy=${searchDto.sortBy}">
                                &raquo;
                            </a>
                        </li>
                    </c:if>
                </ul>
            </nav>
        </c:if>
    </c:otherwise>
</c:choose>

<%@ include file="../layout/footer.jsp" %>
