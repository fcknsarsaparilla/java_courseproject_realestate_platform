<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Сделки — Admin"/>
<%@ include file="../layout/header.jsp" %>

<div class="d-flex justify-content-between align-items-center mb-4">
    <h1 class="fw-bold mb-0"><i class="bi bi-currency-exchange me-2"></i>Все сделки</h1>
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
                    <th>Цена предложения</th>
                    <th>Статус</th>
                    <th>Дата</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="tx" items="${transactions}">
                    <tr>
                        <td>${tx.id}</td>
                        <td>
                            <a href="${pageContext.request.contextPath}/property/view?id=${tx.property.id}">
                                <c:out value="${tx.property.title}"/>
                            </a>
                        </td>
                        <td><c:out value="${tx.buyer.fullName}"/></td>
                        <td><fmt:formatNumber value="${tx.offeredPrice}" type="number" maxFractionDigits="0"/> Br</td>
                        <td>
                            <span class="badge ${tx.status == 'PENDING' ? 'bg-warning text-dark' :
                                tx.status == 'ACCEPTED' ? 'bg-success' :
                                tx.status == 'REJECTED' ? 'bg-danger' : 'bg-secondary'}">
                                ${tx.status}
                            </span>
                        </td>
                        <td><fmt:formatDate value="${tx.createdAt}" pattern="dd.MM.yyyy HH:mm"/></td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
