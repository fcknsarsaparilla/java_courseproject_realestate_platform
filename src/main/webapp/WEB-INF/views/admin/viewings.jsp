<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Просмотры — Admin"/>
<%@ include file="../layout/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="fw-bold mb-0"><i class="bi bi-calendar3 me-2"></i>Все просмотры</h1>
    <a href="${pageContext.request.contextPath}/admin" class="btn btn-outline-secondary btn-sm">← Дашборд</a>
</div>

<div class="card border-0 shadow-sm">
    <div class="table-responsive">
        <table class="table table-hover mb-0">
            <thead class="table-light">
                <tr>
                    <th>ID</th>
                    <th>Объявление</th>
                    <th>Покупатель</th>
                    <th>Дата/Время</th>
                    <th>Статус</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="vr" items="${viewings}">
                    <tr>
                        <td>${vr.id}</td>
                        <td><c:out value="${vr.property.title}"/></td>
                        <td><c:out value="${vr.buyer.fullName}"/></td>
                        <td><fmt:formatDate value="${vr.preferredDatetime}" pattern="dd.MM.yyyy HH:mm"/></td>
                        <td>
                            <span class="badge ${vr.status == 'REQUESTED' ? 'bg-warning text-dark' :
                                vr.status == 'CONFIRMED' ? 'bg-success' :
                                vr.status == 'COMPLETED' ? 'bg-primary' : 'bg-secondary'}">
                                ${vr.status}
                            </span>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
