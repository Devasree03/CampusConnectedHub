// Campus Connect Hub Admin JavaScript Engine

// Global State
const state = {
    token: localStorage.getItem('token'),
    user: localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null
};

// API Endpoint Base URL
const API_BASE = '';

// Check admin authentication
function checkAuth() {
    const isLoginPage = window.location.pathname.endsWith('admin-login.html');
    const isAdminRole = state.user && (state.user.role === 'ROLE_ADMIN' || state.user.role === 'ROLE_SUPER_ADMIN' || state.user.role === 'ROLE_DEPARTMENT_ADMIN');
    if (!state.token || !isAdminRole) {
        if (!isLoginPage) {
            window.location.href = 'admin-login.html';
        }
    } else {
        if (isLoginPage) {
            window.location.href = 'admin-dashboard.html';
        }
        updateAdminSidebar();
    }
}

function updateAdminSidebar() {
    const nameSpan = document.getElementById('sidebar-admin-name');
    if (nameSpan && state.user) {
        let roleBadge = 'Admin';
        if (state.user.role === 'ROLE_SUPER_ADMIN' || state.user.role === 'ROLE_ADMIN') {
            roleBadge = 'Super Admin';
        } else if (state.user.role === 'ROLE_DEPARTMENT_ADMIN') {
            roleBadge = `Dept Admin (${state.user.department || 'N/A'})`;
        }
        nameSpan.innerHTML = `${state.user.email} <br><span class="badge bg-gold text-dark mt-1">${roleBadge}</span>`;
    }

    // Hide Department Admin management for non-super admins
    const sideDeptLink = document.getElementById('side-link-dept-admins');
    if (sideDeptLink) {
        if (state.user && state.user.role !== 'ROLE_SUPER_ADMIN') {
            sideDeptLink.style.display = 'none';
        }
    }

    // Hide Event Approvals link for non-super admins
    const sideApprovalsLink = document.getElementById('side-link-event-approvals');
    if (sideApprovalsLink) {
        if (state.user && state.user.role !== 'ROLE_SUPER_ADMIN') {
            sideApprovalsLink.style.display = 'none';
        }
    }
}

// Basic Fetch wrapper with Auth header
async function apiCall(endpoint, method = 'GET', data = null) {
    const headers = {
        'Content-Type': 'application/json'
    };
    if (state.token) {
        headers['Authorization'] = `Bearer ${state.token}`;
    }

    const config = {
        method,
        headers
    };

    if (data) {
        config.body = JSON.stringify(data);
    }

    try {
        const response = await fetch(`${API_BASE}${endpoint}`, config);
        
        if (response.status === 204) {
            return true;
        }

        const result = await response.json();
        
        if (!response.ok) {
            throw new Error(result.message || 'Something went wrong');
        }
        return result;
    } catch (error) {
        showToast(error.message, 'danger');
        throw error;
    }
}

// Logout handler
function logoutAdmin() {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    state.token = null;
    state.user = null;
    window.location.href = 'admin-login.html';
}

// Format Datetime
function formatDateTime(isoString) {
    if (!isoString) return 'N/A';
    const options = { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' };
    return new Date(isoString).toLocaleDateString('en-US', options);
}

function formatDate(isoString) {
    if (!isoString) return 'N/A';
    const options = { day: 'numeric', month: 'short', year: 'numeric' };
    return new Date(isoString).toLocaleDateString('en-US', options);
}

// Toast notification helper
function showToast(message, type = 'success') {
    const toastEl = document.getElementById('app-toast');
    if (!toastEl) return;
    const toastMsg = document.getElementById('toast-message');
    toastEl.className = `toast align-items-center text-white border-0 bg-${type === 'success' ? 'success' : type === 'danger' ? 'danger' : 'info'}`;
    toastMsg.innerText = message;
    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

// Initialize Admin UI elements
document.addEventListener('DOMContentLoaded', () => {
    checkAuth();

    // Bind logout button
    const logoutBtn = document.getElementById('nav-logout');
    if (logoutBtn) {
        logoutBtn.addEventListener('click', (e) => {
            e.preventDefault();
            logoutAdmin();
        });
    }

    const path = window.location.pathname;
    if (path.endsWith('admin-dept-admins.html')) {
        initDeptAdminsPage();
    } else if (path.endsWith('admin-attendance.html')) {
        initAttendancePage();
    } else if (path.endsWith('admin-event-approvals.html')) {
        if (state.user && state.user.role !== 'ROLE_SUPER_ADMIN') {
            window.location.href = 'admin-dashboard.html';
            return;
        }
        initEventApprovalsPage();
    } else if (path.endsWith('admin-event-feedback.html')) {
        initEventFeedbackPage();
    }
});

// ==========================================
// 1. ADMIN LOGIN PAGE
// ==========================================
function initAdminLogin() {
    document.getElementById('form-login').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('login-email').value;
        const password = document.getElementById('login-password').value;

        try {
            const data = await apiCall('/api/auth/login', 'POST', { email, password });
            if (data.role !== 'ROLE_ADMIN' && data.role !== 'ROLE_SUPER_ADMIN' && data.role !== 'ROLE_DEPARTMENT_ADMIN') {
                showToast('Access denied: Unauthorized console credentials.', 'danger');
                return;
            }
            state.token = data.token;
            state.user = {
                id: data.userId,
                name: data.name,
                email: data.email,
                role: data.role,
                department: data.department
            };
            localStorage.setItem('token', data.token);
            localStorage.setItem('user', JSON.stringify(state.user));
            
            window.location.href = 'admin-dashboard.html';
        } catch (error) {
            console.error(error);
        }
    });
}

// ==========================================
// 2. ADMIN DASHBOARD PAGE
// ==========================================
async function initAdminDashboard() {
    const eventsTable = document.getElementById('recent-events-table');
    const announcementsTable = document.getElementById('recent-announcements-table');
    const opportunitiesTable = document.getElementById('recent-opportunities-table');
    const usersTable = document.getElementById('recent-users-table');

    if (eventsTable) eventsTable.innerHTML = '<tr><td colspan="4" class="text-center py-3"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';
    if (announcementsTable) announcementsTable.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-warning spinner-border-sm"></div></td></tr>';
    if (opportunitiesTable) opportunitiesTable.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-info spinner-border-sm"></div></td></tr>';
    if (usersTable) usersTable.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-secondary spinner-border-sm"></div></td></tr>';

    try {
        // Load stats
        const stats = await apiCall('/api/admin/dashboard/stats');
        document.getElementById('stat-admin-events').innerText = stats.totalEvents;
        document.getElementById('stat-admin-clubs').innerText = stats.totalClubs;
        document.getElementById('stat-admin-announcements').innerText = stats.totalAnnouncements;
        document.getElementById('stat-admin-opportunities').innerText = stats.totalOpportunities;
        document.getElementById('stat-admin-users').innerText = stats.totalUsers;
        document.getElementById('stat-admin-registrations').innerText = stats.totalEventRegistrations;
        document.getElementById('stat-admin-club-members').innerText = stats.totalClubMembers;

        // Load recent lists
        const recent = await apiCall('/api/admin/dashboard/recent');

        // Recent Events Table
        if (eventsTable) {
            eventsTable.innerHTML = '';
            if (recent.events.length === 0) {
                eventsTable.innerHTML = '<tr><td colspan="4" class="text-center text-muted">No events created.</td></tr>';
            } else {
                recent.events.forEach(e => {
                    eventsTable.innerHTML += `
                        <tr>
                            <td class="fw-semibold">${e.title}</td>
                            <td>${e.venue}</td>
                            <td>${formatDateTime(e.date)}</td>
                            <td><span class="badge bg-primary">${e.registrationCount}</span></td>
                        </tr>
                    `;
                });
            }
        }

        // Recent Announcements Table
        if (announcementsTable) {
            announcementsTable.innerHTML = '';
            if (recent.announcements.length === 0) {
                announcementsTable.innerHTML = '<tr><td colspan="3" class="text-center text-muted">No announcements.</td></tr>';
            } else {
                recent.announcements.forEach(a => {
                    announcementsTable.innerHTML += `
                        <tr>
                            <td class="fw-semibold">${a.title}</td>
                            <td><span class="category-tag tag-${a.category ? a.category.toLowerCase() : 'notice'}">${a.category || 'Circular'}</span></td>
                            <td>${formatDate(a.createdAt)}</td>
                        </tr>
                    `;
                });
            }
        }

        // Recent Opportunities Table
        if (opportunitiesTable) {
            opportunitiesTable.innerHTML = '';
            if (recent.opportunities.length === 0) {
                opportunitiesTable.innerHTML = '<tr><td colspan="3" class="text-center text-muted">No opportunities.</td></tr>';
            } else {
                recent.opportunities.forEach(o => {
                    let catClass = 'tag-placement';
                    if (o.category.toLowerCase() === 'hackathon') catClass = 'tag-hackathon';
                    else if (o.category.toLowerCase() === 'internship') catClass = 'tag-internship';
                    else if (o.category.toLowerCase() === 'competition') catClass = 'tag-competition';

                    opportunitiesTable.innerHTML += `
                        <tr>
                            <td class="fw-semibold">${o.title}</td>
                            <td><span class="category-tag ${catClass}">${o.category}</span></td>
                            <td class="text-danger fw-bold">${formatDate(o.deadline)}</td>
                        </tr>
                    `;
                });
            }
        }

        // Recent User Registrations Table
        if (usersTable) {
            usersTable.innerHTML = '';
            if (recent.users.length === 0) {
                usersTable.innerHTML = '<tr><td colspan="3" class="text-center text-muted">No registrations.</td></tr>';
            } else {
                recent.users.forEach(u => {
                    usersTable.innerHTML += `
                        <tr>
                            <td class="fw-semibold">${u.name}</td>
                            <td>${u.email}</td>
                            <td>${u.department || 'N/A'}</td>
                        </tr>
                    `;
                });
            }
        }

    } catch (e) {
        console.error("Dashboard loading error", e);
    }
}

