// script.js - CampusConnect AI Main Interactive Controller
import { auth, db, signOut, doc, getDoc, setDoc, collection, getDocs, addDoc } from './firebase.js';

document.addEventListener('DOMContentLoaded', () => {
    initTheme();
    initNavigation();
    initDashboard();
});

// Theme Management
function initTheme() {
    const savedTheme = localStorage.getItem('campusTheme') || 'light';
    document.documentElement.setAttribute('data-theme', savedTheme);
    
    const themeBtn = document.getElementById('themeToggle');
    if (themeBtn) {
        themeBtn.innerText = savedTheme === 'dark' ? '☀️' : '🌙';
        themeBtn.addEventListener('click', () => {
            const current = document.documentElement.getAttribute('data-theme');
            const next = current === 'dark' ? 'light' : 'dark';
            document.documentElement.setAttribute('data-theme', next);
            localStorage.setItem('campusTheme', next);
            themeBtn.innerText = next === 'dark' ? '☀️' : '🌙';
        });
    }
}

// Sidebar Navigation
function initNavigation() {
    const items = document.querySelectorAll('.sidebar-item');
    const sections = document.querySelectorAll('.dashboard-section');

    items.forEach(item => {
        item.addEventListener('click', () => {
            const target = item.getAttribute('data-tab');
            items.forEach(i => i.classList.remove('active'));
            sections.forEach(s => s.classList.add('hidden'));

            item.classList.add('active');
            const targetEl = document.getElementById(target + 'Section');
            if (targetEl) targetEl.classList.remove('hidden');
        });
    });

    const logoutBtn = document.getElementById('logoutBtn');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', async () => {
            try {
                await signOut(auth);
                window.location.href = 'login.html';
            } catch (err) {
                console.log("Logged out locally");
                window.location.href = 'index.html';
            }
        });
    }
}

// Initialize Dashboard Data
function initDashboard() {
    // Attendance Actions
    const markPresentBtns = document.querySelectorAll('.mark-present');
    const markAbsentBtns = document.querySelectorAll('.mark-absent');

    markPresentBtns.forEach(btn => {
        btn.addEventListener('click', (e) => updateAttendance(e.target.dataset.subject, true));
    });

    markAbsentBtns.forEach(btn => {
        btn.addEventListener('click', (e) => updateAttendance(e.target.dataset.subject, false));
    });

    // Assignment Form
    const assignmentForm = document.getElementById('assignmentForm');
    if (assignmentForm) {
        assignmentForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const title = document.getElementById('assignTitle').value;
            const subject = document.getElementById('assignSubject').value;
            const dueDate = document.getElementById('assignDate').value;

            addAssignmentToList(title, subject, dueDate);
            assignmentForm.reset();
        });
    }

    // Notes Upload Form
    const notesForm = document.getElementById('notesForm');
    if (notesForm) {
        notesForm.addEventListener('submit', (e) => {
            e.preventDefault();
            const title = document.getElementById('noteTitle').value;
            const subject = document.getElementById('noteSubject').value;
            addNoteToList(title, subject);
            notesForm.reset();
        });
    }
}

function updateAttendance(subject, isPresent) {
    const row = document.querySelector(`[data-subject-row="${subject}"]`);
    if (!row) return;

    let totalEl = row.querySelector('.total-classes');
    let attendedEl = row.querySelector('.attended-classes');
    let percentEl = row.querySelector('.percent');

    let total = parseInt(totalEl.innerText) + 1;
    let attended = parseInt(attendedEl.innerText) + (isPresent ? 1 : 0);

    totalEl.innerText = total;
    attendedEl.innerText = attended;
    
    let percent = Math.round((attended / total) * 100);
    percentEl.innerText = percent + '%';
}

function addAssignmentToList(title, subject, dueDate) {
    const list = document.getElementById('assignmentList');
    if (!list) return;

    const card = document.createElement('div');
    card.className = 'card';
    card.innerHTML = `
        <div style="display: flex; justify-content: space-between; align-items: center;">
            <div>
                <h4 style="margin-bottom: 0.25rem;">${title}</h4>
                <p style="color: var(--text-muted); font-size: 0.85rem;">${subject} • Due: ${dueDate}</p>
            </div>
            <span style="background: rgba(245, 158, 11, 0.15); color: var(--accent); padding: 0.35rem 0.75rem; border-radius: 20px; font-size: 0.8rem; font-weight: 700;">Pending</span>
        </div>
    `;
    list.prepend(card);
}

function addNoteToList(title, subject) {
    const list = document.getElementById('notesGrid');
    if (!list) return;

    const card = document.createElement('div');
    card.className = 'card';
    card.innerHTML = `
        <h3>📄 ${title}</h3>
        <p style="color: var(--text-muted); font-size: 0.85rem; margin-top: 0.5rem;">Subject: ${subject}</p>
        <button class="btn btn-outline" style="margin-top: 1rem; width: 100%;">📥 Download PDF</button>
    `;
    list.prepend(card);
}
