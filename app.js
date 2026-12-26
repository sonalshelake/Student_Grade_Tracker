const $ = id => document.getElementById(id);
const form = $('form');
let data = { students: [] };

// Which sections each page shows
const pages = {
  dashboard: ['Welcome to your dashboard', 'stats', 'table'],
  add: ['Add student', 'add'],
  records: ['Student records', 'table'],
  reports: ['Summary report', 'stats', 'table', 'chart']
};

function showPage() {
  const name = pages[location.hash.slice(1)] ? location.hash.slice(1) : 'dashboard';
  const [title, ...visible] = pages[name];
  $('heading').textContent = title;
  ['stats', 'add', 'table', 'chart'].forEach(id => $(id).classList.toggle('d-none', !visible.includes(id)));
  document.querySelectorAll('.sidebar a').forEach(a => a.classList.toggle('active', a.hash === '#' + name));
  $('search').value = '';
  render();
}

// Stops typed text from being run as HTML
const safe = t => String(t).replace(/[&<>"']/g, c => '&#' + c.charCodeAt(0) + ';');

function render() {
  if (data.average === undefined) return;
  const cards = [['Total students', data.totalStudents], ['Average marks', data.average.toFixed(2)],
    ['Highest marks', data.highest], ['Lowest marks', data.lowest]];
  $('stats').innerHTML = cards.map(([label, value]) =>
    `<div class="col-6 col-xl-3"><div class="stat">${label}<strong>${value}</strong></div></div>`).join('');

  const q = $('search').value.toLowerCase();
  const found = data.students.filter(s => (s.name + ' ' + s.rollNo).toLowerCase().includes(q));
  $('rows').innerHTML = found.map(s => `<tr><td>${s.id}</td><td>${safe(s.name)}</td><td>${safe(s.rollNo)}</td>
    <td>${safe(s.subject)}</td><td>${s.marks}</td>
    <td><span class="badge ${s.grade === 'F' ? 'bg-danger' : 'bg-primary'}">${s.grade}</span></td>
    <td class="actions text-nowrap"><button class="btn btn-sm btn-outline-primary" data-edit="${s.id}">Edit</button>
    <button class="btn btn-sm btn-outline-danger" data-delete="${s.id}">Delete</button></td></tr>`).join('')
    || '<tr><td colspan="7">No students found.</td></tr>';

  $('summary').textContent = `Passed results: ${data.passed}. Failed results: ${data.failed}. Pass mark: 40.`;
  $('bars').innerHTML = data.students.map(s => `<div class="bar-row"><span>${safe(s.name)} (${safe(s.subject)})</span>
    <div class="progress h-100"><div class="progress-bar" style="width:${s.marks}%"></div></div><span>${s.marks}</span></div>`).join('');
}

function notify(text, type) {
  $('message').textContent = text;
  $('message').className = 'alert alert-' + type;
}

// One function for every call to the Java backend
async function api(url, options = {}) {
  try {
    const res = await fetch(url, { ...options, headers: { 'X-App': '1' } });
    const json = await res.json();
    if (!res.ok) throw new Error(json.error);
    data = json;
    render();
    return true;
  } catch (e) {
    notify(e.message, 'danger');
    return false;
  }
}

form.addEventListener('submit', async e => {
  e.preventDefault();
  const editing = form.elements.id.value !== '0';
  if (await api('/api/students', { method: 'POST', body: new URLSearchParams(new FormData(form)) })) {
    form.reset();
    notify(editing ? 'Student updated.' : 'Student added.', 'success');
    if (editing) location.hash = 'records';
  }
});

form.addEventListener('reset', () => {
  form.elements.id.value = 0;
  $('saveBtn').textContent = 'Add student';
});

$('rows').addEventListener('click', async e => {
  const { edit, delete: remove } = e.target.dataset;
  if (edit) {
    const s = data.students.find(x => x.id == edit);
    for (const key of ['id', 'name', 'rollNo', 'subject', 'marks']) form.elements[key].value = s[key];
    $('saveBtn').textContent = 'Save changes';
    location.hash = 'add';
  }
  if (remove && confirm('Delete this record?')) {
    if (await api('/api/students?id=' + remove, { method: 'DELETE' })) notify('Record deleted.', 'success');
  }
});

$('search').addEventListener('input', render);
window.addEventListener('hashchange', () => { $('message').className = 'd-none'; showPage(); });
showPage();
api('/api/students');
