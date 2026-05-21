const API_BASE = '/api/auth';

function getToken() {
  return localStorage.getItem('token');
}

function setToken(token) {
  localStorage.setItem('token', token);
}

function clearAuth() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
}

function setUser(user) {
  localStorage.setItem('user', JSON.stringify(user));
}

function getUser() {
  const raw = localStorage.getItem('user');
  return raw ? JSON.parse(raw) : null;
}

async function apiRequest(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  const token = getToken();
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const res = await fetch(API_BASE + path, { ...options, headers });
  const data = await res.json().catch(() => ({}));

  if (!res.ok) {
    const msg = data.message || data.errors || 'Request failed';
    const text = typeof msg === 'object' ? Object.values(msg).join(', ') : msg;
    throw new Error(text);
  }
  return data;
}

function showAlert(el, message, type = 'error') {
  el.className = `alert alert-${type}`;
  el.textContent = message;
  el.hidden = !message;
}

function redirectIfLoggedIn() {
  if (getToken()) window.location.href = '/home.html';
}

function requireAuth() {
  if (!getToken()) window.location.href = '/login.html';
}
