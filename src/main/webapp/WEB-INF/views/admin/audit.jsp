<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Журнал аудита"/>
<%@ include file="../layout/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="fw-bold mb-0"><i class="bi bi-journal-text me-2"></i>Журнал аудита</h1>
    <a href="${pageContext.request.contextPath}/admin" class="btn btn-outline-secondary btn-sm">← Дашборд</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="table-responsive">
        <table class="table table-sm table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th>Время</th>
                    <th>Пользователь</th>
                    <th>Действие</th>
                    <th>Сущность</th>
                    <th>ID</th>
                    <th>Было</th>
                    <th>Стало</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="log" items="${logs}">
                    <tr>
                        <td class="text-nowrap small">
                            <fmt:formatDate value="${log.timestamp}" pattern="dd.MM.yyyy HH:mm:ss"/>
                        </td>
                        <td class="small">
                            <c:choose>
                                <c:when test="${not empty log.user}"><c:out value="${log.user.email}"/></c:when>
                                <c:otherwise><span class="text-muted">—</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td><span class="badge bg-secondary"><c:out value="${log.action}"/></span></td>
                        <td class="small"><c:out value="${log.entityType}"/></td>
                        <td class="small">${log.entityId}</td>
                        <td class="small text-truncate" style="max-width:150px">
                            <c:out value="${log.oldValue}"/>
                        </td>
                        <td class="small text-truncate" style="max-width:150px">
                            <c:out value="${log.newValue}"/>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<!-- Пагинация -->
<c:if test="${totalCount > pageSize}">
    <nav class="mt-3">
        <ul class="pagination justify-content-center">
            <c:forEach begin="1" end="${(totalCount + pageSize - 1) / pageSize}" var="p">
                <li class="page-item ${p == page ? 'active' : ''}">
                    <a class="page-link" href="?page=${p}">${p}</a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</c:if>

<%@ include file="../layout/footer.jsp" %>
