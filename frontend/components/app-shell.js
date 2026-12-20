/* ============================================================================
 * CampusCare — Reusable Collapsible App Shell (Sidebar + Topbar + Global Search)
 * File: frontend/components/app-shell.js
 * ============================================================================ */

(function () {
  function navConfig(role) {
    if (role === 'ROLE_ADMIN') {
      return [
        { section: 'Administration', items: [
          { id: 'dashboard', label: 'Dashboard', href: 'dashboard.html', icon: 'layout-dashboard' },
          { id: 'complaints', label: 'Complaint Management', href: 'complaints.html', icon: 'inbox' },
          { id: 'users', label: 'User Management', href: 'users.html', icon: 'users' },
          { id: 'departments', label: 'Departments & Categories', href: 'departments.html', icon: 'building-2' },
          { id: 'content', label: 'Campus Management', href: 'campus-content.html', icon: 'megaphone' },
          { id: 'reports', label: 'Analytics & Reports', href: 'reports.html', icon: 'bar-chart-3' },
          { id: 'audit', label: 'Audit Logs', href: 'audit-logs.html', icon: 'scroll-text' },
          { id: 'settings', label: 'System Settings', href: 'settings.html', icon: 'sliders-horizontal' }
        ]},
        { section: 'Campus', items: [
          { id: 'activity', label: 'Activity', href: '../student/portal.html?view=activity', icon: 'activity' },
          { id: 'messages', label: 'Messages', href: '../student/portal.html?view=messages', icon: 'message-square' },
          { id: 'notifications', label: 'Notifications', href: '../student/portal.html?view=notifications', icon: 'bell' },
          { id: 'directory', label: 'Directory', href: '../student/portal.html?view=directory', icon: 'contact-2' },
          { id: 'profile', label: 'Profile', href: '../student/portal.html?view=profile', icon: 'user-circle' }
        ]}
      ];
    }

    if (role === 'ROLE_TEACHER') {
      return [
        { section: 'Faculty Workspace', items: [
          { id: 'dashboard', label: 'Dashboard', href: 'dashboard.html', icon: 'layout-dashboard' },
          { id: 'assigned', label: 'Assigned Complaints', href: 'complaints.html?scope=assigned', icon: 'clipboard-list' },
          { id: 'dept', label: 'Department Complaints', href: 'complaints.html?scope=department', icon: 'building' },
          { id: 'requests', label: 'Student Requests', href: 'complaints.html?scope=requests', icon: 'help-circle' },
          { id: 'history', label: 'Resolution History', href: 'complaints.html?scope=history', icon: 'history' }
        ]},
        { section: 'Campus', items: [
          { id: 'activity', label: 'Activity', href: 'portal.html?view=activity', icon: 'activity' },
          { id: 'tasks', label: 'Tasks', href: 'portal.html?view=tasks', icon: 'check-square' },
          { id: 'announcements', label: 'Announcements', href: 'portal.html?view=announcements', icon: 'megaphone' },
          { id: 'resources', label: 'Resources', href: 'portal.html?view=resources', icon: 'folder-open' },
          { id: 'calendar', label: 'Events & Calendar', href: 'portal.html?view=calendar', icon: 'calendar' },
          { id: 'directory', label: 'Directory', href: 'portal.html?view=directory', icon: 'contact-2' },
          { id: 'messages', label: 'Messages', href: 'portal.html?view=messages', icon: 'message-square' },
          { id: 'notifications', label: 'Notifications', href: 'portal.html?view=notifications', icon: 'bell' },
          { id: 'support', label: 'Help & Support', href: 'portal.html?view=support', icon: 'life-buoy' },
          { id: 'profile', label: 'Profile', href: 'portal.html?view=profile', icon: 'user-circle' },
          { id: 'settings', label: 'Settings', href: 'portal.html?view=settings', icon: 'settings' }
        ]}
      ];
    }

    return [
      { section: 'Main', items: [
        { id: 'dashboard', label: 'Dashboard', href: 'dashboard.html', icon: 'layout-dashboard' },
        { id: 'activity', label: 'Activity', href: 'portal.html?view=activity', icon: 'activity' },
        { id: 'academics', label: 'My Academics', href: 'portal.html?view=academics', icon: 'book-open' },
        { id: 'tasks', label: 'Tasks', href: 'portal.html?view=tasks', icon: 'check-square' },
        { id: 'announcements', label: 'Announcements', href: 'portal.html?view=announcements', icon: 'megaphone' },
        { id: 'resources', label: 'Resources', href: 'portal.html?view=resources', icon: 'folder-open' },
        { id: 'discover', label: 'Discover', href: 'portal.html?view=discover', icon: 'compass' },
        { id: 'calendar', label: 'Events & Calendar', href: 'portal.html?view=calendar', icon: 'calendar' },
        { id: 'directory', label: 'Directory', href: 'portal.html?view=directory', icon: 'contact-2' }
      ]},
      { section: 'Grievances', items: [
        { id: 'submit-complaint', label: 'Submit Complaint', href: 'submit-complaint.html', icon: 'file-plus-2' },
        { id: 'my-complaints', label: 'My Complaints', href: 'complaints.html', icon: 'folder-kanban' },
        { id: 'complaint-history', label: 'Complaint History', href: 'complaints.html?tab=history', icon: 'history' },
        { id: 'feedback', label: 'Feedback', href: 'complaints.html?tab=feedback', icon: 'star' }
      ]},
      { section: 'Account', items: [
        { id: 'messages', label: 'Messages', href: 'portal.html?view=messages', icon: 'message-square' },
        { id: 'notifications', label: 'Notifications', href: 'portal.html?view=notifications', icon: 'bell' },
        { id: 'support', label: 'Help & Support', href: 'portal.html?view=support', icon: 'life-buoy' },
        { id: 'profile', label: 'Profile', href: 'portal.html?view=profile', icon: 'user-circle' },
        { id: 'settings', label: 'Settings', href: 'portal.html?view=settings', icon: 'settings' }
      ]}
    ];
  }

  function roleLabel(role) {
    if (role === 'ROLE_ADMIN') return 'Admin Portal';
    if (role === 'ROLE_TEACHER') return 'Faculty Portal';
    return 'Student Portal';
  }

  window.CCShell = {
    async mount({ active = 'dashboard', title = 'Dashboard', allowedRoles = [] } = {}) {
      const user = CCAPI.requireAuth(allowedRoles);
      if (!user) return null;

      const root = document.getElementById('ccAppRoot');
      if (!root) return user;

      const innerContent = root.innerHTML;
      const sections = navConfig(user.role);
      const initials = CCUI.initials(user.fullName);
      const portalBase = user.role === 'ROLE_ADMIN' ? '../student/portal.html' : 'portal.html';

      root.innerHTML = `
        <div class="cc-sidebar-backdrop" id="ccSidebarBackdrop"></div>
        <div class="cc-app">
          <aside class="cc-sidebar" id="ccSidebar">
            <a href="dashboard.html" class="cc-sidebar-brand">
              <img src="../assets/logo.svg" alt="CampusCare" width="34" height="34" />
              <div class="brand-text">
                <div style="line-height:1.1;">CampusCare</div>
                <span class="cc-role-chip">${CCUI.escapeHtml(roleLabel(user.role))}</span>
              </div>
            </a>

            <nav class="cc-sidebar-nav" id="ccSidebarNav">
              ${sections.map(s => `
                <div class="cc-nav-section">${CCUI.escapeHtml(s.section)}</div>
                ${s.items.map(it => `
                  <a href="${it.href}" class="cc-nav-link ${it.id === active ? 'active' : ''}" title="${CCUI.escapeHtml(it.label)}">
                    <i data-lucide="${it.icon}"></i>
                    <span class="nav-label">${CCUI.escapeHtml(it.label)}</span>
                  </a>
                `).join('')}
              `).join('')}

              <div class="cc-nav-section d-flex align-items-center justify-content-between">
                <span>Shortcuts</span>
                <button type="button" id="ccAddShortcutBtn" class="shortcut-add-btn btn btn-sm p-0 border-0 text-white-50" title="Customize shortcuts">
                  <i data-lucide="plus" style="width:14px;height:14px;"></i>
                </button>
              </div>
              <div id="ccShortcutsList"></div>
            </nav>

            <div class="cc-sidebar-footer">
              <a href="#" id="ccLogoutBtn" class="cc-nav-link is-logout mb-0" title="Logout">
                <i data-lucide="log-out"></i>
                <span class="nav-label">Logout</span>
              </a>
            </div>
          </aside>

          <div class="cc-main">
            <header class="cc-topbar">
              <div class="d-flex align-items-center gap-2 flex-grow-1" style="min-width:0;">
                <button class="cc-icon-btn" id="ccSidebarToggle" type="button" title="Toggle sidebar">
                  <i data-lucide="panel-left"></i>
                </button>
                <div class="cc-search-box d-none d-md-block">
                  <i data-lucide="search"></i>
                  <input type="search" id="ccGlobalSearchInput" placeholder="Search complaints, notices, directory, resources..." />
                </div>
                <span class="fw-bold d-md-none text-truncate">${CCUI.escapeHtml(title)}</span>
              </div>

              <div class="d-flex align-items-center gap-2">
                <a href="${portalBase}?view=notifications" class="cc-icon-btn" title="Notifications">
                  <i data-lucide="bell"></i>
                  <span class="cc-dot-badge d-none" id="ccNotifBadge">0</span>
                </a>
                <a href="${portalBase}?view=messages" class="cc-icon-btn" title="Messages">
                  <i data-lucide="message-square"></i>
                  <span class="cc-dot-badge d-none" id="ccMsgBadge">0</span>
                </a>
                <div class="dropdown">
                  <button class="btn d-flex align-items-center gap-2 border-0 bg-transparent p-1" data-bs-toggle="dropdown" type="button">
                    <div class="cc-avatar">${CCUI.escapeHtml(initials)}</div>
                    <div class="d-none d-lg-block text-start" style="line-height:1.15;">
                      <div class="small fw-semibold text-dark">${CCUI.escapeHtml(user.fullName)}</div>
                      <div class="text-muted" style="font-size:0.71rem;">${CCUI.escapeHtml(user.departmentName || user.role.replace('ROLE_', ''))}</div>
                    </div>
                  </button>
                  <ul class="dropdown-menu dropdown-menu-end shadow border-0" style="border-radius:12px;">
                    <li><a class="dropdown-item small" href="${portalBase}?view=profile"><i data-lucide="user" style="width:14px;height:14px;" class="me-2"></i>My Profile</a></li>
                    <li><a class="dropdown-item small" href="${portalBase}?view=settings"><i data-lucide="settings" style="width:14px;height:14px;" class="me-2"></i>Settings</a></li>
                    <li><hr class="dropdown-divider" /></li>
                    <li><a class="dropdown-item small text-danger" href="#" id="ccDropdownLogout"><i data-lucide="log-out" style="width:14px;height:14px;" class="me-2"></i>Logout</a></li>
                  </ul>
                </div>
              </div>
            </header>

            <main class="cc-content" id="ccMainContent">${innerContent}</main>
          </div>
        </div>

        <!-- Global Search Modal -->
        <div class="modal fade" id="ccSearchModal" tabindex="-1">
          <div class="modal-dialog modal-lg modal-dialog-scrollable">
            <div class="modal-content border-0 shadow-lg" style="border-radius:16px;">
              <div class="modal-header">
                <h6 class="modal-title fw-bold mb-0">Search Results</h6>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div class="modal-body" id="ccSearchResults"></div>
            </div>
          </div>
        </div>

        <!-- Shortcut Editor Modal -->
        <div class="modal fade" id="ccShortcutModal" tabindex="-1">
          <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content border-0 shadow-lg" style="border-radius:16px;">
              <div class="modal-header">
                <h6 class="modal-title fw-bold mb-0">Customize Sidebar Shortcuts</h6>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
              </div>
              <div class="modal-body">
                <div id="ccShortcutEditRows" class="mb-3"></div>
                <div class="row g-2">
                  <div class="col-5"><input type="text" id="scLabel" class="form-control cc-input" placeholder="Shortcut label" /></div>
                  <div class="col-5"><input type="text" id="scHref" class="form-control cc-input" placeholder="e.g. complaints.html" /></div>
                  <div class="col-2"><button type="button" id="scAddBtn" class="btn-cc-primary w-100 h-100">Add</button></div>
                </div>
              </div>
              <div class="modal-footer border-0 pt-0">
                <button type="button" class="btn-cc-secondary" data-bs-dismiss="modal">Close</button>
              </div>
            </div>
          </div>
        </div>
      `;

      // Sidebar collapse (desktop) / drawer (mobile)
      const sidebar = document.getElementById('ccSidebar');
      const backdrop = document.getElementById('ccSidebarBackdrop');
      document.getElementById('ccSidebarToggle').addEventListener('click', () => {
        if (window.innerWidth < 992) {
          sidebar.classList.toggle('open');
          backdrop.classList.toggle('show');
        } else {
          document.body.classList.toggle('sidebar-collapsed');
          localStorage.setItem('cc_sidebar_mini', document.body.classList.contains('sidebar-collapsed') ? '1' : '0');
        }
      });
      if (window.innerWidth >= 992 && localStorage.getItem('cc_sidebar_mini') === '1') {
        document.body.classList.add('sidebar-collapsed');
      }
      backdrop.addEventListener('click', () => {
        sidebar.classList.remove('open');
        backdrop.classList.remove('show');
      });

      // Logout
      const doLogout = (e) => {
        e.preventDefault();
        CCAPI.clearAuth();
        window.location.href = '../login.html';
      };
      document.getElementById('ccLogoutBtn').addEventListener('click', doLogout);
      document.getElementById('ccDropdownLogout').addEventListener('click', doLogout);

      // Global search
      document.getElementById('ccGlobalSearchInput').addEventListener('keydown', async (e) => {
        if (e.key !== 'Enter') return;
        const q = e.target.value.trim();
        if (!q) return;
        try {
          const res = await CCAPI.get('/campus/search?q=' + encodeURIComponent(q));
          const html = `
            <h6 class="small text-uppercase text-muted fw-bold">Complaints (${res.complaints.length})</h6>
            ${res.complaints.map(c => `<div class="py-2 border-bottom small d-flex justify-content-between"><span><strong>${CCUI.escapeHtml(c.complaintCode)}</strong> — ${CCUI.escapeHtml(c.title)}</span>${CCUI.statusBadge(c.status)}</div>`).join('') || '<p class="small text-muted">No matches.</p>'}
            <h6 class="small text-uppercase text-muted fw-bold mt-3">Announcements (${res.announcements.length})</h6>
            ${res.announcements.map(a => `<div class="py-2 border-bottom small"><strong>${CCUI.escapeHtml(a.title)}</strong><div class="text-muted">${CCUI.escapeHtml(a.category)}</div></div>`).join('') || '<p class="small text-muted">No matches.</p>'}
            <h6 class="small text-uppercase text-muted fw-bold mt-3">Directory (${res.directory.length})</h6>
            ${res.directory.map(d => `<div class="py-2 border-bottom small"><strong>${CCUI.escapeHtml(d.fullName)}</strong> — ${CCUI.escapeHtml(d.departmentName)} <span class="text-muted">(${CCUI.escapeHtml(d.email)})</span></div>`).join('') || '<p class="small text-muted">No matches.</p>'}
            <h6 class="small text-uppercase text-muted fw-bold mt-3">Resources (${res.resources.length})</h6>
            ${res.resources.map(r => `<div class="py-2 border-bottom small">${CCUI.escapeHtml(r.title)}</div>`).join('') || '<p class="small text-muted">No matches.</p>'}
          `;
          document.getElementById('ccSearchResults').innerHTML = html;
          bootstrap.Modal.getOrCreateInstance(document.getElementById('ccSearchModal')).show();
        } catch (err) {
          CCUI.toast(err.message, 'danger');
        }
      });

      // Live unread counts + saved shortcuts from MySQL
      CCUI.refreshIcons();
      CCShell.refreshUnread();
      CCShell.loadShortcuts();

      document.getElementById('ccAddShortcutBtn').addEventListener('click', () => {
        bootstrap.Modal.getOrCreateInstance(document.getElementById('ccShortcutModal')).show();
      });

      return user;
    },

    async refreshUnread() {
      try {
        const counts = await CCAPI.get('/campus/unread-counts');
        const nb = document.getElementById('ccNotifBadge');
        const mb = document.getElementById('ccMsgBadge');
        if (nb) {
          nb.textContent = counts.notifications > 9 ? '9+' : counts.notifications;
          nb.classList.toggle('d-none', !counts.notifications);
        }
        if (mb) {
          mb.textContent = counts.messages > 9 ? '9+' : counts.messages;
          mb.classList.toggle('d-none', !counts.messages);
        }
      } catch { /* silent when offline */ }
    },

    async loadShortcuts() {
      try {
        const pref = await CCAPI.get('/campus/preferences');
        let list = [];
        try { list = JSON.parse(pref.shortcutsJson || '[]'); } catch { list = []; }
        const render = () => {
          const box = document.getElementById('ccShortcutsList');
          if (box) {
            box.innerHTML = list.map(s => `
              <a href="${CCUI.escapeHtml(s.href)}" class="cc-nav-link" title="${CCUI.escapeHtml(s.label)}">
                <i data-lucide="${CCUI.escapeHtml(s.icon || 'bookmark')}"></i>
                <span class="nav-label">${CCUI.escapeHtml(s.label)}</span>
              </a>`).join('');
          }
          const editBox = document.getElementById('ccShortcutEditRows');
          if (editBox) {
            editBox.innerHTML = list.map((s, i) => `
              <div class="d-flex align-items-center justify-content-between py-1 border-bottom small">
                <span><strong>${CCUI.escapeHtml(s.label)}</strong> <span class="text-muted">(${CCUI.escapeHtml(s.href)})</span></span>
                <button class="btn btn-sm text-danger p-0" data-rm-sc="${i}">Remove</button>
              </div>`).join('') || '<p class="small text-muted mb-0">No custom shortcuts saved yet.</p>';
            editBox.querySelectorAll('[data-rm-sc]').forEach(btn => {
              btn.addEventListener('click', async () => {
                list.splice(Number(btn.dataset.rmSc), 1);
                await CCAPI.put('/campus/preferences', { shortcutsJson: JSON.stringify(list) });
                render();
                CCUI.refreshIcons();
              });
            });
          }
          CCUI.refreshIcons();
        };
        render();
        const addBtn = document.getElementById('scAddBtn');
        if (addBtn && !addBtn.dataset.bound) {
          addBtn.dataset.bound = '1';
          addBtn.addEventListener('click', async () => {
            const label = document.getElementById('scLabel').value.trim();
            const href = document.getElementById('scHref').value.trim();
            if (!label || !href) return CCUI.toast('Enter both label and link.', 'warning');
            if (/^javascript:/i.test(href)) return CCUI.toast('Invalid shortcut URL.', 'danger');
            list.push({ label, href, icon: 'bookmark' });
            await CCAPI.put('/campus/preferences', { shortcutsJson: JSON.stringify(list) });
            document.getElementById('scLabel').value = '';
            document.getElementById('scHref').value = '';
            CCUI.toast('Shortcut saved to your account.', 'success');
            render();
          });
        }
      } catch { /* ignore */ }
    }
  };
})();
