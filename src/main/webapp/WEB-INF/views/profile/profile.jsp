<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="pageTitle" value="Мой профиль"/>
<%@ include file="../layout/header.jsp" %>

<div class="row g-4">
    <!-- Левая панель: данные профиля -->
    <div class="col-lg-4">
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body text-center p-4">
                <c:choose>
                    <c:when test="${not empty user.avatarUrl}">
                        <img src="${user.avatarUrl}" class="rounded-circle mb-3"
                             width="100" height="100" style="object-fit:cover"
                             onerror="this.src='${pageContext.request.contextPath}/images/default-avatar.svg'">
                    </c:when>
                    <c:otherwise>
                        <div class="bg-primary rounded-circle d-inline-flex align-items-center justify-content-center mb-3"
                             style="width:100px;height:100px;">
                            <i class="bi bi-person-fill text-white fs-1"></i>
                        </div>
                    </c:otherwise>
                </c:choose>
                <h4 class="fw-bold"><c:out value="${user.fullName}"/></h4>
                <span class="badge ${user.role == 'ADMIN' ? 'bg-danger' : user.role == 'SELLER' ? 'bg-warning text-dark' : 'bg-primary'}">
                    ${user.role == 'ADMIN' ? 'Администратор' : user.role == 'SELLER' ? 'Продавец' : 'Покупатель'}
                </span>
                <p class="text-muted mt-2 mb-0 small">
                    <i class="bi bi-envelope me-1"></i><c:out value="${user.email}"/>
                </p>
                <c:if test="${not empty user.phone}">
                    <p class="text-muted mb-0 small">
                        <i class="bi bi-telephone me-1"></i><c:out value="${user.phone}"/>
                    </p>
                </c:if>
            </div>
        </div>

        <!-- Редактирование профиля -->
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body p-4">
                <h6 class="fw-bold mb-3"><i class="bi bi-pencil me-2"></i>Редактировать профиль</h6>
                <form method="POST" action="${pageContext.request.contextPath}/profile/update">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <div class="mb-2">
                        <input type="text" class="form-control form-control-sm" name="fullName"
                               value="${user.fullName}" placeholder="ФИО">
                    </div>
                    <div class="mb-2">
                        <input type="tel" class="form-control form-control-sm" name="phone"
                               value="${user.phone}" placeholder="Телефон">
                    </div>
                    <div class="mb-3">
                        <input type="url" class="form-control form-control-sm" name="avatarUrl"
                               value="${user.avatarUrl}" placeholder="URL аватара">
                    </div>
                    <button type="submit" class="btn btn-primary btn-sm w-100">Сохранить</button>
                </form>
            </div>
        </div>

        <!-- Изменение пароля -->
        <div class="card border-0 shadow-sm mb-3">
            <div class="card-body p-4">
                <h6 class="fw-bold mb-3"><i class="bi bi-key me-2"></i>Изменить пароль</h6>
                <form method="POST" action="${pageContext.request.contextPath}/profile/password">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <div class="mb-2">
                        <input type="password" class="form-control form-control-sm"
                               name="oldPassword" placeholder="Текущий пароль" required>
                    </div>
                    <div class="mb-3">
                        <input type="password" class="form-control form-control-sm"
                               name="newPassword" placeholder="Новый пароль" minlength="6" required>
                    </div>
                    <button type="submit" class="btn btn-outline-primary btn-sm w-100">
                        Изменить пароль
                    </button>
                </form>
            </div>
        </div>

        <!-- Деактивация аккаунта -->
        <div class="card border-0 shadow-sm border-danger">
            <div class="card-body p-3">
                <form method="POST" action="${pageContext.request.contextPath}/profile/deactivate"
                      onsubmit="return confirm('Деактивировать аккаунт? Это действие необратимо.')">
                    <input type="hidden" name="_csrf" value="${csrfToken}">
                    <button type="submit" class="btn btn-outline-danger btn-sm w-100">
                        <i class="bi bi-person-x me-2"></i>Деактивировать аккаунт
                    </button>
                </form>
            </div>
        </div>
    </div>

    <!-- Правая панель: объявления, сделки, просмотры -->
    <div class="col-lg-8">
        <ul class="nav nav-tabs mb-4" id="profileTabs">
            <c:if test="${user.role == 'SELLER' or user.role == 'ADMIN'}">
                <li class="nav-item">
                    <a class="nav-link active" data-bs-toggle="tab" href="#myProperties">
                        Мои объявления (${myProperties.size()})
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" data-bs-toggle="tab" href="#incomingOffers">
                        Входящие предложения (${incomingOffers.size()})
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" data-bs-toggle="tab" href="#incomingViewings">
                        Запросы на просмотр (${incomingViewings.size()})
                    </a>
                </li>
            </c:if>
            <c:if test="${user.role == 'BUYER' or user.role == 'ADMIN'}">
                <li class="nav-item">
                    <a class="nav-link ${user.role == 'BUYER' ? 'active' : ''}" data-bs-toggle="tab" href="#myTransactions">
                        Мои сделки (${myTransactions.size()})
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" data-bs-toggle="tab" href="#myViewings">
                        Мои просмотры (${myViewings.size()})
                    </a>
                </li>
            </c:if>
        </ul>

        <div class="tab-content">
            <!-- Мои объявления (SELLER) -->
            <c:if test="${user.role == 'SELLER' or user.role == 'ADMIN'}">
                <div class="tab-pane fade show active" id="myProperties">
                    <c:choose>
                        <c:when test="${empty myProperties}">
                            <div class="text-center py-4 text-muted">
                                <i class="bi bi-house-slash fs-2"></i>
                                <p>У вас ещё нет объявлений</p>
                                <a href="${pageContext.request.contextPath}/property/create"
                                   class="btn btn-primary btn-sm">Разместить первое</a>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group">
                                <c:forEach var="p" items="${myProperties}">
                                    <div class="list-group-item list-group-item-action d-flex justify-content-between align-items-center">
                                        <div>
                                            <a href="${pageContext.request.contextPath}/property/view?id=${p.id}"
                                               class="fw-semibold text-decoration-none">
                                                <c:out value="${p.title}"/>
                                            </a>
                                            <div class="text-muted small">
                                                <c:out value="${p.city}"/> &bull;
                                                <fmt:formatNumber value="${p.price}" type="number" maxFractionDigits="0"/> Br
                                            </div>
                                        </div>
                                        <div class="d-flex align-items-center gap-2">
                                            <span class="badge ${p.sold ? 'bg-danger' : p.active ? 'bg-success' : 'bg-secondary'}">
                                                ${p.sold ? 'Продано' : p.active ? 'Активно' : 'Неактивно'}
                                            </span>
                                            <a href="${pageContext.request.contextPath}/property/edit?id=${p.id}"
                                               class="btn btn-outline-primary btn-sm">
                                                <i class="bi bi-pencil"></i>
                                            </a>
                                        </div>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Входящие предложения (SELLER) -->
                <div class="tab-pane fade" id="incomingOffers">
                    <c:choose>
                        <c:when test="${empty incomingOffers}">
                            <div class="text-center py-4 text-muted">Нет входящих предложений</div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group">
                                <c:forEach var="tx" items="${incomingOffers}">
                                    <div class="list-group-item">
                                        <div class="d-flex justify-content-between">
                                            <strong><c:out value="${tx.property.title}"/></strong>
                                            <span class="badge ${tx.status == 'PENDING' ? 'bg-warning text-dark' : tx.status == 'ACCEPTED' ? 'bg-success' : 'bg-secondary'}">
                                                ${tx.status == 'PENDING' ? 'Ожидает' : tx.status == 'ACCEPTED' ? 'Принято' : tx.status == 'REJECTED' ? 'Отклонено' : 'Отменено'}
                                            </span>
                                        </div>
                                        <div class="text-muted small">
                                            От: <c:out value="${tx.buyer.fullName}"/> &bull;
                                            Цена: <fmt:formatNumber value="${tx.offeredPrice}" type="number" maxFractionDigits="0"/> Br
                                        </div>
                                        <c:if test="${not empty tx.message}">
                                            <div class="small mt-1"><c:out value="${tx.message}"/></div>
                                        </c:if>
                                        <c:if test="${tx.status == 'PENDING'}">
                                            <div class="mt-2 d-flex gap-2">
                                                <form method="POST" action="${pageContext.request.contextPath}/transaction/accept">
                                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${tx.id}">
                                                    <button class="btn btn-success btn-sm">Принять</button>
                                                </form>
                                                <form method="POST" action="${pageContext.request.contextPath}/transaction/reject">
                                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${tx.id}">
                                                    <button class="btn btn-outline-danger btn-sm">Отклонить</button>
                                                </form>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Запросы на просмотр (SELLER) -->
                <div class="tab-pane fade" id="incomingViewings">
                    <c:choose>
                        <c:when test="${empty incomingViewings}">
                            <div class="text-center py-4 text-muted">Нет запросов на просмотр</div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group">
                                <c:forEach var="vr" items="${incomingViewings}">
                                    <div class="list-group-item">
                                        <div class="d-flex justify-content-between">
                                            <strong><c:out value="${vr.property.title}"/></strong>
                                            <span class="badge ${vr.status == 'REQUESTED' ? 'bg-warning text-dark' :
                                                vr.status == 'CONFIRMED' ? 'bg-success' : 'bg-secondary'}">
                                                ${vr.status}
                                            </span>
                                        </div>
                                        <div class="text-muted small">
                                            Покупатель: <c:out value="${vr.buyer.fullName}"/> &bull;
                                            <fmt:formatDate value="${vr.preferredDatetime}" pattern="dd.MM.yyyy HH:mm"/>
                                        </div>
                                        <c:if test="${vr.status == 'REQUESTED'}">
                                            <div class="mt-2 d-flex gap-2">
                                                <form method="POST" action="${pageContext.request.contextPath}/viewing/confirm">
                                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${vr.id}">
                                                    <button class="btn btn-success btn-sm">Подтвердить</button>
                                                </form>
                                                <form method="POST" action="${pageContext.request.contextPath}/viewing/reject">
                                                    <input type="hidden" name="_csrf" value="${csrfToken}">
                                                    <input type="hidden" name="id" value="${vr.id}">
                                                    <button class="btn btn-outline-danger btn-sm">Отклонить</button>
                                                </form>
                                            </div>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>

            <!-- Мои сделки (BUYER) -->
            <c:if test="${user.role == 'BUYER' or user.role == 'ADMIN'}">
                <div class="tab-pane fade ${user.role == 'BUYER' ? 'show active' : ''}" id="myTransactions">
                    <c:choose>
                        <c:when test="${empty myTransactions}">
                            <div class="text-center py-4 text-muted">У вас нет активных предложений</div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group">
                                <c:forEach var="tx" items="${myTransactions}">
                                    <div class="list-group-item">
                                        <div class="d-flex justify-content-between">
                                            <a href="${pageContext.request.contextPath}/property/view?id=${tx.property.id}"
                                               class="fw-semibold text-decoration-none">
                                                <c:out value="${tx.property.title}"/>
                                            </a>
                                            <span class="badge ${tx.status == 'PENDING' ? 'bg-warning text-dark' :
                                                tx.status == 'ACCEPTED' ? 'bg-success' : 'bg-secondary'}">
                                                ${tx.status}
                                            </span>
                                        </div>
                                        <div class="text-muted small">
                                            Ваша цена: <fmt:formatNumber value="${tx.offeredPrice}" type="number" maxFractionDigits="0"/> Br
                                        </div>
                                        <c:if test="${tx.status == 'PENDING'}">
                                            <form method="POST" action="${pageContext.request.contextPath}/transaction/cancel" class="mt-2">
                                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                                <input type="hidden" name="id" value="${tx.id}">
                                                <button class="btn btn-outline-secondary btn-sm">Отменить предложение</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>

                <!-- Мои просмотры (BUYER) -->
                <div class="tab-pane fade" id="myViewings">
                    <c:choose>
                        <c:when test="${empty myViewings}">
                            <div class="text-center py-4 text-muted">Нет запланированных просмотров</div>
                        </c:when>
                        <c:otherwise>
                            <div class="list-group">
                                <c:forEach var="vr" items="${myViewings}">
                                    <div class="list-group-item">
                                        <div class="d-flex justify-content-between">
                                            <a href="${pageContext.request.contextPath}/property/view?id=${vr.property.id}"
                                               class="fw-semibold text-decoration-none">
                                                <c:out value="${vr.property.title}"/>
                                            </a>
                                            <span class="badge ${vr.status == 'REQUESTED' ? 'bg-warning text-dark' :
                                                vr.status == 'CONFIRMED' ? 'bg-success' : 'bg-secondary'}">
                                                ${vr.status}
                                            </span>
                                        </div>
                                        <div class="text-muted small">
                                            <fmt:formatDate value="${vr.preferredDatetime}" pattern="dd.MM.yyyy HH:mm"/>
                                        </div>
                                        <c:if test="${vr.status == 'REQUESTED' or vr.status == 'CONFIRMED'}">
                                            <form method="POST" action="${pageContext.request.contextPath}/viewing/cancel" class="mt-2">
                                                <input type="hidden" name="_csrf" value="${csrfToken}">
                                                <input type="hidden" name="id" value="${vr.id}">
                                                <button class="btn btn-outline-secondary btn-sm">Отменить просмотр</button>
                                            </form>
                                        </c:if>
                                    </div>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
            </c:if>
        </div>
    </div>
</div>

<%@ include file="../layout/footer.jsp" %>
