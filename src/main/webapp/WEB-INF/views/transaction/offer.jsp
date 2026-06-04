<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Предложение о покупке"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-6">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-5">
                <h2 class="mb-4 fw-bold">
                    <i class="bi bi-currency-exchange text-success me-2"></i>Предложение о покупке
                </h2>

                <c:if test="${not empty property}">
                    <div class="alert alert-secondary">
                        <strong><c:out value="${property.title}"/></strong><br>
                        <span class="text-muted">Запрашиваемая цена:
                            <fmt:formatNumber value="${property.price}" type="number" maxFractionDigits="0"/>
                            ${property.currency == 'USD' ? '$' : 'Br'}
                        </span>
                    </div>
                </c:if>

                <form method="POST" action="${pageContext.request.contextPath}/transaction/offer">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <input type="hidden" name="propertyId" value="${property.id}">

                    <div class="mb-3">
                        <label class="form-label fw-semibold">Ваша цена (Br) *</label>
                        <input type="number" class="form-control" name="offeredPrice"
                               required min="1" step="1"
                               placeholder="Введите предлагаемую сумму">
                    </div>
                    <div class="mb-4">
                        <label class="form-label fw-semibold">Комментарий</label>
                        <textarea class="form-control" name="message" rows="3"
                                  placeholder="Дополнительные условия, вопросы..."></textarea>
                    </div>
                    <div class="d-grid gap-2">
                        <button type="submit" class="btn btn-success py-2">
                            <i class="bi bi-send me-2"></i>Отправить предложение
                        </button>
                        <a href="javascript:history.back()" class="btn btn-outline-secondary">
                            Отмена
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