// ==========================================
// 3. ADMIN EVENTS PAGE
// ==========================================
let currentEventsPage = 0;
let currentEventsSearch = '';
let currentEventsApprovalStatus = 'All';

async function initAdminEvents() {
    loadEventsTable();

    document.getElementById('btn-search-events').addEventListener('click', () => {
        currentEventsSearch = document.getElementById('search-events').value;
        currentEventsPage = 0;
        loadEventsTable();
    });

    document.getElementById('search-events').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentEventsSearch = document.getElementById('search-events').value;
            currentEventsPage = 0;
            loadEventsTable();
        }
    });

    const filterApproval = document.getElementById('filter-events-approval-status');
    if (filterApproval) {
        filterApproval.addEventListener('change', () => {
            currentEventsApprovalStatus = filterApproval.value;
            currentEventsPage = 0;
            loadEventsTable();
        });
    }

    document.getElementById('form-modal-event').onsubmit = handleEventSubmit;
}

async function loadEventsTable() {
    const tbody = document.getElementById('admin-events-table-body');
    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-3"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';
    
    try {
        let endpoint = `/api/admin/events?page=${currentEventsPage}&size=10`;
        if (currentEventsSearch) endpoint += `&search=${encodeURIComponent(currentEventsSearch)}`;
        if (currentEventsApprovalStatus && currentEventsApprovalStatus !== 'All') endpoint += `&approvalStatus=${encodeURIComponent(currentEventsApprovalStatus)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';
        
        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-3">No events found.</td></tr>';
            document.getElementById('events-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(e => {
            const availBadge = e.availableSeats > 0 
                ? `<span class="badge bg-success">${e.availableSeats} Available</span>`
                : `<span class="badge bg-danger">Full</span>`;

            let approvalBadge = '';
            if (e.approvalStatus === 'APPROVED') {
                approvalBadge = '<span class="badge bg-success">Approved</span>';
            } else if (e.approvalStatus === 'REJECTED') {
                approvalBadge = `
                    <span class="badge bg-danger d-block mb-1">Rejected</span>
                    <a href="#" class="small text-danger d-block" onclick="alert('Rejection Reason:\\n${(e.rejectionReason || 'No reason specified').replace(/'/g, "\\'")}'); return false;">
                        <i class="bi bi-info-circle"></i> Reason
                    </a>
                `;
            } else {
                approvalBadge = '<span class="badge bg-warning text-dark">Pending</span>';
            }

            const closeBtnText = e.closed ? '<i class="bi bi-unlock"></i> Open' : '<i class="bi bi-lock"></i> Close';
            const closeBtnClass = e.closed ? 'btn-outline-warning' : 'btn-outline-secondary';

            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${e.title}</td>
                    <td>${e.venue}</td>
                    <td class="small text-muted">${formatDateTime(e.date)}</td>
                    <td><span class="badge bg-gold text-dark">${e.department || 'General'}</span></td>
                    <td>
                        <div class="small">
                            <span class="fw-bold">Seats:</span> ${e.maxSeats} | 
                            <button class="btn btn-sm btn-link text-decoration-none fw-bold text-primary p-0" onclick="viewRegistrations(${e.id}, '${e.title.replace(/'/g, "\\'")}')">
                                Reg: ${e.registrationCount}
                            </button> | 
                            <span class="text-warning fw-bold">Wait: ${e.waitlistedCount}</span>
                        </div>
                        <div class="mt-1">${availBadge}</div>
                    </td>
                    <td>${approvalBadge}</td>
                    <td class="text-end">
                        <button class="btn ${closeBtnClass} btn-sm me-1" onclick="toggleEventClose(${e.id}, ${e.closed})" title="Toggle Event Closed Status">${closeBtnText}</button>
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editEventForm(${e.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteEventQuick(${e.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });

        renderPagination('events-pagination-container', data, (targetPage) => {
            currentEventsPage = targetPage;
            loadEventsTable();
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateEventModal() {
    document.getElementById('form-modal-event').reset();
    document.getElementById('modal-event-id').value = '';
    document.getElementById('modal-event-seats').value = '100';
    document.getElementById('modal-event-title').innerText = 'Create Campus Event';
    const modal = new bootstrap.Modal(document.getElementById('modal-event'));
    modal.show();
}

async function editEventForm(eventId) {
    try {
        const e = await apiCall(`/api/admin/events/${eventId}`);
        document.getElementById('modal-event-id').value = e.id;
        document.getElementById('modal-event-name').value = e.title;
        document.getElementById('modal-event-desc').value = e.description;
        
        // Format date string for datetime-local input
        const d = new Date(e.date);
        const formattedDate = d.toISOString().slice(0, 16);
        document.getElementById('modal-event-date').value = formattedDate;
        
        document.getElementById('modal-event-venue').value = e.venue;
        document.getElementById('modal-event-seats').value = e.maxSeats || 100;
        
        document.getElementById('modal-event-title').innerText = 'Update Event Details';
        const modal = new bootstrap.Modal(document.getElementById('modal-event'));
        modal.show();
    } catch (err) {
        console.error(err);
    }
}

async function handleEventSubmit(e) {
    e.preventDefault();
    const eventId = document.getElementById('modal-event-id').value;
    const title = document.getElementById('modal-event-name').value;
    const description = document.getElementById('modal-event-desc').value;
    const date = document.getElementById('modal-event-date').value;
    const venue = document.getElementById('modal-event-venue').value;
    const maxSeats = parseInt(document.getElementById('modal-event-seats').value) || 100;

    const payload = { title, description, date, venue, maxSeats };
    
    try {
        if (eventId) {
            await apiCall(`/api/admin/events/${eventId}`, 'PUT', payload);
            showToast('Event updated successfully!', 'success');
        } else {
            await apiCall('/api/admin/events', 'POST', payload);
            showToast('Event created successfully!', 'success');
        }
        
        // Hide modal
        const modalEl = document.getElementById('modal-event');
        bootstrap.Modal.getInstance(modalEl).hide();
        loadEventsTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteEventQuick(eventId) {
    if (confirm("Are you sure you want to delete this event? This will remove all student registrations.")) {
        try {
            await apiCall(`/api/admin/events/${eventId}`, 'DELETE');
            showToast('Event deleted successfully.', 'info');
            loadEventsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

let regEventId = null;
let regEventTitle = '';
let currentRegsPage = 0;
let currentRegsStatusFilter = 'ALL';

async function viewRegistrations(eventId, eventTitle) {
    regEventId = eventId;
    regEventTitle = eventTitle;
    currentRegsPage = 0;
    currentRegsStatusFilter = 'ALL';
    
    const filterAllRadio = document.getElementById('filter-reg-all');
    if (filterAllRadio) filterAllRadio.checked = true;

    document.getElementById('modal-regs-event-title').innerText = eventTitle;
    loadRegistrationsModalTable();
    
    const modal = new bootstrap.Modal(document.getElementById('modal-registrations'));
    modal.show();
}

function filterModalRegistrations(status) {
    currentRegsStatusFilter = status;
    currentRegsPage = 0;
    loadRegistrationsModalTable();
}

async function loadRegistrationsModalTable() {
    const tbody = document.getElementById('modal-regs-table-body');
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/events/${regEventId}/registrations?page=${currentRegsPage}&size=10`;
        if (currentRegsStatusFilter && currentRegsStatusFilter !== 'ALL') {
            endpoint += `&status=${encodeURIComponent(currentRegsStatusFilter)}`;
        }

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';
        
        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = `<tr><td colspan="5" class="text-center text-muted py-3">No participants found for filter '${currentRegsStatusFilter}'.</td></tr>`;
            document.getElementById('regs-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(u => {
            let statusBadge = '<span class="badge bg-secondary">REGISTERED</span>';
            if (u.status === 'REGISTERED') {
                statusBadge = '<span class="badge bg-success">REGISTERED</span>';
            } else if (u.status === 'WAITLISTED') {
                statusBadge = '<span class="badge bg-warning text-dark">WAITLISTED</span>';
            } else if (u.status === 'CANCELLED') {
                statusBadge = '<span class="badge bg-secondary">CANCELLED</span>';
            }

            tbody.innerHTML += `
                <tr>
                    <td class="fw-semibold">${u.name}</td>
                    <td>${u.email}</td>
                    <td class="small text-muted">${u.department || 'N/A'}</td>
                    <td class="small text-muted">${u.year || 'N/A'}</td>
                    <td>${statusBadge}</td>
                </tr>
            `;
        });

        renderPagination('regs-pagination-container', data, (targetPage) => {
            currentRegsPage = targetPage;
            loadRegistrationsModalTable();
        });
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 4. ADMIN CLUBS PAGE
// ==========================================
let currentClubsPage = 0;
let currentClubsSearch = '';

