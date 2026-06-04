<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Объявления — Admin"/>
<%@ include file="../layout/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="fw-bold mb-0"><i class="bi bi-house me-2"></i>Все объявления</h1>
    <a href="${pageContext.request.contextPath}/admin" class="btn btn-outline-secondary btn-sm">← Дашборд</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Заголовок</th>
                    <th>Продавец</th>
                    <th>Тип</th>
                    <th>Город</th>
                    <th>Цена</th>
                    <th>Статус</th>
                    <th>Действия</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="p" items="${properties}">
                    <tr>
                        <td>${p.id}</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/property/view?id=${p.id}">
                                <c:out value="${p.title}"/>
                            </a>
                        </td>
                        <td><c:out value="${p.seller.fullName}"/></td>
                        <td>${p.propertyType.displayName}</td>
                        <td><c:out value="${p.city}"/></td>
                        <td><fmt:formatNumber value="${p.price}" type="number" maxFractionDigits="0"/> Br</td>
                        <td>
                            <c:choose>
                                <c:when test="${p.sold}"><span class="badge bg-danger">Продано</span></c:when>
                                <c:when test="${p.active}"><span class="badge bg-success">Активно</span></c:when>
                                <c:otherwise><span class="badge bg-secondary">Неактивно</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td class="d-flex gap-1">
                            <c:if test="${p.active}">
                                <form method="POST" action="${pageContext.request.contextPath}/property/deactivate">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="id" value="${p.id}">
                                    <button class="btn btn-sm btn-outline-warning">Снять</button>
                                </form>
                            </c:if>
                            <form method="POST" action="${pageContext.request.contextPath}/property/delete"
                                  onsubmit="return confirm('Удалить навсегда?')">
                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                <input type="hidden" name="id" value="${p.id}">
                                <button class="btn btn-sm btn-danger">Удалить</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
