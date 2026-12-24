// Task Manager – talks to our own Spring Boot REST API

const API_URL = '/api/tasks';

const form = document.getElementById('task-form');
const titleInput = document.getElementById('task-title');
const descInput = document.getElementById('task-description');
const priorityInput = document.getElementById('task-priority');
const dueDateInput = document.getElementById('task-due-date');
const editIdInput = document.getElementById('task-edit-id');
const submitBtn = document.getElementById('task-submit');
const cancelBtn = document.getElementById('task-cancel');
const filterForm = document.getElementById('filter-form');
const list = document.getElementById('task-list');
const statusEl = document.getElementById('status-message');

function showStatus(text, type = 'info') {
  statusEl.textContent = text;
  statusEl.className = `status ${type}`;
  if (type !== 'error') {
    clearTimeout(showStatus.timer);
    showStatus.timer = setTimeout(() => {
      statusEl.textContent = '';
      statusEl.className = 'status';
    }, 2500);
  }
}

async function request(path, options = {}) {
  const res = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: { 'Content-Type': 'application/json' }
  });
  if (!res.ok) {
    let msg = `${res.status} ${res.statusText}`;
    try {
      const body = await res.json();
      if (body.message) msg += ` – ${body.message}`;
    } catch (_) { /* no JSON body */ }
    throw new Error(msg);
  }
  return res.status === 204 ? null : res.json();
}

// ---------- API ----------
const api = {
  getAll: (filters) => request(`?${filters}`),
  getStats: () => request('/stats'),
  getById: (id) => request(`/${id}`),
  create: (task) => request('', { method: 'POST', body: JSON.stringify(task) }),
  update: (id, task) => request(`/${id}`, { method: 'PUT', body: JSON.stringify(task) }),
  remove: (id) => request(`/${id}`, { method: 'DELETE' })
};

// Only the filters that are filled in, e.g. "search=exam&priority=HIGH"
function currentFilters() {
  const params = new URLSearchParams();
  new FormData(filterForm).forEach((value, name) => {
    if (value.trim()) params.set(name, value.trim());
  });
  return params.toString();
}

// ---------- Rendering ----------
function renderTasks(tasks) {
  list.innerHTML = '';
  if (!tasks.length) {
    const empty = document.createElement('p');
    empty.className = 'empty';
    empty.textContent = currentFilters()
      ? 'No matching tasks.'
      : 'No tasks yet. Add your first one above.';
    list.appendChild(empty);
    return;
  }
  tasks.forEach((task) => list.appendChild(createTaskElement(task)));
}

// Dates are YYYY-MM-DD strings, so they can be compared as text
function isOverdue(task) {
  const now = new Date();
  const today = [now.getFullYear(), now.getMonth() + 1, now.getDate()]
    .map((n) => String(n).padStart(2, '0')).join('-');
  return !task.completed && Boolean(task.dueDate) && task.dueDate < today;
}

function renderStats(stats) {
  ['total', 'completed', 'active', 'overdue'].forEach((name) => {
    document.getElementById(`stat-${name}`).textContent = stats[name];
  });
}

function createTaskElement(task) {
  const item = document.createElement('article');
  item.className = 'task-item' + (task.completed ? ' done' : '');
  item.dataset.id = task.id;

  const body = document.createElement('div');
  body.className = 'task-body';

  const title = document.createElement('h3');
  title.className = 'task-title';
  title.textContent = task.title;

  const desc = document.createElement('p');
  desc.className = 'task-description';
  desc.textContent = task.description || '';

  const status = document.createElement('span');
  status.className = 'task-status';
  status.textContent = task.completed ? 'Completed' : 'Not completed';

  const priority = document.createElement('span');
  priority.className = `task-priority priority-${task.priority.toLowerCase()}`;
  priority.textContent = `${task.priority.toLowerCase()} priority`;

  const meta = document.createElement('div');
  meta.className = 'task-meta';
  meta.append(status, priority);

  if (task.dueDate) {
    const due = document.createElement('span');
    const overdue = isOverdue(task);
    due.className = 'task-due' + (overdue ? ' overdue' : '');
    due.textContent = `${overdue ? 'Overdue' : 'Due'}: ${task.dueDate}`;
    meta.append(due);
  }

  body.append(title, desc, meta);

  const actions = document.createElement('div');
  actions.className = 'task-actions';
  actions.append(
    makeButton('toggle-task', task.completed ? 'Mark incomplete' : 'Mark complete'),
    makeButton('edit-task', 'Edit'),
    makeButton('delete-task', 'Delete')
  );

  item.append(body, actions);
  return item;
}