async function initAdminClubs() {
    loadClubsTable();

    document.getElementById('btn-search-clubs').addEventListener('click', () => {
        currentClubsSearch = document.getElementById('search-clubs').value;
        currentClubsPage = 0;
        loadClubsTable();
    });

    document.getElementById('search-clubs').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentClubsSearch = document.getElementById('search-clubs').value;
            currentClubsPage = 0;
            loadClubsTable();
        }
    });

    document.getElementById('form-modal-club').onsubmit = handleClubSubmit;
}

async function loadClubsTable() {
    const tbody = document.getElementById('admin-clubs-table-body');
    tbody.innerHTML = '<tr><td colspan="4" class="text-center py-3"><div class="spinner-border text-success spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/clubs?page=${currentClubsPage}&size=10`;
        if (currentClubsSearch) endpoint += `&search=${encodeURIComponent(currentClubsSearch)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">No clubs found.</td></tr>';
            document.getElementById('clubs-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(c => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${c.clubName}</td>
                    <td class="text-truncate" style="max-width: 250px;">${c.description}</td>
                    <td>
                        <button class="btn btn-sm btn-link text-decoration-none fw-bold text-success p-0" onclick="viewClubMembers(${c.id}, '${c.clubName.replace(/'/g, "\\'")}')">
                            <i class="bi bi-people-fill me-1"></i>${c.memberCount} Members
                        </button>
                    </td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editClubForm(${c.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteClubQuick(${c.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });

        renderPagination('clubs-pagination-container', data, (targetPage) => {
            currentClubsPage = targetPage;
            loadClubsTable();
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateClubModal() {
    document.getElementById('form-modal-club').reset();
    document.getElementById('modal-club-id').value = '';
    document.getElementById('modal-club-title').innerText = 'Create Campus Club';
    const modal = new bootstrap.Modal(document.getElementById('modal-club'));
    modal.show();
}

async function editClubForm(clubId) {
    try {
        const c = await apiCall(`/api/admin/clubs/${clubId}`);
        document.getElementById('modal-club-id').value = c.id;
        document.getElementById('modal-club-name').value = c.clubName;
        document.getElementById('modal-club-desc').value = c.description;

        document.getElementById('modal-club-title').innerText = 'Update Club Info';
        const modal = new bootstrap.Modal(document.getElementById('modal-club'));
        modal.show();
    } catch (err) {
        console.error(err);
    }
}

async function handleClubSubmit(e) {
    e.preventDefault();
    const clubId = document.getElementById('modal-club-id').value;
    const clubName = document.getElementById('modal-club-name').value;
    const description = document.getElementById('modal-club-desc').value;

    const payload = { clubName, description };

    try {
        if (clubId) {
            await apiCall(`/api/admin/clubs/${clubId}`, 'PUT', payload);
            showToast('Club updated successfully!', 'success');
        } else {
            await apiCall('/api/admin/clubs', 'POST', payload);
            showToast('Club created successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-club');
        bootstrap.Modal.getInstance(modalEl).hide();
        loadClubsTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteClubQuick(clubId) {
    if (confirm("Are you sure you want to delete this club? This will drop all memberships.")) {
        try {
            await apiCall(`/api/admin/clubs/${clubId}`, 'DELETE');
            showToast('Club deleted.', 'info');
            loadClubsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

let activeClubId = null;
let activeClubTitle = '';
let currentMembersPage = 0;

async function viewClubMembers(clubId, clubName) {
    activeClubId = clubId;
    activeClubTitle = clubName;
    currentMembersPage = 0;

    document.getElementById('modal-members-club-title').innerText = clubName;
    loadClubMembersModalTable();

    const modal = new bootstrap.Modal(document.getElementById('modal-club-members'));
    modal.show();
}

async function loadClubMembersModalTable() {
    const tbody = document.getElementById('modal-members-table-body');
    tbody.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-success spinner-border-sm"></div></td></tr>';

    try {
        const data = await apiCall(`/api/admin/clubs/${activeClubId}/members?page=${currentMembersPage}&size=5`);
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted">No students in this club.</td></tr>';
            document.getElementById('members-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(u => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-semibold">${u.name}</td>
                    <td>${u.email}</td>
                    <td class="small text-muted">${u.department || 'N/A'}</td>
                </tr>
            `;
        });

        renderPagination('members-pagination-container', data, (targetPage) => {
            currentMembersPage = targetPage;
            loadClubMembersModalTable();
        });
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 5. ADMIN ANNOUNCEMENT PAGE
// ==========================================
let currentAnnouncementsPage = 0;
let currentAnnouncementsSearch = '';

async function initAdminAnnouncements() {
    loadAnnouncementsTable();

    document.getElementById('btn-search-announcements').addEventListener('click', () => {
        currentAnnouncementsSearch = document.getElementById('search-announcements').value;
        currentAnnouncementsPage = 0;
        loadAnnouncementsTable();
    });

    document.getElementById('search-announcements').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentAnnouncementsSearch = document.getElementById('search-announcements').value;
            currentAnnouncementsPage = 0;
            loadAnnouncementsTable();
        }
    });

    document.getElementById('form-modal-announcement').onsubmit = handleAnnouncementSubmit;
}

