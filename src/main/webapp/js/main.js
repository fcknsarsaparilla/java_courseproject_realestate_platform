/**
 * РиелторПро — Клиентский JavaScript
 * Vanilla JS, без внешних зависимостей (кроме Bootstrap)
 */

document.addEventListener('DOMContentLoaded', function () {

    // ===== Автоматическое скрытие алертов через 5 секунд =====
    const alerts = document.querySelectorAll('.alert.alert-success, .alert.alert-info');
    alerts.forEach(function (alert) {
        setTimeout(function () {
            const bsAlert = new bootstrap.Alert(alert);
            bsAlert.close();
        }, 5000);
    });

    // ===== Подтверждение удаления =====
    document.querySelectorAll('[data-confirm]').forEach(function (el) {
        el.addEventListener('click', function (e) {
            if (!confirm(el.dataset.confirm)) {
                e.preventDefault();
            }
        });
    });

    // ===== Валидация форм Bootstrap =====
    const forms = document.querySelectorAll('form[novalidate]');
    forms.forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });

    // ===== Предпросмотр аватара по URL =====
    const avatarInput = document.querySelector('input[name="avatarUrl"]');
    if (avatarInput) {
        const preview = document.getElementById('avatarPreview');
        if (preview) {
            avatarInput.addEventListener('input', function () {
                preview.src = this.value || '';
            });
        }
    }

    // ===== Форматирование числа в инпутах цены =====
    document.querySelectorAll('input[type="number"][name$="Price"], input[type="number"][name="price"]').forEach(function (input) {
        input.addEventListener('blur', function () {
            if (this.value && !isNaN(this.value)) {
                // Просто гарантируем, что значение корректное
                this.value = Math.max(0, parseFloat(this.value));
            }
        });
    });

    // ===== Datetime-local: ограничение по рабочим часам (10:00-18:30) =====
    const datetimeInput = document.querySelector('input[type="datetime-local"][name="datetime"]');
    if (datetimeInput) {
        datetimeInput.addEventListener('change', function () {
            const date = new Date(this.value);
            const hours = date.getHours();
            const minutes = date.getMinutes();
            const day = date.getDay(); // 0=Вс, 6=Сб

            if (day === 0 || day === 6) {
                alert('Просмотры проводятся только в рабочие дни (пн–пт)');
                this.value = '';
                return;
            }
            if (hours < 10 || hours >= 19 || (hours === 18 && minutes > 30)) {
                alert('Рабочее время: 10:00–19:00');
                this.value = '';
                return;
            }
            if (minutes !== 0 && minutes !== 30) {
                alert('Выберите время кратное 30 минутам (например: 10:00, 10:30, 11:00)');
                this.value = '';
            }
        });
    }
});
