/* ============================================================================
 * CampusCare — Reusable Live Campus Portal Views
 * File: frontend/components/campus-pages.js
 * Powers: academics, tasks, calendar, announcements, resources, directory,
 *         activity, discover, messages, notifications, support, profile, settings
 * ============================================================================ */

(function () {
  window.CCCampusPages = {
    async render(view, container, user) {
      CCUI.setLoading(true, 'Loading campus data...');
      try {
        switch (view) {
          case 'academics': await renderAcademics(container); break;
          case 'tasks': await renderTasks(container); break;
          case 'calendar': await renderCalendar(container, user); break;
          case 'announcements': await renderAnnouncements(container, user); break;
          case 'resources': await renderResources(container, user); break;
          case 'directory': await renderDirectory(container); break;
          case 'activity': await renderActivity(container); break;
          case 'discover': await renderDiscover(container); break;
          case 'messages': await renderMessages(container, user); break;
          case 'notifications': await renderNotifications(container); break;
          case 'support': renderSupport(container); break;
          case 'profile': await renderProfile(container); break;
          case 'settings': renderSettings(container); break;
          default: await renderActivity(container);
        }
      } catch (err) {
        container.innerHTML = `<div class="cc-card p-4 text-danger">${CCUI.escapeHtml(err.message)}</div>`;
      } finally {
        CCUI.setLoading(false);
        CCUI.refreshIcons();
      }
    }
  };

  async function renderAcademics(el) {
    const data = await CCAPI.get('/campus/academics');
    const enrs = data.enrollments || [];
    const assigns = data.assignments || [];
    el.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div><h1 class="h4 fw-bold mb-0">My Academics</h1><div class="small text-muted">Enrolled subjects, faculty details & upcoming coursework</div></div>
      </div>
      <div class="row g-3 mb-4">
        ${enrs.map(e => `
          <div class="col-md-6 col-xl-4">
            <div class="cc-card p-3 h-100">
              <div class="d-flex justify-content-between align-items-start mb-2">
                <span class="cc-badge badge-assigned">${CCUI.escapeHtml(e.subject.code)}</span>
                <span class="small text-muted">${CCUI.escapeHtml(e.subject.credits)} Credits</span>
              </div>
              <h6 class="fw-bold mb-1">${CCUI.escapeHtml(e.subject.name)}</h6>
              <div class="small text-muted mb-2">${CCUI.escapeHtml(e.subject.facultyProfile?.user?.fullName || 'Faculty TBD')}</div>
              <div class="d-flex justify-content-between small mb-1"><span>Progress</span><strong>${Number(e.progressPercentage || 0).toFixed(0)}%</strong></div>
              <div class="cc-progress mb-2"><div style="width:${Number(e.progressPercentage || 0)}%"></div></div>
              <div class="small text-muted">Attendance: <strong>${e.attendancePercentage != null ? e.attendancePercentage + '%' : 'Not recorded'}</strong></div>
            </div>
          </div>`).join('') || '<div class="col-12"><div class="cc-card cc-empty-state">No subject enrollments found.</div></div>'}
      </div>
      <div class="cc-card">
        <div class="cc-card-header"><h2 class="h6 fw-bold mb-0">Upcoming Assignments</h2></div>
        <div class="table-responsive"><table class="table cc-table"><thead><tr><th>Subject</th><th>Title</th><th>Max Marks</th><th>Due Date</th></tr></thead><tbody>
          ${assigns.map(a => `<tr><td><span class="cc-badge badge-submitted">${CCUI.escapeHtml(a.subject.code)}</span></td><td><strong>${CCUI.escapeHtml(a.title)}</strong><div class="small text-muted">${CCUI.escapeHtml(a.description || '')}</div></td><td>${a.maxMarks}</td><td>${CCUI.formatDate(a.dueDate)}</td></tr>`).join('') || '<tr><td colspan="4" class="text-center text-muted py-4">No assignments scheduled.</td></tr>'}
        </tbody></table></div>
      </div>`;
  }

  async function renderTasks(el) {
    const tasks = await CCAPI.get('/campus/tasks');
    el.innerHTML = `
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div><h1 class="h4 fw-bold mb-0">My Tasks & Reminders</h1><div class="small text-muted">Saved securely to MySQL</div></div>
      </div>
      <div class="cc-card mb-3 p-3">
        <form id="taskForm" class="row g-2 align-items-end">
          <div class="col-md-4"><label class="cc-label">Task Title</label><input id="tkTitle" class="form-control cc-input" placeholder="e.g., Revise Spring Security notes" required /></div>
          <div class="col-md-2"><label class="cc-label">Type</label><select id="tkType" class="form-select cc-select"><option value="PERSONAL">Personal</option><option value="ASSIGNMENT">Assignment</option><option value="STUDY">Study</option><option value="REMINDER">Reminder</option></select></div>
          <div class="col-md-2"><label class="cc-label">Priority</label><select id="tkPrio" class="form-select cc-select"><option value="LOW">Low</option><option value="MEDIUM" selected>Medium</option><option value="HIGH">High</option></select></div>
          <div class="col-md-2"><label class="cc-label">Due Date</label><input id="tkDue" type="date" class="form-control cc-input" /></div>
          <div class="col-md-2"><button type="submit" class="btn-cc-primary w-100">Add Task</button></div>
        </form>
      </div>
      <div class="cc-card">
        <div class="cc-card-body">
          ${tasks.map(t => `
            <div class="cc-mini-item align-items-center">
              <div class="d-flex align-items-center gap-3">
                <input type="checkbox" class="form-check-input mt-0" data-toggle-task="${t.id}" data-title="${CCUI.escapeHtml(t.title)}" ${t.isCompleted ? 'checked' : ''} />
                <div>
                  <div class="fw-semibold small ${t.isCompleted ? 'text-decoration-line-through text-muted' : ''}">${CCUI.escapeHtml(t.title)}</div>
                  <div class="text-muted" style="font-size:0.74rem;">${CCUI.escapeHtml(t.taskType)} · Due ${CCUI.formatDate(t.dueDate)}</div>
                </div>
              </div>
              <div class="d-flex align-items-center gap-2">
                ${CCUI.priorityBadge(t.priority)}
                <button class="btn btn-sm btn-outline-danger py-0 px-2" data-del-task="${t.id}">Delete</button>
              </div>
            </div>`).join('') || '<div class="cc-empty-state">No tasks yet. Add your first reminder above!</div>'}
        </div>
      </div>`;

    document.getElementById('taskForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      await CCAPI.post('/campus/tasks', {
        title: document.getElementById('tkTitle').value,
        taskType: document.getElementById('tkType').value,
        priority: document.getElementById('tkPrio').value,
        dueDate: document.getElementById('tkDue').value || null
      });
      CCUI.toast('Task added.', 'success');
      renderTasks(el);
    });
    el.querySelectorAll('[data-toggle-task]').forEach(cb => cb.addEventListener('change', async () => {
      await CCAPI.put('/campus/tasks/' + cb.dataset.toggleTask, { title: cb.dataset.title, isCompleted: cb.checked });
      renderTasks(el);
    }));
    el.querySelectorAll('[data-del-task]').forEach(btn => btn.addEventListener('click', async () => {
      await CCAPI.del('/campus/tasks/' + btn.dataset.delTask);
      CCUI.toast('Task deleted.', 'info');
      renderTasks(el);
    }));
  }

  async function renderCalendar(el) {
    const events = await CCAPI.get('/campus/events');
    const now = new Date();
    const year = now.getFullYear(), month = now.getMonth();
    const firstDay = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const monthLabel = now.toLocaleDateString('en-IN', { month: 'long', year: 'numeric' });
    const cells = [];
    for (let i = 0; i < firstDay; i++) cells.push('<div class="cc-cal-cell muted"></div>');
    for (let d = 1; d <= daysInMonth; d++) {
      const dayEvents = events.filter(ev => {
        const ed = new Date(ev.startAt);
        return ed.getFullYear() === year && ed.getMonth() === month && ed.getDate() === d;
      });
      const isToday = d === now.getDate();
      cells.push(`<div class="cc-cal-cell ${isToday ? 'today' : ''}"><div class="fw-bold small">${d}</div>${dayEvents.map(ev => `<span class="cc-cal-pill" title="${CCUI.escapeHtml(ev.title)}">${CCUI.escapeHtml(ev.title)}</span>`).join('')}</div>`);
    }
    el.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <div><h1 class="h4 fw-bold mb-0">Events & Calendar</h1><div class="small text-muted">${CCUI.escapeHtml(monthLabel)}</div></div>
      </div>
      <div class="cc-card p-3 mb-4">
        <div class="cc-calendar-grid mb-2">${['Sun','Mon','Tue','Wed','Thu','Fri','Sat'].map(w => `<div class="cc-cal-head">${w}</div>`).join('')}</div>
        <div class="cc-calendar-grid">${cells.join('')}</div>
      </div>
      <div class="cc-card">
        <div class="cc-card-header"><h2 class="h6 fw-bold mb-0">All Upcoming Events</h2></div>
        <div class="cc-card-body">
          ${events.map(ev => `<div class="cc-mini-item"><div><div class="fw-semibold small">${CCUI.escapeHtml(ev.title)}</div><div class="small text-muted">${CCUI.escapeHtml(ev.location || 'Campus')} · ${CCUI.formatDateTime(ev.startAt)}</div></div><span class="cc-badge badge-assigned">${CCUI.escapeHtml(ev.eventType)}</span></div>`).join('') || '<div class="cc-empty-state">No events scheduled.</div>'}
        </div>
      </div>`;
  }

  async function renderAnnouncements(el) {
    const items = await CCAPI.get('/campus/announcements');
    el.innerHTML = `
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div><h1 class="h4 fw-bold mb-0">Announcements</h1><div class="small text-muted">Campus, department, exam & placement notices</div></div>
        <select id="annFilter" class="form-select cc-select" style="width:auto;">
          <option value="">All Categories</option><option>COLLEGE</option><option>DEPARTMENT</option><option>EXAM</option><option>PLACEMENT</option><option>IMPORTANT</option>
        </select>
      </div>
      <div id="annList" class="d-flex flex-column gap-3"></div>`;
    const draw = (cat) => {
      const filtered = items.filter(a => !cat || a.category === cat);
      document.getElementById('annList').innerHTML = filtered.map(a => `
        <div class="cc-card p-3">
          <div class="d-flex justify-content-between align-items-center mb-1">
            <div class="d-flex align-items-center gap-2">
              <span class="cc-badge ${a.category === 'IMPORTANT' ? 'prio-urgent' : 'badge-assigned'}">${CCUI.escapeHtml(a.category)}</span>
              ${a.isPinned ? '<span class="cc-badge badge-resolved">Pinned</span>' : ''}
            </div>
            <span class="small text-muted">${CCUI.formatDate(a.publishedAt)}</span>
          </div>
          <h6 class="fw-bold mb-1">${CCUI.escapeHtml(a.title)}</h6>
          <p class="small text-secondary mb-0">${CCUI.escapeHtml(a.body)}</p>
        </div>`).join('') || '<div class="cc-card cc-empty-state">No announcements found.</div>';
    };
    draw('');
    document.getElementById('annFilter').addEventListener('change', e => draw(e.target.value));
  }

  async function renderResources(el) {
    const list = await CCAPI.get('/campus/resources');
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Learning Resources</h1>
      <div class="row g-3">
        ${list.map(r => `
          <div class="col-md-6 col-xl-4">
            <div class="cc-card p-3 h-100 d-flex flex-column">
              <span class="cc-badge badge-assigned align-self-start mb-2">${CCUI.escapeHtml(r.resourceType.replace(/_/g, ' '))}</span>
              <h6 class="fw-bold mb-1">${CCUI.escapeHtml(r.title)}</h6>
              <p class="small text-muted flex-grow-1">${CCUI.escapeHtml(r.description || '')}</p>
              <div class="d-flex justify-content-between align-items-center pt-2 border-top small">
                <span class="text-muted">${CCUI.escapeHtml(r.subject?.code || r.department?.code || 'General')}</span>
                ${r.externalUrl ? `<a href="${CCUI.escapeHtml(r.externalUrl)}" target="_blank" rel="noopener" class="fw-semibold">Open Link →</a>` : '<span class="text-muted">—</span>'}
              </div>
            </div>
          </div>`).join('') || '<div class="col-12"><div class="cc-card cc-empty-state">No resources uploaded yet.</div></div>'}
      </div>`;
  }

  async function renderDirectory(el) {
    const dir = await CCAPI.get('/campus/directory');
    el.innerHTML = `
      <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
        <div><h1 class="h4 fw-bold mb-0">Campus Directory</h1><div class="small text-muted">Faculty, departments & administrative contacts</div></div>
        <input id="dirSearch" class="form-control cc-input" style="max-width:280px;" placeholder="Search name or department..." />
      </div>
      <div id="dirGrid" class="row g-3"></div>`;
    const draw = (q) => {
      const s = q.toLowerCase();
      const rows = dir.filter(d => !s || (d.fullName + ' ' + d.departmentName + ' ' + d.email).toLowerCase().includes(s));
      document.getElementById('dirGrid').innerHTML = rows.map(d => `
        <div class="col-md-6 col-xl-4">
          <div class="cc-card p-3 h-100">
            <div class="d-flex align-items-center gap-3 mb-2">
              <div class="cc-avatar">${CCUI.escapeHtml(CCUI.initials(d.fullName))}</div>
              <div><div class="fw-bold small">${CCUI.escapeHtml(d.fullName)}</div><div class="text-muted" style="font-size:0.76rem;">${CCUI.escapeHtml(d.designation || d.role.replace('ROLE_', ''))}</div></div>
            </div>
            <div class="small text-secondary">${CCUI.escapeHtml(d.departmentName)}</div>
            <div class="small text-muted mt-1">${CCUI.escapeHtml(d.email)}</div>
            ${d.phone ? `<div class="small text-muted">${CCUI.escapeHtml(d.phone)}</div>` : ''}
            ${d.officeRoom ? `<div class="small mt-2"><span class="cc-badge badge-submitted">${CCUI.escapeHtml(d.officeRoom)}</span></div>` : ''}
          </div>
        </div>`).join('');
    };
    draw('');
    document.getElementById('dirSearch').addEventListener('input', e => draw(e.target.value));
  }

  async function renderActivity(el) {
    const feed = await CCAPI.get('/campus/activity');
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Activity Feed</h1>
      <div class="cc-card p-3">
        ${feed.map(f => `<div class="cc-mini-item"><div><div class="fw-semibold small">${CCUI.escapeHtml(f.title)}</div><div class="small text-muted">${CCUI.escapeHtml(f.detail || '')}</div></div><span class="small text-muted">${CCUI.formatDateTime(f.time)}</span></div>`).join('') || '<div class="cc-empty-state">No recent activity yet.</div>'}
      </div>`;
  }

  async function renderDiscover(el) {
    const [events, resources] = await Promise.all([CCAPI.get('/campus/events'), CCAPI.get('/campus/resources')]);
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Discover CampusCare</h1>
      <div class="row g-3">
        <div class="col-lg-6"><div class="cc-card p-3 h-100"><h6 class="fw-bold mb-3">Clubs, Workshops & Events</h6>${events.map(e => `<div class="cc-mini-item"><div><div class="fw-semibold small">${CCUI.escapeHtml(e.title)}</div><div class="small text-muted">${CCUI.escapeHtml(e.location || '')} · ${CCUI.formatDate(e.startAt)}</div></div><span class="cc-badge badge-assigned">${CCUI.escapeHtml(e.eventType)}</span></div>`).join('')}</div></div>
        <div class="col-lg-6"><div class="cc-card p-3 h-100"><h6 class="fw-bold mb-3">Featured Resources</h6>${resources.map(r => `<div class="cc-mini-item"><div><div class="fw-semibold small">${CCUI.escapeHtml(r.title)}</div><div class="small text-muted">${CCUI.escapeHtml(r.description || '')}</div></div>${r.externalUrl ? `<a class="small fw-semibold" href="${CCUI.escapeHtml(r.externalUrl)}" target="_blank">Open</a>` : ''}</div>`).join('')}</div></div>
      </div>`;
  }

  async function renderMessages(el, user) {
    const [msgs, dir] = await Promise.all([CCAPI.get('/campus/messages'), CCAPI.get('/campus/directory')]);
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Messages</h1>
      <div class="cc-card p-3 mb-3">
        <form id="msgForm" class="row g-2">
          <div class="col-md-3"><select id="msgRecip" class="form-select cc-select" required><option value="">Select recipient...</option>${dir.filter(d => d.id !== user.id).map(d => `<option value="${d.id}">${CCUI.escapeHtml(d.fullName)} (${CCUI.escapeHtml(d.departmentName)})</option>`).join('')}</select></div>
          <div class="col-md-3"><input id="msgSubj" class="form-control cc-input" placeholder="Subject" required /></div>
          <div class="col-md-4"><input id="msgBody" class="form-control cc-input" placeholder="Write your message..." required /></div>
          <div class="col-md-2"><button class="btn-cc-primary w-100" type="submit">Send</button></div>
        </form>
      </div>
      <div class="cc-card p-3">
        ${msgs.map(m => `
          <div class="cc-mini-item">
            <div>
              <div class="small"><span class="fw-bold">${CCUI.escapeHtml(m.senderName)}</span> → <span class="text-muted">${CCUI.escapeHtml(m.recipientName)}</span> ${!m.isRead && m.recipientId === user.id ? '<span class="cc-badge badge-assigned ms-1">New</span>' : ''}</div>
              <div class="fw-semibold small mt-1">${CCUI.escapeHtml(m.subject || '(No subject)')}</div>
              <div class="small text-secondary">${CCUI.escapeHtml(m.body)}</div>
            </div>
            <div class="text-end">
              <div class="small text-muted">${CCUI.formatDateTime(m.createdAt)}</div>
              ${!m.isRead && m.recipientId === user.id ? `<button class="btn btn-sm btn-link p-0 small" data-read-msg="${m.id}">Mark read</button>` : ''}
            </div>
          </div>`).join('') || '<div class="cc-empty-state">No messages yet.</div>'}
      </div>`;
    document.getElementById('msgForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      await CCAPI.post('/campus/messages', { recipientId: Number(document.getElementById('msgRecip').value), subject: document.getElementById('msgSubj').value, body: document.getElementById('msgBody').value });
      CCUI.toast('Message sent.', 'success');
      renderMessages(el, user);
      CCShell.refreshUnread();
    });
    el.querySelectorAll('[data-read-msg]').forEach(btn => btn.addEventListener('click', async () => {
      await CCAPI.patch('/campus/messages/' + btn.dataset.readMsg + '/read', {});
      renderMessages(el, user);
      CCShell.refreshUnread();
    }));
  }

  async function renderNotifications(el) {
    const items = await CCAPI.get('/campus/notifications');
    el.innerHTML = `
      <div class="d-flex justify-content-between align-items-center mb-3">
        <h1 class="h4 fw-bold mb-0">Notifications</h1>
        <button class="btn-cc-secondary" id="markAllBtn" type="button">Mark All Read</button>
      </div>
      <div class="cc-card p-3">
        ${items.map(n => `
          <div class="cc-mini-item">
            <div>
              <div class="fw-semibold small">${CCUI.escapeHtml(n.title)} ${!n.isRead ? '<span class="cc-badge badge-assigned ms-1">Unread</span>' : ''}</div>
              <div class="small text-secondary">${CCUI.escapeHtml(n.message)}</div>
            </div>
            <div class="text-end">
              <div class="small text-muted">${CCUI.formatDateTime(n.createdAt)}</div>
              ${!n.isRead ? `<button class="btn btn-sm btn-link p-0 small" data-read-n="${n.id}">Mark read</button>` : ''}
            </div>
          </div>`).join('') || '<div class="cc-empty-state">You are all caught up!</div>'}
      </div>`;
    document.getElementById('markAllBtn').addEventListener('click', async () => {
      await CCAPI.post('/campus/notifications/read-all', {});
      renderNotifications(el);
      CCShell.refreshUnread();
    });
    el.querySelectorAll('[data-read-n]').forEach(btn => btn.addEventListener('click', async () => {
      await CCAPI.patch('/campus/notifications/' + btn.dataset.readN + '/read', {});
      renderNotifications(el);
      CCShell.refreshUnread();
    }));
  }

  function renderSupport(el) {
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Campus Support & FAQs</h1>
      <div class="row g-3 mb-4">
        ${[
          ['Facilities & Infrastructure', 'Classrooms, projectors, fans, washrooms & maintenance.', 'building-2'],
          ['Library Support', 'Book availability, digital journals, fines & smart cards.', 'book-open'],
          ['IT Support', 'Campus Wi-Fi, LMS login, college email & labs.', 'wifi'],
          ['Hostel & Transport', 'Room issues, mess quality, water coolers & bus routes.', 'bus'],
          ['Harassment & Safety', 'Confidential urgent reporting reviewed directly by Admin.', 'shield-alert'],
          ['Administrative Office', 'Bonafide certificates, fees, ID cards & transcripts.', 'file-text']
        ].map(([t, d, ic]) => `<div class="col-md-6 col-xl-4"><div class="cc-card p-3 h-100"><div class="cc-icon-box cc-icon-teal mb-2"><i data-lucide="${ic}"></i></div><h6 class="fw-bold mb-1">${t}</h6><p class="small text-muted mb-0">${d}</p></div></div>`).join('')}
      </div>
      <div class="cc-card p-3">
        <h6 class="fw-bold mb-2">Confidentiality of Anonymous Complaints</h6>
        <p class="small text-secondary mb-0">When you enable anonymous reporting, your name, email, and register number are hidden from teachers and unauthorized users. Only authorized administrators can audit ownership when strictly necessary for safety, harassment investigations, or abuse prevention — every access is logged in <code>audit_logs</code>.</p>
      </div>`;
  }

  async function renderProfile(el) {
    const me = await CCAPI.get('/auth/me');
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">My Profile</h1>
      <div class="row g-3">
        <div class="col-lg-5"><div class="cc-card p-4 text-center">
          <div class="cc-avatar mx-auto mb-3" style="width:68px;height:68px;font-size:1.3rem;">${CCUI.escapeHtml(CCUI.initials(me.fullName))}</div>
          <h5 class="fw-bold mb-1">${CCUI.escapeHtml(me.fullName)}</h5>
          <div class="small text-muted mb-2">${CCUI.escapeHtml(me.email)}</div>
          <span class="cc-badge badge-assigned">${CCUI.escapeHtml(me.role.replace('ROLE_', ''))}</span>
          <hr />
          <div class="small text-start d-flex flex-column gap-1">
            <div><strong>Department:</strong> ${CCUI.escapeHtml(me.departmentName || '—')}</div>
            ${me.registerNumber ? `<div><strong>Register No:</strong> ${CCUI.escapeHtml(me.registerNumber)}</div><div><strong>Course:</strong> ${CCUI.escapeHtml(me.courseName || '—')}</div><div><strong>Semester:</strong> ${CCUI.escapeHtml(me.semester || '—')}</div>` : ''}
            ${me.employeeId ? `<div><strong>Employee ID:</strong> ${CCUI.escapeHtml(me.employeeId)}</div><div><strong>Designation:</strong> ${CCUI.escapeHtml(me.designation || '—')}</div>` : ''}
          </div>
        </div></div>
        <div class="col-lg-7"><div class="cc-card p-4">
          <h6 class="fw-bold mb-3">Update Profile Details</h6>
          <form id="profForm" class="row g-3">
            <div class="col-12"><label class="cc-label">Full Name</label><input id="pfName" class="form-control cc-input" value="${CCUI.escapeHtml(me.fullName)}" required /></div>
            <div class="col-md-6"><label class="cc-label">Phone</label><input id="pfPhone" class="form-control cc-input" value="${CCUI.escapeHtml(me.phone || '')}" /></div>
            <div class="col-md-6"><label class="cc-label">Semester</label><input id="pfSem" class="form-control cc-input" value="${CCUI.escapeHtml(me.semester || '')}" /></div>
            <div class="col-12"><button class="btn-cc-primary" type="submit">Save Changes</button></div>
          </form>
        </div></div>
      </div>`;
    document.getElementById('profForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      const updated = await CCAPI.put('/auth/profile', { fullName: document.getElementById('pfName').value, phone: document.getElementById('pfPhone').value, semester: document.getElementById('pfSem').value });
      CCAPI.setAuth(CCAPI.getToken(), updated, Boolean(localStorage.getItem('cc_token')));
      CCUI.toast('Profile updated.', 'success');
      renderProfile(el);
    });
  }

  function renderSettings(el) {
    el.innerHTML = `
      <h1 class="h4 fw-bold mb-3">Account Settings</h1>
      <div class="cc-card p-4" style="max-width:520px;">
        <h6 class="fw-bold mb-3">Change Password</h6>
        <form id="pwForm" class="d-flex flex-column gap-3">
          <div><label class="cc-label">Current Password</label><input type="password" id="cpCur" class="form-control cc-input" required /></div>
          <div><label class="cc-label">New Password (min 8 chars)</label><input type="password" id="cpNew" class="form-control cc-input" minlength="8" required /></div>
          <button class="btn-cc-primary align-self-start" type="submit">Update Password</button>
        </form>
      </div>`;
    document.getElementById('pwForm').addEventListener('submit', async (e) => {
      e.preventDefault();
      await CCAPI.post('/auth/change-password', { currentPassword: document.getElementById('cpCur').value, newPassword: document.getElementById('cpNew').value });
      e.target.reset();
      CCUI.toast('Password changed securely with BCrypt.', 'success');
    });
  }
})();
