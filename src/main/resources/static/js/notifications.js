function dismissNotification(notification) {
    if (!notification?.isConnected || notification.dataset.closing === 'true') return;
    notification.dataset.closing = 'true';
    notification.classList.add('app-notification--leaving');
    const container = notification.parentElement;
    window.setTimeout(() => {
        notification.remove();
        if (container?.classList.contains('app-notifications') && !container.querySelector('.app-notification'))
            container.remove();
    }, 220);
}

document.querySelectorAll('.app-notification[data-autoclose-ms]').forEach(notification => {
    const duration = Number(notification.dataset.autocloseMs);
    if (!Number.isFinite(duration) || duration <= 0) return;
    window.setTimeout(() => {
        dismissNotification(notification);
    }, duration);
});

document.querySelector('.app-notifications')?.addEventListener('click', event => {
    const button = event.target.closest('[data-dismiss-notification]');
    if (!button) return;
    const notification = button.closest('.app-notification');
    dismissNotification(notification);
});
