document.querySelectorAll('.app-notification[data-autoclose-ms]').forEach(notification => {
    const duration = Number(notification.dataset.autocloseMs);
    if (!Number.isFinite(duration) || duration <= 0) return;
    window.setTimeout(() => {
        if (!notification.isConnected) return;
        notification.classList.add('app-notification--leaving');
        window.setTimeout(() => notification.remove(), 220);
    }, duration);
});

document.querySelector('.app-notifications')?.addEventListener('click', event => {
    const button = event.target.closest('[data-dismiss-notification]');
    if (!button) return;
    const notification = button.closest('.app-notification');
    if (notification) {
        notification.classList.add('app-notification--leaving');
        window.setTimeout(() => notification.remove(), 220);
    }
});