function makeButton(cls, text) {
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = cls;
  btn.textContent = text;
  return btn;
}

// ---------- Actions ----------
let lastRequest = 0;

async function loadTasks() {
  const requestId = ++lastRequest;
  try {
    const [tasks, stats] = await Promise.all([api.getAll(currentFilters()), api.getStats()]);
    // Ignore a slow answer if a newer search has already started
    if (requestId !== lastRequest) return;
    renderTasks(tasks);
    renderStats(stats);
  } catch (err) {
    showStatus(`Could not load tasks: ${err.message}`, 'error');
  }
}

function resetForm() {
  form.reset();
  editIdInput.value = '';
  submitBtn.textContent = 'Add Task';
  cancelBtn.hidden = true;
}

form.addEventListener('submit', async (e) => {
  e.preventDefault();
  const title = titleInput.value.trim();
  const description = descInput.value.trim();
  const priority = priorityInput.value;
  const dueDate = dueDateInput.value || null;
  if (!title) {
    showStatus('Title is required.', 'error');
    return;
  }

  submitBtn.disabled = true;
  try {
    const id = editIdInput.value;
    if (id) {
      // PUT replaces the whole task, so keep its current status
      const { completed } = await api.getById(id);
      await api.update(id, { title, description, completed, priority, dueDate });
      showStatus('Task updated.', 'success');
    } else {
      await api.create({ title, description, completed: false, priority, dueDate });
      showStatus('Task added.', 'success');
    }
    resetForm();
    await loadTasks();
  } catch (err) {
    showStatus(`Save failed: ${err.message}`, 'error');
  } finally {
    submitBtn.disabled = false;
  }
});

// "input" fires for typing and for the dropdowns; wait until typing stops
filterForm.addEventListener('input', () => {
  clearTimeout(filterForm.timer);
  filterForm.timer = setTimeout(loadTasks, 250);
});
filterForm.addEventListener('submit', (e) => e.preventDefault());

cancelBtn.addEventListener('click', resetForm);

list.addEventListener('click', async (e) => {
  const btn = e.target.closest('button');
  if (!btn) return;
  const item = btn.closest('.task-item');
  const id = item.dataset.id;

  try {
    if (btn.classList.contains('toggle-task')) {
      const completed = !item.classList.contains('done');
      const task = await api.getById(id);
      await api.update(id, { ...task, completed });
      showStatus(completed ? 'Task completed.' : 'Task marked incomplete.', 'success');
      await loadTasks();
    } else if (btn.classList.contains('edit-task')) {
      const task = await api.getById(id);
      editIdInput.value = task.id;
      titleInput.value = task.title;
      descInput.value = task.description || '';
      priorityInput.value = task.priority;
      dueDateInput.value = task.dueDate || '';
      submitBtn.textContent = 'Save Changes';
      cancelBtn.hidden = false;
      titleInput.focus();
    } else if (btn.classList.contains('delete-task')) {
      if (!confirm('Delete this task?')) return;
      await api.remove(id);
      if (editIdInput.value === id) resetForm();
      showStatus('Task deleted.', 'success');
      await loadTasks();
    }
  } catch (err) {
    showStatus(`Operation failed: ${err.message}`, 'error');
  }
});

loadTasks();
