document.addEventListener('DOMContentLoaded', () => {
    const navToggle = document.querySelector('[data-nav-toggle]');
    const nav = document.querySelector('[data-nav]');
    navToggle?.addEventListener('click', () => {
        const open = nav.classList.toggle('open');
        navToggle.setAttribute('aria-expanded', String(open));
    });
    const accountToggle = document.querySelector('[data-account-toggle]');
    const accountMenu = document.querySelector('[data-account-menu]');
    accountToggle?.addEventListener('click', e => {
        e.stopPropagation();
        accountMenu.classList.toggle('open');
    });
    document.addEventListener('click', e => {
        if (accountMenu && !accountMenu.contains(e.target) && !accountToggle?.contains(e.target)) accountMenu.classList.remove('open');
    });
    document.querySelectorAll('form[data-confirm]').forEach(form => form.addEventListener('submit', e => {
        if (!window.confirm(form.dataset.confirm || 'Bạn có chắc chắn muốn thực hiện thao tác này?')) e.preventDefault();
    }));
});
