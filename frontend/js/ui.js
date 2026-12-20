/* ============================================================================
 * CampusCare — Shared UI Utilities
 * File: frontend/js/ui.js
 * ============================================================================ */

(function () {
  const UI = {};

  UI.escapeHtml = function (v) {
    if (v === null || v === undefined) return '';
    return String(v)
      .replace(/&/g, '&amp;').replace(/</g, '&lt;')
      .replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&#39;');
  };

  UI.refreshIcons = function () {
    if (window.lucide?.createIcons) window.lucide.createIcons();
  };

  UI.initials = function (name) {
    const parts = String(name || 'U').trim().split(/\s+/);
    return (parts[0]?.[0] || '') + (parts[1]?.[0] || parts[0]?.[1] || '');
  };

  UI.toast = function (message, type = 'info', title = '') {
    let stack = document.getElementById('ccToastStack');
    if (!stack) {
      stack = document.createElement('div');
      stack.id = 'ccToastStack';
      stack.className = 'cc-toast-stack';
      document.body.appendChild(stack);
    }
    const icons = { success: 'check-circle-2', danger: 'alert-circle', warning: 'alert-triangle', info: 'info' };
    const el = document.createElement('div');
    el.className = `cc-toast ${type}`;
    el.innerHTML = `
      <i data-lucide="${icons[type] || 'info'}" style="margin-top:2px;"></i>
      <div class="flex-grow-1 small">
        ${title ? `<div class="fw-semibold mb-1">${UI.escapeHtml(title)}</div>` : ''}
        <div class="text-secondary">${UI.escapeHtml(message)}</div>
      </div>
      <button type="button" class="btn-close" aria-label="Close" style="font-size:0.65rem;"></button>
    `;
    el.querySelector('.btn-close').addEventListener('click', () => el.remove());
    stack.appendChild(el);
    UI.refreshIcons();
    setTimeout(() => { if (el.isConnected) el.remove(); }, 4500);
  };

  UI.setLoading = function (show, label = 'Loading...') {
    let el = document.getElementById('ccLoadingOverlay');
    if (!el) {
      el = document.createElement('div');
      el.id = 'ccLoadingOverlay';
      el.className = 'cc-loading-overlay';
      el.innerHTML = `<div class="spinner-border" style="color:var(--cc-teal);"></div><div class="small fw-semibold text-secondary" id="ccLoadTxt"></div>`;
      document.body.appendChild(el);
    }
    el.querySelector('#ccLoadTxt').textContent = label;
    el.classList.toggle('show', Boolean(show));
  };

  UI.statusBadge = function (status) {
    const s = String(status || 'SUBMITTED').toUpperCase();
    const label = s.replace(/_/g, ' ').replace(/\b\w/g, (c) => c.toUpperCase());
    return `<span class="cc-badge badge-${s.toLowerCase()}">${UI.escapeHtml(label)}</span>`;
  };

  UI.priorityBadge = function (priority) {
    const p = String(priority || 'MEDIUM').toUpperCase();
    const label = p.charAt(0) + p.slice(1).toLowerCase();
    return `<span class="cc-badge prio-${p.toLowerCase()}">${UI.escapeHtml(label)}</span>`;
  };

  UI.formatDate = function (iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '—';
    return d.toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
  };

  UI.formatDateTime = function (iso) {
    if (!iso) return '—';
    const d = new Date(iso);
    if (Number.isNaN(d.getTime())) return '—';
    return d.toLocaleString('en-IN', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  };

  UI.isValidCollegeEmail = function (email) {
    const domain = (window.CAMPUSCARE_CONFIG?.ALLOWED_EMAIL_DOMAIN || 'campuscare.edu').toLowerCase();
    const cleaned = String(email || '').trim().toLowerCase();
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(cleaned) && cleaned.endsWith('@' + domain);
  };

  UI.bindPasswordToggle = function (btnId, inputId) {
    const btn = document.getElementById(btnId);
    const input = document.getElementById(inputId);
    if (!btn || !input) return;
    btn.addEventListener('click', () => {
      const show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.innerHTML = `<i data-lucide="${show ? 'eye-off' : 'eye'}"></i>`;
      UI.refreshIcons();
    });
  };

  UI.confirmDialog = function ({ title = 'Confirm Action', message = 'Are you sure?', confirmText = 'Confirm' } = {}) {
    return new Promise((resolve) => {
      let el = document.getElementById('ccConfirmModal');
      if (!el) {
        el = document.createElement('div');
        el.id = 'ccConfirmModal';
        el.className = 'modal fade';
        el.tabIndex = -1;
        el.innerHTML = `
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content border-0 shadow-lg" style="border-radius:16px;">
              <div class="modal-header border-0 pb-0">
                <h5 class="modal-title fw-bold" id="ccCfTitle"></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div class="modal-body text-secondary small" id="ccCfMsg"></div>
              <div class="modal-footer border-0 pt-0">
                <button type="button" class="btn-cc-secondary" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn-cc-primary" id="ccCfOk"></button>
              </div>
            </div>
          </div>`;
        document.body.appendChild(el);
      }
      el.querySelector('#ccCfTitle').textContent = title;
      el.querySelector('#ccCfMsg').textContent = message;
      el.querySelector('#ccCfOk').textContent = confirmText;
      const modal = bootstrap.Modal.getOrCreateInstance(el);
      let done = false;
      const okBtn = el.querySelector('#ccCfOk');
      const onOk = () => { done = true; modal.hide(); resolve(true); };
      const onHide = () => {
        okBtn.removeEventListener('click', onOk);
        el.removeEventListener('hidden.bs.modal', onHide);
        if (!done) resolve(false);
      };
      okBtn.addEventListener('click', onOk);
      el.addEventListener('hidden.bs.modal', onHide);
      modal.show();
    });
  };

  window.CCUI = UI;
  document.addEventListener('DOMContentLoaded', () => UI.refreshIcons());
})();
