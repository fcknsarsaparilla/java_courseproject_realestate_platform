<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Записаться на просмотр"/>
<%@ include file="../layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-6">
        <div class="card border-0 shadow-sm">
            <div class="card-body p-5">
                <h2 class="mb-4 fw-bold">
                    <i class="bi bi-calendar-check text-primary me-2"></i>Записаться на просмотр
                </h2>

                <div class="alert alert-info">
                    <i class="bi bi-info-circle me-2"></i>
                    Просмотры проводятся в рабочие дни (пн–пт) с 10:00 до 19:00, с интервалом 30 минут.
                </div>

                <form method="POST" action="${pageContext.request.contextPath}/viewing/request">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <input type="hidden" name="propertyId" value="${propertyId}">

                    <div class="mb-4">
                        <label class="form-label fw-semibold">Выберите дату и время *</label>
                        <input type="datetime-local" class="form-control" name="datetime"
                               required
                               min="${today}T10:00"
                               step="1800">
                        <div class="form-text">Только рабочие дни, 10:00–18:30</div>
                    </div>

                    <div class="d-grid gap-2">
                        <button type="submit" class="btn btn-primary py-2">
                            <i class="bi bi-calendar-plus me-2"></i>Отправить запрос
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

<script>
    // Установить минимальную дату (сегодня)
    const input = document.querySelector('input[type="datetime-local"]');
    const now = new Date();
    now.setMinutes(now.getMinutes() - now.getTimezoneOffset());
    input.min = now.toISOString().slice(0, 16);
</script>

<%@ include file="../layout/footer.jsp" %>
