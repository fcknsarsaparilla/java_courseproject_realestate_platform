<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Пользователи"/>
<%@ include file="../layout/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="fw-bold mb-0"><i class="bi bi-people me-2"></i>Пользователи</h1>
    <a href="${pageContext.request.contextPath}/admin" class="btn btn-outline-secondary btn-sm">← Дашборд</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>ФИО</th>
                    <th>Email</th>
                    <th>Роль</th>
                    <th>Телефон</th>
                    <th>Статус</th>
                    <th>Зарегистрирован</th>
                    <th>Действия</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="u" items="${users}">
                    <tr>
                        <td>${u.id}</td>
                        <td><c:out value="${u.fullName}"/></td>
                        <td><c:out value="${u.email}"/></td>
                        <td>
                            <span class="badge ${u.role == 'ADMIN' ? 'bg-danger' : u.role == 'SELLER' ? 'bg-warning text-dark' : 'bg-primary'}">
                                ${u.role}
                            </span>
                        </td>
                        <td><c:out value="${u.phone}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${u.blocked}">
                                    <span class="badge bg-danger">Заблокирован</span>
                                </c:when>
                                <c:when test="${not u.active}">
                                    <span class="badge bg-secondary">Деактивирован</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-success">Активен</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td><fmt:formatDate value="${u.createdAt}" pattern="dd.MM.yyyy"/></td>
                        <td>
                            <c:if test="${u.role != 'ADMIN'}">
                                <form method="POST"
                                      action="${pageContext.request.contextPath}/admin/users/${u.blocked ? 'unblock' : 'block'}"
                                      class="d-inline">
                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                    <input type="hidden" name="userId" value="${u.id}">
                                    <button class="btn btn-sm ${u.blocked ? 'btn-outline-success' : 'btn-outline-danger'}">
                                        ${u.blocked ? 'Разблокировать' : 'Заблокировать'}
                                    </button>
                                </form>
                            </c:if>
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