async function loadAnnouncementsTable() {
    const tbody = document.getElementById('admin-announcements-table-body');
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3"><div class="spinner-border text-warning spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/announcements?page=${currentAnnouncementsPage}&size=10`;
        if (currentAnnouncementsSearch) endpoint += `&search=${encodeURIComponent(currentAnnouncementsSearch)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No announcements found.</td></tr>';
            document.getElementById('announcements-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(a => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${a.title}</td>
                    <td><span class="category-tag tag-${a.category ? a.category.toLowerCase() : 'notice'}">${a.category || 'Circular'}</span></td>
                    <td class="small text-muted">${formatDate(a.createdAt)}</td>
                    <td>${a.createdByName || 'System'}</td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editAnnouncementForm(${a.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteAnnouncementQuick(${a.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });

        renderPagination('announcements-pagination-container', data, (targetPage) => {
            currentAnnouncementsPage = targetPage;
            loadAnnouncementsTable();
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateAnnouncementModal() {
    document.getElementById('form-modal-announcement').reset();
    document.getElementById('modal-announcement-id').value = '';
    document.getElementById('modal-announcement-title').innerText = 'Post Announcement Notice';
    const modal = new bootstrap.Modal(document.getElementById('modal-announcement'));
    modal.show();
}

async function editAnnouncementForm(annId) {
    try {
        const a = await apiCall(`/api/admin/announcements/${annId}`);
        document.getElementById('modal-announcement-id').value = a.id;
        document.getElementById('modal-announcement-name').value = a.title;
        document.getElementById('modal-announcement-cat').value = a.category || 'Circular';
        document.getElementById('modal-announcement-msg').value = a.message;

        document.getElementById('modal-announcement-title').innerText = 'Edit Bulletin details';
        const modal = new bootstrap.Modal(document.getElementById('modal-announcement'));
        modal.show();
    } catch (err) {
        console.error(err);
    }
}

async function handleAnnouncementSubmit(e) {
    e.preventDefault();
    const annId = document.getElementById('modal-announcement-id').value;
    const title = document.getElementById('modal-announcement-name').value;
    const category = document.getElementById('modal-announcement-cat').value;
    const message = document.getElementById('modal-announcement-msg').value;

    const payload = { title, category, message };

    try {
        if (annId) {
            await apiCall(`/api/admin/announcements/${annId}`, 'PUT', payload);
            showToast('Announcement updated successfully!', 'success');
        } else {
            await apiCall('/api/admin/announcements', 'POST', payload);
            showToast('Announcement posted successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-announcement');
        bootstrap.Modal.getInstance(modalEl).hide();
        loadAnnouncementsTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteAnnouncementQuick(annId) {
    if (confirm("Are you sure you want to delete this notice?")) {
        try {
            await apiCall(`/api/admin/announcements/${annId}`, 'DELETE');
            showToast('Announcement deleted.', 'info');
            loadAnnouncementsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// 6. ADMIN OPPORTUNITIES PAGE
// ==========================================
let currentOpportunitiesPage = 0;
let currentOpportunitiesSearch = '';
let currentOpportunitiesCategory = 'All';

async function initAdminOpportunities() {
    loadOpportunitiesTable();

    document.getElementById('btn-search-opportunities').addEventListener('click', () => {
        currentOpportunitiesSearch = document.getElementById('search-opportunities').value;
        currentOpportunitiesCategory = document.getElementById('filter-opportunity-cat').value;
        currentOpportunitiesPage = 0;
        loadOpportunitiesTable();
    });

    document.getElementById('search-opportunities').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentOpportunitiesSearch = document.getElementById('search-opportunities').value;
            currentOpportunitiesCategory = document.getElementById('filter-opportunity-cat').value;
            currentOpportunitiesPage = 0;
            loadOpportunitiesTable();
        }
    });

    document.getElementById('filter-opportunity-cat').addEventListener('change', () => {
        currentOpportunitiesSearch = document.getElementById('search-opportunities').value;
        currentOpportunitiesCategory = document.getElementById('filter-opportunity-cat').value;
        currentOpportunitiesPage = 0;
        loadOpportunitiesTable();
    });

    document.getElementById('form-modal-opportunity').onsubmit = handleOpportunitySubmit;
}

async function loadOpportunitiesTable() {
    const tbody = document.getElementById('admin-opportunities-table-body');
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3"><div class="spinner-border text-info spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/opportunities?page=${currentOpportunitiesPage}&size=10`;
        if (currentOpportunitiesCategory && currentOpportunitiesCategory !== 'All') {
            endpoint += `&category=${currentOpportunitiesCategory}`;
        }
        if (currentOpportunitiesSearch) {
            endpoint += `&search=${encodeURIComponent(currentOpportunitiesSearch)}`;
        }

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No opportunities found.</td></tr>';
            document.getElementById('opportunities-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(o => {
            let catTag = o.category.toLowerCase();
            let catClass = 'tag-placement';
            if (catTag === 'hackathon') catClass = 'tag-hackathon';
            else if (catTag === 'internship') catClass = 'tag-internship';
            else if (catTag === 'competition') catClass = 'tag-competition';

            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${o.title}</td>
                    <td><span class="category-tag ${catClass}">${o.category}</span></td>
                    <td class="small text-danger fw-bold">${formatDate(o.deadline)}</td>
                    <td>${o.createdByName || 'System'}</td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editOpportunityForm(${o.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteOpportunityQuick(${o.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });

        renderPagination('opportunities-pagination-container', data, (targetPage) => {
            currentOpportunitiesPage = targetPage;
            loadOpportunitiesTable();
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateOpportunityModal() {
    document.getElementById('form-modal-opportunity').reset();
    document.getElementById('modal-opportunity-id').value = '';
    document.getElementById('modal-opportunity-title').innerText = 'Create Career Opportunity';
    const modal = new bootstrap.Modal(document.getElementById('modal-opportunity'));
    modal.show();
}

async function editOpportunityForm(oppId) {
    try {
        const o = await apiCall(`/api/admin/opportunities/${oppId}`);
        document.getElementById('modal-opportunity-id').value = o.id;
        document.getElementById('modal-opportunity-name').value = o.title;
        document.getElementById('modal-opportunity-cat').value = o.category;
        document.getElementById('modal-opportunity-date').value = o.deadline;
        document.getElementById('modal-opportunity-desc').value = o.description;

        document.getElementById('modal-opportunity-title').innerText = 'Edit Opportunity Details';
        const modal = new bootstrap.Modal(document.getElementById('modal-opportunity'));
        modal.show();
    } catch (err) {
        console.error(err);
    }
}

async function handleOpportunitySubmit(e) {
    e.preventDefault();
    const oppId = document.getElementById('modal-opportunity-id').value;
    const title = document.getElementById('modal-opportunity-name').value;
    const category = document.getElementById('modal-opportunity-cat').value;
    const deadline = document.getElementById('modal-opportunity-date').value;
    const description = document.getElementById('modal-opportunity-desc').value;

    const payload = { title, category, deadline, description };

    try {
        if (oppId) {
            await apiCall(`/api/admin/opportunities/${oppId}`, 'PUT', payload);
            showToast('Opportunity updated successfully!', 'success');
        } else {
            await apiCall('/api/admin/opportunities', 'POST', payload);
            showToast('Opportunity posted successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-opportunity');
        bootstrap.Modal.getInstance(modalEl).hide();
        loadOpportunitiesTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteOpportunityQuick(oppId) {
    if (confirm("Are you sure you want to remove this opportunity?")) {
        try {
            await apiCall(`/api/admin/opportunities/${oppId}`, 'DELETE');
            showToast('Opportunity removed.', 'info');
            loadOpportunitiesTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// 7. ADMIN USER MANAGEMENT PAGE
// ==========================================
let currentUsersPage = 0;
let currentUsersSearch = '';
let currentUsersRole = 'All';
let currentUsersStatus = 'All';

async function initAdminUsers() {
    loadUsersTable();

    document.getElementById('btn-search-users').addEventListener('click', () => {
        currentUsersSearch = document.getElementById('search-users').value;
        currentUsersRole = document.getElementById('filter-users-role').value;
        currentUsersStatus = document.getElementById('filter-users-status').value;
        currentUsersPage = 0;
        loadUsersTable();
    });

    document.getElementById('search-users').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') {
            currentUsersSearch = document.getElementById('search-users').value;
            currentUsersRole = document.getElementById('filter-users-role').value;
            currentUsersStatus = document.getElementById('filter-users-status').value;
            currentUsersPage = 0;
            loadUsersTable();
        }
    });

    document.getElementById('filter-users-role').addEventListener('change', () => {
        currentUsersSearch = document.getElementById('search-users').value;
        currentUsersRole = document.getElementById('filter-users-role').value;
        currentUsersStatus = document.getElementById('filter-users-status').value;
        currentUsersPage = 0;
        loadUsersTable();
    });

    document.getElementById('filter-users-status').addEventListener('change', () => {
        currentUsersSearch = document.getElementById('search-users').value;
        currentUsersRole = document.getElementById('filter-users-role').value;
        currentUsersStatus = document.getElementById('filter-users-status').value;
        currentUsersPage = 0;
        loadUsersTable();
    });
}

async function loadUsersTable() {
    const tbody = document.getElementById('admin-users-table-body');
    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-3"><div class="spinner-border text-secondary spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/users?page=${currentUsersPage}&size=15`;
        if (currentUsersSearch) endpoint += `&search=${encodeURIComponent(currentUsersSearch)}`;
        if (currentUsersRole && currentUsersRole !== 'All') endpoint += `&role=${currentUsersRole}`;
        if (currentUsersStatus && currentUsersStatus !== 'All') {
            endpoint += `&enabled=${currentUsersStatus === 'Active'}`;
        }

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center text-muted py-3">No users found matching filters.</td></tr>';
            document.getElementById('users-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(u => {
            // Self administration constraints
            const isSelf = u.email === state.user.email;
            
            let statusBadge = '';
            let statusBtn = '';
            if (u.enabled) {
                statusBadge = '<span class="badge bg-success">Active</span>';
                statusBtn = `<button class="btn btn-outline-warning btn-sm me-1" onclick="toggleUserStatus(${u.id}, false)" ${isSelf ? 'disabled' : ''} title="Disable User"><i class="bi bi-person-x-fill"></i> Disable</button>`;
            } else {
                statusBadge = '<span class="badge bg-danger">Disabled</span>';
                statusBtn = `<button class="btn btn-outline-success btn-sm me-1" onclick="toggleUserStatus(${u.id}, true)" ${isSelf ? 'disabled' : ''} title="Enable User"><i class="bi bi-person-check-fill"></i> Enable</button>`;
            }

            let roleChangeSelect = `
                <select class="form-select form-select-sm d-inline-block w-auto" onchange="changeUserRole(${u.id}, this.value)" ${isSelf ? 'disabled' : ''}>
                    <option value="ROLE_STUDENT" ${u.role === 'ROLE_STUDENT' ? 'selected' : ''}>Student</option>
                    <option value="ROLE_ADMIN" ${u.role === 'ROLE_ADMIN' ? 'selected' : ''}>Admin</option>
                </select>
            `;

            let deleteBtn = `<button class="btn btn-outline-danger btn-sm" onclick="deleteUser(${u.id})" ${isSelf ? 'disabled' : ''} title="Delete User"><i class="bi bi-trash"></i></button>`;

            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold">${u.name}</td>
                    <td>${u.email}</td>
                    <td class="small text-muted">${u.department || 'N/A'}</td>
                    <td>${roleChangeSelect}</td>
                    <td>${statusBadge}</td>
                    <td>${formatDate(u.createdAt)}</td>
                    <td class="text-end">
                        <div class="d-inline-flex">
                            ${statusBtn}
                            ${deleteBtn}
                        </div>
                    </td>
                </tr>
            `;
        });

        renderPagination('users-pagination-container', data, (targetPage) => {
            currentUsersPage = targetPage;
            loadUsersTable();
        });
    } catch (err) {
        console.error(err);
    }
}

async function toggleUserStatus(userId, enabled) {
    try {
        await apiCall(`/api/admin/users/${userId}/status`, 'PUT', { enabled });
        showToast(`User account status updated.`, 'success');
        loadUsersTable();
    } catch (err) {
        console.error(err);
    }
}

async function changeUserRole(userId, role) {
    try {
        await apiCall(`/api/admin/users/${userId}/role`, 'PUT', { role });
        showToast(`User role successfully changed to ${role.replace('ROLE_', '')}.`, 'success');
        loadUsersTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteUser(userId) {
    if (confirm("Are you sure you want to delete this user? All their event registrations and club memberships will be permanently lost.")) {
        try {
            await apiCall(`/api/admin/users/${userId}`, 'DELETE');
            showToast('User has been removed from database.', 'info');
            loadUsersTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// UNIVERSAL PAGINATION LAYOUT MAKER
// ==========================================
function renderPagination(containerId, pageData, onPageClick) {
    const container = document.getElementById(containerId);
    if (!container) return;
    container.innerHTML = '';

    if (!pageData || pageData.totalElements === 0) {
        return;
    }

    const startRecord = (pageData.number * pageData.size) + 1;
    const endRecord = Math.min((pageData.number + 1) * pageData.size, pageData.totalElements);

    let html = `
        <div class="d-flex flex-column flex-sm-row justify-content-between align-items-center w-100 gap-3">
            <div class="text-muted small fw-semibold">
                Showing ${startRecord}–${endRecord} of ${pageData.totalElements} records
            </div>
    `;

    if (pageData.totalPages > 1) {
        html += `<nav aria-label="Page navigation"><ul class="pagination mb-0">`;

        // Previous Page
        html += `
            <li class="page-item ${pageData.first ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-admin-page-prev"><i class="bi bi-chevron-left"></i> Previous</a>
            </li>
        `;

        for (let i = 0; i < pageData.totalPages; i++) {
            html += `
                <li class="page-item ${pageData.number === i ? 'active' : ''}">
                    <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-admin-page-num-${i}">${i + 1}</a>
                </li>
            `;
        }

        // Next Page
        html += `
            <li class="page-item ${pageData.last ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-admin-page-next">Next <i class="bi bi-chevron-right"></i></a>
            </li>
        `;

        html += `</ul></nav>`;
    }

    html += `</div>`;
    container.innerHTML = html;

    // Attach click events safely
    if (pageData.totalPages > 1) {
        if (!pageData.first) {
            const prevBtn = document.getElementById(`${containerId}-admin-page-prev`);
            if (prevBtn) prevBtn.addEventListener('click', () => onPageClick(pageData.number - 1));
        }
        if (!pageData.last) {
            const nextBtn = document.getElementById(`${containerId}-admin-page-next`);
            if (nextBtn) nextBtn.addEventListener('click', () => onPageClick(pageData.number + 1));
        }
        for (let i = 0; i < pageData.totalPages; i++) {
            const numBtn = document.getElementById(`${containerId}-admin-page-num-${i}`);
            if (numBtn) numBtn.addEventListener('click', () => onPageClick(i));
        }
    }
}

// ==========================================
// DEPARTMENT ADMIN MANAGEMENT PAGE
// ==========================================
let currentDeptAdminPage = 0;
let currentDeptAdminSearch = '';
let currentDeptAdminDept = 'All';

function initDeptAdminsPage() {
    loadDeptAdminsTable();

    const searchInput = document.getElementById('search-dept-admins');
    const btnSearch = document.getElementById('btn-search-dept-admins');
    const filterDept = document.getElementById('filter-dept-admin-dept');
    const form = document.getElementById('form-dept-admin');

    if (searchInput) {
        searchInput.addEventListener('input', debounce(() => {
            currentDeptAdminSearch = searchInput.value;
            currentDeptAdminPage = 0;
            loadDeptAdminsTable();
        }, 300));
    }

    if (btnSearch) {
        btnSearch.addEventListener('click', () => {
            currentDeptAdminSearch = searchInput ? searchInput.value : '';
            currentDeptAdminPage = 0;
            loadDeptAdminsTable();
        });
    }

    if (filterDept) {
        filterDept.addEventListener('change', () => {
            currentDeptAdminDept = filterDept.value;
            currentDeptAdminPage = 0;
            loadDeptAdminsTable();
        });
    }

    if (form) {
        form.addEventListener('submit', handleSaveDeptAdmin);
    }

    const promoteSearchInput = document.getElementById('search-promote-users');
    const btnSearchPromote = document.getElementById('btn-search-promote-users');

    if (promoteSearchInput) {
        promoteSearchInput.addEventListener('input', debounce(() => {
            currentPromoteSearch = promoteSearchInput.value;
            currentPromotePage = 0;
            loadPromoteUsersTable();
        }, 300));
    }

    if (btnSearchPromote) {
        btnSearchPromote.addEventListener('click', () => {
            currentPromoteSearch = promoteSearchInput ? promoteSearchInput.value : '';
            currentPromotePage = 0;
            loadPromoteUsersTable();
        });
    }
}

async function loadDeptAdminsTable() {
    const tbody = document.getElementById('tbl-dept-admins-body');
    if (!tbody) return;

    tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4"><div class="spinner-border text-primary"></div></td></tr>`;

    try {
        let endpoint = `/api/admin/department-admins?page=${currentDeptAdminPage}&size=10`;
        if (currentDeptAdminSearch) endpoint += `&search=${encodeURIComponent(currentDeptAdminSearch)}`;
        if (currentDeptAdminDept && currentDeptAdminDept !== 'All') endpoint += `&department=${encodeURIComponent(currentDeptAdminDept)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = `<tr><td colspan="7" class="text-center py-4 text-muted">No Department Admins found.</td></tr>`;
            const container = document.getElementById('dept-admins-pagination-container');
            if (container) container.innerHTML = '';
            return;
        }

        data.content.forEach(adm => {
            const statusBadge = adm.enabled 
                ? `<span class="badge bg-success">Active</span>`
                : `<span class="badge bg-danger">Disabled</span>`;

            tbody.innerHTML += `
                <tr>
                    <td class="ps-4 fw-bold">#${adm.id}</td>
                    <td class="fw-semibold">${adm.name}</td>
                    <td>${adm.email}</td>
                    <td><span class="badge bg-gold text-dark">${adm.department || 'N/A'}</span></td>
                    <td><span class="badge bg-dark">Dept Admin</span></td>
                    <td>${statusBadge}</td>
                    <td class="text-end pe-4">
                        <button class="btn btn-sm btn-outline-warning me-1" onclick="demoteDeptAdmin(${adm.id})"><i class="bi bi-person-down"></i> Demote</button>
                        <button class="btn btn-sm btn-outline-primary me-1" onclick="openEditDeptAdminModal(${adm.id})"><i class="bi bi-pencil"></i> Edit</button>
                        <button class="btn btn-sm btn-outline-danger" onclick="deleteDeptAdmin(${adm.id})"><i class="bi bi-trash"></i> Delete</button>
                    </td>
                </tr>
            `;
        });

        renderPagination('dept-admins-pagination-container', data, (targetPage) => {
            currentDeptAdminPage = targetPage;
            loadDeptAdminsTable();
        });

    } catch (err) {
        console.error(err);
    }
}

function openAddDeptAdminModal() {
    document.getElementById('modal-dept-admin-title').innerText = 'Add Department Admin';
    document.getElementById('dept-admin-id').value = '';
    document.getElementById('dept-admin-name').value = '';
    document.getElementById('dept-admin-email').value = '';
    document.getElementById('dept-admin-password').value = '';
    document.getElementById('dept-admin-password').required = true;
    document.getElementById('dept-admin-pass-label').innerHTML = 'Password <span class="text-danger">*</span>';
    document.getElementById('dept-admin-pass-help').classList.add('d-none');
    document.getElementById('dept-admin-department').value = '';
    document.getElementById('dept-admin-status').value = 'true';
}

async function openEditDeptAdminModal(id) {
    try {
        const adm = await apiCall(`/api/admin/department-admins/${id}`);
        document.getElementById('modal-dept-admin-title').innerText = 'Edit Department Admin';
        document.getElementById('dept-admin-id').value = adm.id;
        document.getElementById('dept-admin-name').value = adm.name;
        document.getElementById('dept-admin-email').value = adm.email;
        document.getElementById('dept-admin-password').value = '';
        document.getElementById('dept-admin-password').required = false;
        document.getElementById('dept-admin-pass-label').innerHTML = 'Password';
        document.getElementById('dept-admin-pass-help').classList.remove('d-none');
        document.getElementById('dept-admin-department').value = adm.department || '';
        document.getElementById('dept-admin-status').value = adm.enabled ? 'true' : 'false';

        const modalEl = document.getElementById('modal-dept-admin');
        const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
        modal.show();
    } catch (err) {
        console.error(err);
    }
}

async function handleSaveDeptAdmin(e) {
    e.preventDefault();
    const id = document.getElementById('dept-admin-id').value;
    const name = document.getElementById('dept-admin-name').value.trim();
    const email = document.getElementById('dept-admin-email').value.trim();
    const password = document.getElementById('dept-admin-password').value;
    const department = document.getElementById('dept-admin-department').value;
    const enabled = document.getElementById('dept-admin-status').value === 'true';

    const payload = { name, email, password, department, enabled };

    try {
        if (id) {
            await apiCall(`/api/admin/department-admins/${id}`, 'PUT', payload);
            showToast('Department Admin updated successfully!', 'success');
        } else {
            await apiCall('/api/admin/department-admins', 'POST', payload);
            showToast('Department Admin created successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-dept-admin');
        const modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.hide();

        loadDeptAdminsTable();
    } catch (err) {
        console.error(err);
    }
}

async function deleteDeptAdmin(id) {
    if (confirm("Are you sure you want to delete this Department Admin account?")) {
        try {
            await apiCall(`/api/admin/department-admins/${id}`, 'DELETE');
            showToast('Department Admin deleted.', 'info');
            loadDeptAdminsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

let currentPromoteSearch = '';
let currentPromotePage = 0;
let selectedUserIdForPromotion = null;

function openPromoteUserModal() {
    currentPromoteSearch = '';
    currentPromotePage = 0;
    selectedUserIdForPromotion = null;
    const searchInput = document.getElementById('search-promote-users');
    if (searchInput) searchInput.value = '';
    const deptSelect = document.getElementById('promote-user-department');
    if (deptSelect) deptSelect.value = '';
    loadPromoteUsersTable();
}

async function loadPromoteUsersTable() {
    const tbody = document.getElementById('tbl-promote-users-body');
    if (!tbody) return;

    tbody.innerHTML = `<tr><td colspan="4" class="text-center py-4"><div class="spinner-border text-primary"></div></td></tr>`;

    try {
        let endpoint = `/api/admin/department-admins/eligible-users?page=${currentPromotePage}&size=5`;
        if (currentPromoteSearch) endpoint += `&search=${encodeURIComponent(currentPromoteSearch)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = `<tr><td colspan="4" class="text-center py-4 text-muted">No eligible users found.</td></tr>`;
            const container = document.getElementById('promote-users-pagination-container');
            if (container) container.innerHTML = '';
            return;
        }

        data.content.forEach(u => {
            tbody.innerHTML += `
                <tr>
                    <td>
                        <input class="form-check-input" type="radio" name="promoteUserRadio" id="radio-user-${u.id}" value="${u.id}" onchange="selectedUserIdForPromotion = ${u.id}">
                    </td>
                    <td class="fw-semibold">${u.name}</td>
                    <td>${u.email}</td>
                    <td><span class="badge bg-secondary">${u.role.replace('ROLE_', '')}</span></td>
                </tr>
            `;
        });

        renderPagination('promote-users-pagination-container', data, (targetPage) => {
            currentPromotePage = targetPage;
            loadPromoteUsersTable();
        });

    } catch (err) {
        console.error(err);
    }
}

async function submitPromoteUser() {
    if (!selectedUserIdForPromotion) {
        alert("Please select a user to promote.");
        return;
    }
    const department = document.getElementById('promote-user-department').value;
    if (!department) {
        alert("Please select a department.");
        return;
    }

    try {
        await apiCall(`/api/admin/department-admins/promote/${selectedUserIdForPromotion}?department=${encodeURIComponent(department)}`, 'POST');
        showToast('User promoted to Department Admin successfully!', 'success');
        
        const modalEl = document.getElementById('modal-promote-user');
        const modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.hide();
        
        loadDeptAdminsTable();
    } catch (err) {
        console.error(err);
    }
}

async function demoteDeptAdmin(id) {
    if (confirm("Are you sure you want to demote this Department Admin back to a student?")) {
        try {
            await apiCall(`/api/admin/department-admins/demote/${id}`, 'POST');
            showToast('User demoted to student successfully.', 'success');
            loadDeptAdminsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// ATTENDANCE MANAGEMENT PAGE
// ==========================================
let currentSelectedEventId = null;
let currentEventAttendanceData = [];

async function initAttendancePage() {
    await populateAttendanceEventsDropdown();

    const selectEl = document.getElementById('select-attendance-event');
    const searchInput = document.getElementById('search-attendance-student');

    if (selectEl) {
        selectEl.addEventListener('change', (e) => {
            currentSelectedEventId = e.target.value;
            loadEventAttendance(currentSelectedEventId);
        });
    }

    if (searchInput) {
        searchInput.addEventListener('input', () => {
            renderAttendanceStudentsTable();
        });
    }
}

async function populateAttendanceEventsDropdown() {
    const selectEl = document.getElementById('select-attendance-event');
    if (!selectEl) return;

    try {
        const data = await apiCall('/api/admin/attendance/events?page=0&size=100');
        selectEl.innerHTML = '<option value="" disabled selected>-- Select an Event --</option>';

        if (!data.content || data.content.length === 0) {
            selectEl.innerHTML = '<option value="" disabled>No events available</option>';
            return;
        }

        data.content.forEach(ev => {
            selectEl.innerHTML += `<option value="${ev.eventId}">${ev.eventTitle} (${formatDate(ev.eventDate)} - ${ev.department || 'General'}) [Reg: ${ev.totalRegistered}]</option>`;
        });

        // Auto select first event if available
        if (data.content.length > 0) {
            selectEl.value = data.content[0].eventId;
            currentSelectedEventId = data.content[0].eventId;
            loadEventAttendance(currentSelectedEventId);
        }
    } catch (err) {
        console.error(err);
    }
}

async function loadEventAttendance(eventId) {
    const tbody = document.getElementById('tbl-attendance-body');
    const statsRow = document.getElementById('attendance-stats-row');
    const bulkActions = document.getElementById('bulk-attendance-actions');
    if (!tbody) return;

    tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4"><div class="spinner-border text-primary"></div></td></tr>`;

    try {
        // Load summary metrics
        const summary = await apiCall(`/api/admin/attendance/events/${eventId}/summary`);
        document.getElementById('metric-registered').innerText = summary.totalRegistered;
        document.getElementById('metric-present').innerText = summary.totalPresent;
        document.getElementById('metric-absent').innerText = summary.totalAbsent;
        document.getElementById('metric-unmarked').innerText = summary.totalUnmarked;
        if (statsRow) statsRow.style.display = 'flex';
        if (bulkActions) bulkActions.style.display = summary.totalRegistered > 0 ? 'flex' : 'none';

        // Load registered students attendance list
        currentEventAttendanceData = await apiCall(`/api/admin/attendance/events/${eventId}`);
        renderAttendanceStudentsTable();

    } catch (err) {
        console.error(err);
    }
}

function renderAttendanceStudentsTable() {
    const tbody = document.getElementById('tbl-attendance-body');
    const searchInput = document.getElementById('search-attendance-student');
    const filterText = searchInput ? searchInput.value.toLowerCase().trim() : '';

    if (!tbody) return;
    tbody.innerHTML = '';

    const filtered = currentEventAttendanceData.filter(st => {
        if (!filterText) return true;
        return (st.studentName && st.studentName.toLowerCase().includes(filterText)) ||
               (st.registerNumber && st.registerNumber.toLowerCase().includes(filterText)) ||
               (st.department && st.department.toLowerCase().includes(filterText));
    });

    if (filtered.length === 0) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-center py-4 text-muted">No registered students found.</td></tr>`;
        return;
    }

    filtered.forEach((st, idx) => {
        let statusBadge = '<span class="badge bg-secondary">Unmarked</span>';
        if (st.status === 'PRESENT') {
            statusBadge = '<span class="badge bg-success"><i class="bi bi-check-circle me-1"></i>Present</span>';
        } else if (st.status === 'ABSENT') {
            statusBadge = '<span class="badge bg-danger"><i class="bi bi-x-circle me-1"></i>Absent</span>';
        }

        const markedDetail = st.markedByName 
            ? `<small class="text-muted">${st.markedByName}<br>${formatDateTime(st.markedAt)}</small>`
            : `<small class="text-muted">-</small>`;

        tbody.innerHTML += `
            <tr>
                <td class="ps-4 fw-bold">${idx + 1}</td>
                <td class="fw-semibold">${st.studentName}</td>
                <td><span class="badge bg-light text-dark font-monospace">${st.registerNumber || 'N/A'}</span></td>
                <td>${st.department || 'N/A'}</td>
                <td>${st.year || 'N/A'}</td>
                <td>${statusBadge}</td>
                <td>${markedDetail}</td>
                <td class="text-end pe-4">
                    <button class="btn btn-sm ${st.status === 'PRESENT' ? 'btn-success' : 'btn-outline-success'} me-1" 
                            onclick="markStudentAttendance(${st.eventId}, ${st.studentId}, 'PRESENT')" title="Mark Present">
                        <i class="bi bi-check-lg me-1"></i> Present
                    </button>
                    <button class="btn btn-sm ${st.status === 'ABSENT' ? 'btn-danger' : 'btn-outline-danger'}" 
                            onclick="markStudentAttendance(${st.eventId}, ${st.studentId}, 'ABSENT')" title="Mark Absent">
                        <i class="bi bi-x-lg me-1"></i> Absent
                    </button>
                </td>
            </tr>
        `;
    });
}

async function markStudentAttendance(eventId, studentId, status) {
    try {
        await apiCall('/api/admin/attendance/mark', 'POST', { eventId, studentId, status });
        showToast(`Attendance marked as ${status}.`, 'success');
        loadEventAttendance(eventId);
    } catch (err) {
        console.error(err);
    }
}

async function markAllAttendance(status) {
    if (!currentSelectedEventId || currentEventAttendanceData.length === 0) return;
    if (confirm(`Are you sure you want to mark all ${currentEventAttendanceData.length} registered students as ${status}?`)) {
        try {
            const studentIds = currentEventAttendanceData.map(s => s.studentId);
            await apiCall('/api/admin/attendance/mark-bulk', 'POST', {
                eventId: currentSelectedEventId,
                studentIds,
                status
            });
            showToast(`All registered students marked as ${status}.`, 'success');
            loadEventAttendance(currentSelectedEventId);
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// 10. EVENT APPROVAL PAGE
// ==========================================
let currentApprovalSearch = '';
let currentApprovalStatus = 'PENDING';
let currentApprovalPage = 0;

function initEventApprovalsPage() {
    loadApprovalEventsTable();

    const searchInput = document.getElementById('search-approval-events');
    const btnSearch = document.getElementById('btn-search-approval-events');
    const filterStatus = document.getElementById('filter-approval-status');
    const rejectForm = document.getElementById('form-reject-event');

    if (searchInput) {
        searchInput.addEventListener('input', debounce(() => {
            currentApprovalSearch = searchInput.value;
            currentApprovalPage = 0;
            loadApprovalEventsTable();
        }, 300));
    }

    if (btnSearch) {
        btnSearch.addEventListener('click', () => {
            currentApprovalSearch = searchInput ? searchInput.value : '';
            currentApprovalPage = 0;
            loadApprovalEventsTable();
        });
    }

    if (filterStatus) {
        filterStatus.addEventListener('change', () => {
            currentApprovalStatus = filterStatus.value;
            currentApprovalPage = 0;
            loadApprovalEventsTable();
        });
    }

    if (rejectForm) {
        rejectForm.addEventListener('submit', handleRejectEventSubmit);
    }
}

async function loadApprovalEventsTable() {
    const tbody = document.getElementById('tbl-approval-events-body');
    if (!tbody) return;

    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/events?page=${currentApprovalPage}&size=10`;
        if (currentApprovalSearch) endpoint += `&search=${encodeURIComponent(currentApprovalSearch)}`;
        if (currentApprovalStatus && currentApprovalStatus !== 'All') endpoint += `&approvalStatus=${encodeURIComponent(currentApprovalStatus)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No events found.</td></tr>';
            const container = document.getElementById('approval-events-pagination-container');
            if (container) container.innerHTML = '';
            return;
        }

        data.content.forEach(e => {
            let statusBadge = '';
            if (e.approvalStatus === 'APPROVED') statusBadge = '<span class="badge bg-success">Approved</span>';
            else if (e.approvalStatus === 'REJECTED') statusBadge = '<span class="badge bg-danger">Rejected</span>';
            else statusBadge = '<span class="badge bg-warning text-dark">Pending Review</span>';

            let actionButtons = '';
            if (e.approvalStatus === 'PENDING') {
                actionButtons = `
                    <button class="btn btn-sm btn-outline-success me-1" onclick="approveEvent(${e.id})"><i class="bi bi-check-circle"></i> Approve</button>
                    <button class="btn btn-sm btn-outline-danger" onclick="openRejectModal(${e.id})"><i class="bi bi-x-circle"></i> Reject</button>
                `;
            } else {
                actionButtons = `<span class="text-muted small">No actions available</span>`;
            }

            tbody.innerHTML += `
                <tr>
                    <td class="ps-4 fw-semibold text-dark-blue">${e.title}</td>
                    <td><span class="badge bg-primary">${e.department || 'General'}</span></td>
                    <td>${e.venue}</td>
                    <td>${formatDateTime(e.date)}</td>
                    <td>${statusBadge}</td>
                    <td><span class="small text-muted">${e.rejectionReason || '-'}</span></td>
                    <td class="text-end pe-4">${actionButtons}</td>
                </tr>
            `;
        });

        renderPagination('approval-events-pagination-container', data, (targetPage) => {
            currentApprovalPage = targetPage;
            loadApprovalEventsTable();
        });

    } catch (err) {
        console.error(err);
    }
}

async function approveEvent(id) {
    if (confirm("Are you sure you want to approve this event? It will become visible to all students.")) {
        try {
            await apiCall(`/api/admin/events/${id}/approve`, 'POST');
            showToast('Event approved successfully!', 'success');
            loadApprovalEventsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

function openRejectModal(id) {
    document.getElementById('reject-event-id').value = id;
    document.getElementById('reject-reason').value = '';
    const modalEl = document.getElementById('modal-reject-event');
    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
}

async function handleRejectEventSubmit(e) {
    e.preventDefault();
    const id = document.getElementById('reject-event-id').value;
    const reason = document.getElementById('reject-reason').value.trim();

    try {
        await apiCall(`/api/admin/events/${id}/reject?reason=${encodeURIComponent(reason)}`, 'POST');
        showToast('Event rejected.', 'danger');
        
        const modalEl = document.getElementById('modal-reject-event');
        const modal = bootstrap.Modal.getInstance(modalEl);
        if (modal) modal.hide();

        loadApprovalEventsTable();
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 11. EVENT FEEDBACKS PORTAL
// ==========================================
let currentFeedbackSearch = '';
let currentFeedbackPage = 0;

function initEventFeedbackPage() {
    loadFeedbackEventsTable();

    const searchInput = document.getElementById('search-feedback-events');
    const btnSearch = document.getElementById('btn-search-feedback-events');

    if (searchInput) {
        searchInput.addEventListener('input', debounce(() => {
            currentFeedbackSearch = searchInput.value;
            currentFeedbackPage = 0;
            loadFeedbackEventsTable();
        }, 300));
    }

    if (btnSearch) {
        btnSearch.addEventListener('click', () => {
            currentFeedbackSearch = searchInput ? searchInput.value : '';
            currentFeedbackPage = 0;
            loadFeedbackEventsTable();
        });
    }
}

async function loadFeedbackEventsTable() {
    const tbody = document.getElementById('tbl-feedback-events-body');
    if (!tbody) return;

    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';

    try {
        let endpoint = `/api/admin/events?page=${currentFeedbackPage}&size=10&approvalStatus=APPROVED`;
        if (currentFeedbackSearch) endpoint += `&search=${encodeURIComponent(currentFeedbackSearch)}`;

        const data = await apiCall(endpoint);
        tbody.innerHTML = '';

        if (!data.content || data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="7" class="text-center py-4 text-muted">No events found.</td></tr>';
            const container = document.getElementById('feedback-events-pagination-container');
            if (container) container.innerHTML = '';
            return;
        }

        data.content.forEach(e => {
            let statusBadge = e.closed 
                ? '<span class="badge bg-danger">Closed</span>' 
                : '<span class="badge bg-success">Active</span>';

            let ratingText = e.averageRating > 0 
                ? `<span class="fw-bold text-warning"><i class="bi bi-star-fill"></i> ${e.averageRating}</span> / 5.0`
                : '<span class="text-muted small">No ratings</span>';

            tbody.innerHTML += `
                <tr>
                    <td class="ps-4 fw-semibold text-dark-blue">${e.title}</td>
                    <td><span class="badge bg-primary">${e.department || 'General'}</span></td>
                    <td>${formatDate(e.date)}</td>
                    <td>${ratingText}</td>
                    <td class="fw-bold">${e.feedbackCount} reviews</td>
                    <td>${statusBadge}</td>
                    <td class="text-end pe-4">
                        <button class="btn btn-sm btn-gold bg-dark-blue text-white" onclick="viewDetailedFeedbacks(${e.id}, '${e.title.replace(/'/g, "\\'")}', '${e.averageRating}', ${e.feedbackCount})">
                            <i class="bi bi-chat-left-text"></i> View Feedbacks
                        </button>
                    </td>
                </tr>
            `;
        });

        renderPagination('feedback-events-pagination-container', data, (targetPage) => {
            currentFeedbackPage = targetPage;
            loadFeedbackEventsTable();
        });

    } catch (err) {
        console.error(err);
    }
}

async function viewDetailedFeedbacks(eventId, eventTitle, averageRating, feedbackCount) {
    const titleEl = document.getElementById('modal-feedback-event-title');
    const metaEl = document.getElementById('modal-feedback-event-meta');
    const listContainer = document.getElementById('modal-feedback-list-container');

    if (titleEl) titleEl.innerText = eventTitle;
    if (metaEl) metaEl.innerText = `Average Rating: ${averageRating > 0 ? averageRating + ' / 5.0' : 'N/A'} | Total Feedbacks: ${feedbackCount}`;

    if (listContainer) {
        listContainer.innerHTML = '<div class="text-center py-4"><div class="spinner-border text-primary spinner-border-sm"></div></div>';
        
        try {
            const feedbacks = await apiCall(`/api/admin/events/${eventId}/feedback`);
            listContainer.innerHTML = '';
            
            if (!feedbacks || feedbacks.length === 0) {
                listContainer.innerHTML = '<div class="text-muted text-center py-4">No reviews submitted for this event yet.</div>';
            } else {
                feedbacks.forEach(fb => {
                    let stars = '';
                    for (let i = 1; i <= 5; i++) {
                        stars += `<i class="bi bi-star${i <= fb.rating ? '-fill text-warning' : ' text-muted'} me-0.5"></i>`;
                    }
                    listContainer.innerHTML += `
                        <div class="card border-0 shadow-sm p-3 bg-light rounded-lg">
                            <div class="d-flex justify-content-between align-items-center mb-2">
                                <div class="fw-bold text-dark-blue small">${fb.studentName}</div>
                                <div class="small text-muted">${formatDateTime(fb.createdAt)}</div>
                            </div>
                            <div class="mb-2 text-warning">${stars}</div>
                            <p class="mb-0 text-main small" style="white-space: pre-line;">${fb.comment || '<span class="text-muted italic">No comments shared.</span>'}</p>
                        </div>
                    `;
                });
            }
        } catch (err) {
            listContainer.innerHTML = '<div class="text-danger text-center">Failed to load detailed reviews.</div>';
        }
    }

    const modalEl = document.getElementById('modal-feedback-logs');
    const modal = bootstrap.Modal.getOrCreateInstance(modalEl);
    modal.show();
}

async function toggleEventClose(eventId, isCurrentlyClosed) {
    const actionStr = isCurrentlyClosed ? 're-open' : 'close';
    const confirmMsg = isCurrentlyClosed 
        ? "Are you sure you want to re-open this event? Students will be able to register, cancel, and submit feedback again."
        : "Are you sure you want to close this event? This will lock registrations, cancellations, and feedback submissions.";

    if (confirm(confirmMsg)) {
        try {
            await apiCall(`/api/admin/events/${eventId}/toggle-close`, 'POST');
            showToast(`Event successfully ${isCurrentlyClosed ? 're-opened' : 'closed'}.`, 'success');
            loadEventsTable();
        } catch (err) {
            console.error(err);
        }
    }
}
