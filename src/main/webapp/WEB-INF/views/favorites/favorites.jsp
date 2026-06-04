<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Избранное"/>
<%@ include file="../layout/header.jsp" %>

<h1 class="mb-4 fw-bold"><i class="bi bi-heart-fill text-danger me-2"></i>Избранное</h1>

<c:choose>
    <c:when test="${empty favorites}">
        <div class="text-center py-5 text-muted">
            <i class="bi bi-heart fs-1"></i>
            <p class="mt-3 fs-5">В избранном пока нет объявлений</p>
            <a href="${pageContext.request.contextPath}/search" class="btn btn-primary">Перейти к поиску</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="row row-cols-1 row-cols-md-2 row-cols-lg-3 g-4">
            <c:forEach var="property" items="${favorites}">
                <div class="col">
                    <div class="card h-100 border-0 shadow-sm">
                        <c:set var="photos" value="${property.photoUrlArray}"/>
                        <c:if test="${photos.length > 0}">
                            <img src="${photos[0]}" class="card-img-top property-img"
                                 alt="${property.title}">
                        </c:if>
                        <div class="card-body">
                            <h6 class="card-title">
                                <a href="${pageContext.request.contextPath}/property/view?id=${property.id}"
                                   class="text-decoration-none text-dark">
                                    <c:out value="${property.title}"/>
                                </a>
                            </h6>
                            <p class="text-muted small">
                                <i class="bi bi-geo-alt me-1"></i><c:out value="${property.city}"/>
                            </p>
                            <div class="d-flex justify-content-between align-items-center">
                                <span class="fw-bold text-success">
                                    <fmt:formatNumber value="${property.price}" type="number" maxFractionDigits="0"/> Br
                                </span>
                                <form method="POST"
                                      action="${pageContext.request.contextPath}/favorites/remove">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="propertyId" value="${property.id}">
                                    <button type="submit" class="btn btn-sm btn-outline-danger"
                                            title="Удалить из избранного">
                                        <i class="bi bi-heart-fill"></i>
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="../layout/footer.jsp" %>
