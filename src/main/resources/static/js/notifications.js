document.querySelector('.app-notifications')?.addEventListener('click', event => {
    const button = event.target.closest('[data-dismiss-notification]');
    if (button) button.closest('.app-notification').remove();
});
