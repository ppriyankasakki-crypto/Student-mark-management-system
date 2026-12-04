const API = '/api/v1/marks';
const modal = new bootstrap.Modal(document.getElementById('markModal'));
const $ = (id) => document.getElementById(id);
let currentRows = [];

function showAlert(message, type = 'success') {
  $('alertArea').innerHTML = `<div class="alert alert-${type} alert-dismissible fade show" role="alert">${escapeHtml(message)}<button type="button" class="btn-close" data-bs-dismiss="alert"></button></div>`;
}
function escapeHtml(value) {
  return String(value ?? '').replace(/[&<>"']/g, ch => ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[ch]));
}
async function request(url, options = {}) {
  const response = await fetch(url, { headers: { 'Content-Type': 'application/json', ...(options.headers || {}) }, ...options });
  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try { const data = await response.json(); message = Object.values(data).join('; ') || message; } catch (_) {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}
function renderRows(rows) {
  currentRows = rows;
  $('resultCount').textContent = `${rows.length} record${rows.length === 1 ? '' : 's'}`;
  if (!rows.length) {
    $('marksTable').innerHTML = '<tr><td colspan="7" class="text-center text-secondary py-4">No records found.</td></tr>';
  } else {
    $('marksTable').innerHTML = rows.map(row => {
      const result = row.marks >= 75 ? '<span class="badge text-bg-success">Distinction</span>' :
        row.marks >= 35 ? '<span class="badge text-bg-primary">Pass</span>' : '<span class="badge text-bg-danger">Fail</span>';
      return `<tr>
        <td>${row.studentId}</td><td class="fw-semibold">${escapeHtml(row.studentName)}</td>
        <td>${escapeHtml(row.subject)}</td><td><strong>${row.marks}</strong>/100</td>
        <td>${escapeHtml(row.examDate)}</td><td>${result}</td>
        <td class="text-end"><button class="btn btn-sm btn-outline-primary action-btn" data-edit="${row.studentId}">Edit</button>
        <button class="btn btn-sm btn-outline-danger action-btn" data-delete="${row.studentId}">Delete</button></td>
      </tr>`;
    }).join('');
  }
  updateStats(rows);
}
function updateStats(rows) {
  $('totalCount').textContent = rows.length;
  $('averageMarks').textContent = rows.length ? (rows.reduce((sum, r) => sum + r.marks, 0) / rows.length).toFixed(1) : '—';
  $('highestMarks').textContent = rows.length ? Math.max(...rows.map(r => r.marks)) : '—';
}
async function loadAll() {
  try { const rows = await request(API); $('tableTitle').textContent = 'All Student Marks'; renderRows(rows); }
  catch (e) { showAlert(e.message, 'danger'); }
}
function resetForm() {
  $('markForm').reset(); $('studentId').value = ''; $('modalTitle').textContent = 'Add Student Mark';
}
$('newMarkBtn').addEventListener('click', () => { resetForm(); modal.show(); });
$('markForm').addEventListener('submit', async (event) => {
  event.preventDefault();
  const id = $('studentId').value;
  const payload = {
    studentName: $('studentName').value.trim(),
    subject: $('subject').value.trim(),
    marks: Number($('marks').value),
    examDate: $('examDate').value
  };
  if (!payload.studentName || !payload.subject || !payload.examDate || !Number.isInteger(payload.marks) || payload.marks < 0 || payload.marks > 100) {
    showAlert('Enter all fields correctly. Marks must be an integer from 0 to 100.', 'warning'); return;
  }
  try {
    await request(id ? `${API}/${id}` : API, { method: id ? 'PUT' : 'POST', body: JSON.stringify(payload) });
    modal.hide(); showAlert(id ? 'Student mark updated.' : 'Student mark added.'); await loadAll();
  } catch (e) { showAlert(e.message, 'danger'); }
});
$('marksTable').addEventListener('click', async (event) => {
  const editId = event.target.dataset.edit;
  const deleteId = event.target.dataset.delete;
  if (editId) {
    const row = currentRows.find(r => r.studentId === Number(editId));
    if (!row) return;
    $('studentId').value = row.studentId; $('studentName').value = row.studentName;
    $('subject').value = row.subject; $('marks').value = row.marks; $('examDate').value = row.examDate;
    $('modalTitle').textContent = 'Update Student Mark'; modal.show();
  }
  if (deleteId && confirm(`Delete student mark record #${deleteId}?`)) {
    try { await request(`${API}/${deleteId}`, { method: 'DELETE' }); showAlert('Record deleted.'); await loadAll(); }
    catch (e) { showAlert(e.message, 'danger'); }
  }
});
$('thresholdBtn').addEventListener('click', async () => {
  const value = $('minMarks').value;
  if (value === '' || Number(value) < 0 || Number(value) > 100) return showAlert('Enter minimum marks from 0 to 100.', 'warning');
  try { $('tableTitle').textContent = `Marks at least ${value}`; renderRows(await request(`${API}/reports/threshold?minMarks=${encodeURIComponent(value)}`)); }
  catch (e) { showAlert(e.message, 'danger'); }
});
$('subjectBtn').addEventListener('click', async () => {
  const value = $('subjectFilter').value.trim();
  if (!value) return showAlert('Enter a subject name.', 'warning');
  try { $('tableTitle').textContent = `Subject: ${value}`; renderRows(await request(`${API}/reports/subject?subject=${encodeURIComponent(value)}`)); }
  catch (e) { showAlert(e.message, 'danger'); }
});
$('topBtn').addEventListener('click', async () => {
  const value = Number($('topLimit').value);
  if (!Number.isInteger(value) || value < 1 || value > 100) return showAlert('Top scorers limit must be from 1 to 100.', 'warning');
  try { $('tableTitle').textContent = `Top ${value} Scorers`; renderRows(await request(`${API}/reports/top?limit=${value}`)); }
  catch (e) { showAlert(e.message, 'danger'); }
});
$('allBtn').addEventListener('click', loadAll);
loadAll();
