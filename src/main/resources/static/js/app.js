// Campus Connect Hub SPA JavaScript Engine

// Global State
const state = {
    token: localStorage.getItem('token'),
    user: localStorage.getItem('user') ? JSON.parse(localStorage.getItem('user')) : null,
    currentAdminTab: 'dashboard'
};

// API Endpoint Base URL (empty for relative path when packaged)
const API_BASE = '';

// DOM Elements
const appViewport = document.getElementById('app-viewport');
const navHome = document.getElementById('nav-home');
const navEvents = document.getElementById('nav-events');
const navClubs = document.getElementById('nav-clubs');
const navAnnouncements = document.getElementById('nav-announcements');
const navOpportunities = document.getElementById('nav-opportunities');

// Initialize SPA
window.addEventListener('load', () => {
    updateNavState();
    route();
});
window.addEventListener('hashchange', route);

// Debounce helper for real-time search
function debounce(func, wait = 300) {
    let timeout;
    return function(...args) {
        clearTimeout(timeout);
        timeout = setTimeout(() => func.apply(this, args), wait);
    };
}

// User-friendly empty state card helper
function renderEmptyState(message = "No records found.", type = "search", clearFilterId = null) {
    let iconClass = "bi-search";
    if (type === "events") iconClass = "bi-calendar2-x-fill";
    else if (type === "clubs") iconClass = "bi-people-fill";
    else if (type === "opportunities") iconClass = "bi-briefcase-fill";
    else if (type === "announcements") iconClass = "bi-megaphone-fill";
    else if (type === "search") iconClass = "bi-search";

    let actionBtnHtml = "";
    if (clearFilterId) {
        actionBtnHtml = `
            <button class="empty-state-btn mt-3" onclick="const btn = document.getElementById('${clearFilterId}'); if(btn) btn.click(); else resetAnnouncementsFilter();">
                <i class="bi bi-arrow-counterclockwise me-1"></i> Reset Filters & Search
            </button>
        `;
    }

    return `
        <div class="col-12 my-3">
            <div class="empty-state-container">
                <div class="empty-state-icon-circle">
                    <i class="bi ${iconClass}"></i>
                </div>
                <h4 class="empty-state-title">${message}</h4>
                <p class="empty-state-message">We couldn't find any items matching your criteria. Try adjusting your filters or resetting the search query.</p>
                ${actionBtnHtml}
            </div>
        </div>
    `;
}

// Announcements reset helper (since Announcements doesn't have a clear button)
function resetAnnouncementsFilter() {
    const input = document.getElementById('search-announcements');
    if (input) input.value = '';
    currentAnnouncementsSearch = '';
    currentAnnouncementsPage = 0;
    loadAnnouncements('', 0);
}

// Shimmer Skeleton Loader Generators
function renderEventsSkeleton(count = 6) {
    let html = '';
    for (let i = 0; i < count; i++) {
        html += `
            <div class="col-md-4">
                <div class="skeleton-card">
                    <div>
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="skeleton-block badge skeleton-shimmer"></div>
                            <div class="skeleton-block badge skeleton-shimmer"></div>
                        </div>
                        <div class="skeleton-block title skeleton-shimmer"></div>
                        <div class="skeleton-block text-long skeleton-shimmer"></div>
                        <div class="skeleton-block text-medium skeleton-shimmer"></div>
                    </div>
                    <div class="mt-4">
                        <div class="skeleton-block text-short skeleton-shimmer"></div>
                        <div class="skeleton-block btn-placeholder skeleton-shimmer" style="height: 50px;"></div>
                        <div class="skeleton-block btn-placeholder skeleton-shimmer mt-2"></div>
                    </div>
                </div>
            </div>
        `;
    }
    return html;
}

function renderClubsSkeleton(count = 6) {
    let html = '';
    for (let i = 0; i < count; i++) {
        html += `
            <div class="col-md-4">
                <div class="skeleton-card">
                    <div>
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="skeleton-block title skeleton-shimmer" style="width: 60%;"></div>
                            <div class="skeleton-block badge skeleton-shimmer"></div>
                        </div>
                        <div class="skeleton-block text-long skeleton-shimmer"></div>
                        <div class="skeleton-block text-medium skeleton-shimmer"></div>
                    </div>
                    <div class="border-top pt-3 mt-4 d-flex justify-content-between align-items-center">
                        <div class="skeleton-block text-short skeleton-shimmer" style="width: 40%; margin-bottom: 0;"></div>
                        <div class="skeleton-block btn-placeholder skeleton-shimmer" style="width: 100px; height: 31px;"></div>
                    </div>
                </div>
            </div>
        `;
    }
    return html;
}

function renderAnnouncementsSkeleton(count = 6) {
    let html = '';
    for (let i = 0; i < count; i++) {
        html += `
            <div class="col-md-6 col-lg-4">
                <div class="skeleton-card">
                    <div>
                        <div class="skeleton-block badge skeleton-shimmer mb-3" style="width: 60px;"></div>
                        <div class="skeleton-block title skeleton-shimmer"></div>
                        <div class="skeleton-block text-long skeleton-shimmer"></div>
                        <div class="skeleton-block text-medium skeleton-shimmer"></div>
                    </div>
                    <div class="border-top pt-3 mt-4 d-flex justify-content-between align-items-center">
                        <div class="skeleton-block text-short skeleton-shimmer" style="width: 40%; margin-bottom: 0;"></div>
                        <div class="skeleton-block text-short skeleton-shimmer" style="width: 40%; margin-bottom: 0;"></div>
                    </div>
                </div>
            </div>
        `;
    }
    return html;
}

function renderOpportunitiesSkeleton(count = 6) {
    let html = '';
    for (let i = 0; i < count; i++) {
        html += `
            <div class="col-md-6 col-lg-4">
                <div class="skeleton-card">
                    <div>
                        <div class="d-flex justify-content-between align-items-center mb-3">
                            <div class="skeleton-block badge skeleton-shimmer"></div>
                            <div class="skeleton-block badge skeleton-shimmer" style="width: 100px;"></div>
                        </div>
                        <div class="skeleton-block title skeleton-shimmer"></div>
                        <div class="skeleton-block text-long skeleton-shimmer"></div>
                        <div class="skeleton-block text-medium skeleton-shimmer"></div>
                    </div>
                    <div class="border-top pt-3 mt-4 d-flex justify-content-between align-items-center">
                        <div class="skeleton-block text-short skeleton-shimmer" style="width: 50%; margin-bottom: 0;"></div>
                        <div class="skeleton-block btn-placeholder skeleton-shimmer" style="width: 80px; height: 31px;"></div>
                    </div>
                </div>
            </div>
        `;
    }
    return html;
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

// Routing Handler
function route() {
    let hash = window.location.hash || '#/home';
    
    // Reset navbar active links
    document.querySelectorAll('.navbar-nav .nav-link').forEach(link => link.classList.remove('active'));

    // Route matching
    if (hash === '#/home' || hash === '#/') {
        navHome.classList.add('active');
        renderHome();
    } else if (hash === '#/login') {
        if (state.token) { window.location.hash = '#/dashboard'; return; }
        renderView('tpl-login', initLogin);
    } else if (hash === '#/register') {
        if (state.token) { window.location.hash = '#/dashboard'; return; }
        renderView('tpl-register', initRegister);
    } else if (hash === '#/events') {
        navEvents.classList.add('active');
        renderEvents();
    } else if (hash.startsWith('#/events/')) {
        const eventId = hash.split('/')[2];
        renderEventDetail(eventId);
    } else if (hash === '#/clubs') {
        navClubs.classList.add('active');
        renderClubs();
    } else if (hash === '#/announcements') {
        navAnnouncements.classList.add('active');
        renderAnnouncements();
    } else if (hash === '#/opportunities') {
        navOpportunities.classList.add('active');
        renderOpportunities();
    } else if (hash === '#/dashboard') {
        if (!state.token) { window.location.hash = '#/login'; return; }
        renderDashboard();
    } else if (hash === '#/profile') {
        if (!state.token) { window.location.hash = '#/login'; return; }
        renderView('tpl-profile', initProfile);
    } else {
        window.location.hash = '#/home';
    }
}

// Utility to switch views and clone template
function renderView(templateId, callback = null) {
    const template = document.getElementById(templateId);
    if (!template) {
        appViewport.innerHTML = `<div class="container py-5 text-center text-danger"><h4>View template not found: ${templateId}</h4></div>`;
        return;
    }
    const clone = template.content.cloneNode(true);
    appViewport.innerHTML = '';
    appViewport.appendChild(clone);
    if (callback) {
        callback();
    }
}

// Update navbar visibility depending on roles
function updateNavState() {
    const guestLinks = document.querySelectorAll('.guest-only');
    const authLinks = document.querySelectorAll('.auth-only');
    
    if (state.token && state.user) {
        guestLinks.forEach(el => el.classList.add('d-none'));
        authLinks.forEach(el => el.classList.remove('d-none'));
        document.getElementById('nav-user-dropdown').innerHTML = `<i class="bi bi-person-circle text-gold me-1"></i> ${state.user.name} (${state.user.role === 'ROLE_ADMIN' ? 'Admin' : 'Student'})`;
    } else {
        guestLinks.forEach(el => el.classList.remove('d-none'));
        authLinks.forEach(el => el.classList.add('d-none'));
    }
}

// Logout binder
document.getElementById('nav-logout').addEventListener('click', (e) => {
    e.preventDefault();
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    state.token = null;
    state.user = null;
    updateNavState();
    showToast('Successfully logged out!', 'success');
    window.location.hash = '#/home';
});

// Toast notification helper
function showToast(message, type = 'success') {
    const toastEl = document.getElementById('app-toast');
    const toastMsg = document.getElementById('toast-message');
    toastEl.className = `toast align-items-center text-white border-0 bg-${type === 'success' ? 'success' : type === 'danger' ? 'danger' : 'info'}`;
    toastMsg.innerText = message;
    const toast = new bootstrap.Toast(toastEl);
    toast.show();
}

// Format Datetime
function formatDateTime(isoString) {
    const options = { day: 'numeric', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' };
    return new Date(isoString).toLocaleDateString('en-US', options);
}

function formatDate(isoString) {
    const options = { day: 'numeric', month: 'short', year: 'numeric' };
    return new Date(isoString).toLocaleDateString('en-US', options);
}

// ==========================================
// 1. LANDING PAGE
// ==========================================
async function renderHome() {
    renderView('tpl-home');
    updateNavState();

    const eventsContainer = document.getElementById('home-events-container');
    const clubsContainer = document.getElementById('home-clubs-container');
    const annContainer = document.getElementById('home-announcements-container');

    if (eventsContainer) eventsContainer.innerHTML = renderEventsSkeleton(3);
    if (clubsContainer) clubsContainer.innerHTML = renderClubsSkeleton(3);
    if (annContainer) annContainer.innerHTML = renderAnnouncementsSkeleton(3);

    try {
        // Load Events
        const eventsRes = await fetch(`${API_BASE}/api/events?page=0&size=3`);
        const eventsPage = await eventsRes.json();
        if (eventsContainer) {
            eventsContainer.innerHTML = '';
            
            if (eventsPage.content.length === 0) {
                eventsContainer.innerHTML = renderEmptyState("No campus events scheduled.", "events");
            } else {
                eventsPage.content.forEach(event => {
                    eventsContainer.innerHTML += `
                        <div class="col-md-4">
                            <div class="card cch-card h-100 position-relative">
                                <span class="card-badge"><i class="bi bi-geo-alt-fill"></i> ${event.venue}</span>
                                <div class="card-body pt-5 d-flex flex-column justify-content-between">
                                    <div>
                                        <h5 class="card-title text-dark-blue fw-bold mb-2">${event.title}</h5>
                                        <p class="card-text text-muted mb-3 text-truncate-3">${event.description}</p>
                                    </div>
                                    <div class="mt-3">
                                        <div class="small text-muted mb-3"><i class="bi bi-calendar3"></i> ${formatDateTime(event.date)}</div>
                                        <a href="#/events/${event.id}" class="btn btn-gold bg-dark-blue text-white w-100 btn-sm">View Details</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    `;
                });
            }
        }

        // Load Clubs
        const clubsRes = await fetch(`${API_BASE}/api/clubs?page=0&size=3`);
        const clubsPage = await clubsRes.json();
        if (clubsContainer) {
            clubsContainer.innerHTML = '';

            if (clubsPage.content.length === 0) {
                clubsContainer.innerHTML = renderEmptyState("No active clubs found.", "clubs");
            } else {
                clubsPage.content.forEach(club => {
                    clubsContainer.innerHTML += `
                        <div class="col-md-4">
                            <div class="card cch-card h-100">
                                <div class="card-body d-flex flex-column justify-content-between">
                                    <div>
                                        <h5 class="card-title text-dark-blue fw-bold mb-2"><i class="bi bi-tag text-gold me-2"></i>${club.clubName}</h5>
                                        <p class="card-text text-muted text-truncate-3">${club.description}</p>
                                    </div>
                                    <div class="border-top pt-3 mt-3 d-flex justify-content-between align-items-center">
                                        <span class="small text-muted fw-bold"><i class="bi bi-people-fill text-gold"></i> ${club.memberCount} Members</span>
                                        <a href="#/clubs" class="btn btn-outline-gold btn-sm px-3">Join Club</a>
                                    </div>
                                </div>
                            </div>
                        </div>
                    `;
                });
            }
        }

        // Load Announcements
        const annRes = await fetch(`${API_BASE}/api/announcements?page=0&size=3`);
        const annPage = await annRes.json();
        if (annContainer) {
            annContainer.innerHTML = '';

            if (annPage.content.length === 0) {
                annContainer.innerHTML = renderEmptyState("No recent announcements.", "announcements");
            } else {
                annPage.content.forEach(ann => {
                    // Determine a category class for visuals
                    let tagClass = 'tag-notice';
                    let category = 'Notice';
                    if (ann.title.toLowerCase().includes('exam')) { tagClass = 'tag-exam'; category = 'Exam'; }
                    else if (ann.title.toLowerCase().includes('hackathon') || ann.title.toLowerCase().includes('fest')) { tagClass = 'tag-event'; category = 'Event'; }
                    else if (ann.title.toLowerCase().includes('semester')) { tagClass = 'tag-academic'; category = 'Academic'; }

                    annContainer.innerHTML += `
                        <div class="col-md-4">
                            <div class="card cch-card h-100">
                                <div class="card-body d-flex flex-column justify-content-between">
                                    <div>
                                        <span class="category-tag ${tagClass}">${category}</span>
                                        <h5 class="card-title text-dark-blue fw-bold mb-2">${ann.title}</h5>
                                        <p class="card-text text-muted text-truncate-3">${ann.message}</p>
                                    </div>
                                    <div class="border-top pt-3 mt-3">
                                        <span class="small text-muted"><i class="bi bi-clock"></i> Posted: ${formatDate(ann.createdAt)}</span>
                                    </div>
                                </div>
                            </div>
                        </div>
                    `;
                });
            }
        }

    } catch (e) {
        console.error("Home loading error", e);
    }
}

// ==========================================
// 2. AUTHENTICATION MODULES
// ==========================================
function initLogin() {
    document.getElementById('form-login').addEventListener('submit', async (e) => {
        e.preventDefault();
        const email = document.getElementById('login-email').value;
        const password = document.getElementById('login-password').value;

        try {
            const data = await apiCall('/api/auth/login', 'POST', { email, password });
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
            
            showToast('Successfully logged in!', 'success');
            window.location.hash = '#/dashboard';
        } catch (error) {
            console.error(error);
        }
    });
}

function initRegister() {
    document.getElementById('form-register').addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('register-name').value;
        const email = document.getElementById('register-email').value;
        const department = document.getElementById('register-dept').value;
        const year = document.getElementById('register-year').value;
        const password = document.getElementById('register-password').value;
        const confirmPassword = document.getElementById('register-confirm').value;

        try {
            await apiCall('/api/auth/register', 'POST', { name, email, password, confirmPassword, department, year });
            showToast('Registration successful! Please login.', 'success');
            window.location.hash = '#/login';
        } catch (error) {
            console.error(error);
        }
    });
}

// ==========================================
// 3. PROFILE MODULE
// ==========================================
async function initProfile() {
    const profileName = document.getElementById('profile-name');
    const profileEmail = document.getElementById('profile-email');
    const profileDept = document.getElementById('profile-dept');
    const profileYear = document.getElementById('profile-year');
    const profileCardName = document.getElementById('profile-card-name');
    const profileCardRole = document.getElementById('profile-card-role');

    // Load data
    try {
        const profile = await apiCall('/api/users/profile');
        profileName.value = profile.name;
        profileEmail.value = profile.email;
        profileDept.value = profile.department;
        profileYear.value = profile.year || '1st Year';
        profileCardName.innerText = profile.name;
        profileCardRole.innerText = profile.role === 'ROLE_ADMIN' ? 'Console Administrator' : `Student (${profile.department})`;

        document.getElementById('form-profile-update').addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                const updated = await apiCall('/api/users/profile', 'PUT', {
                    name: profileName.value,
                    department: profileDept.value,
                    year: profileYear.value
                });
                
                // Update local storage
                state.user.name = updated.name;
                state.user.department = updated.department;
                state.user.year = updated.year;
                localStorage.setItem('user', JSON.stringify(state.user));
                updateNavState();
                
                profileCardName.innerText = updated.name;
                showToast('Profile updated successfully!', 'success');
            } catch (err) {
                console.error(err);
            }
        });
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 4. EVENTS MODULE
// ==========================================
let currentEventsPage = 0;
let currentEventsSearch = '';
let currentEventsCategory = 'All';
let currentEventsStatus = 'All';
let currentEventsDate = '';

function renderEvents() {
    renderView('tpl-events', () => {
        loadEvents(currentEventsSearch, currentEventsCategory, currentEventsStatus, currentEventsDate, currentEventsPage);
        
        const triggerSearch = () => {
            currentEventsSearch = document.getElementById('search-events').value;
            currentEventsCategory = document.getElementById('filter-event-category').value;
            currentEventsStatus = document.getElementById('filter-event-status').value;
            currentEventsDate = document.getElementById('filter-event-date').value;
            currentEventsPage = 0;
            loadEvents(currentEventsSearch, currentEventsCategory, currentEventsStatus, currentEventsDate, currentEventsPage);
        };

        // Real-time debounced input
        const debouncedSearch = debounce(triggerSearch, 300);
        const searchInput = document.getElementById('search-events');
        if (searchInput) {
            searchInput.addEventListener('input', debouncedSearch);
            searchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') triggerSearch();
            });
        }

        // Button click search
        const btnSearch = document.getElementById('btn-search-events');
        if (btnSearch) btnSearch.addEventListener('click', triggerSearch);

        // Filter change listeners
        const catSelect = document.getElementById('filter-event-category');
        if (catSelect) catSelect.addEventListener('change', triggerSearch);

        const statusSelect = document.getElementById('filter-event-status');
        if (statusSelect) statusSelect.addEventListener('change', triggerSearch);

        const datePicker = document.getElementById('filter-event-date');
        if (datePicker) datePicker.addEventListener('change', triggerSearch);

        // Clear filter button
        const btnClear = document.getElementById('btn-clear-events-filter');
        if (btnClear) {
            btnClear.addEventListener('click', () => {
                if (searchInput) searchInput.value = '';
                if (catSelect) catSelect.value = 'All';
                if (statusSelect) statusSelect.value = 'All';
                if (datePicker) datePicker.value = '';
                currentEventsSearch = '';
                currentEventsCategory = 'All';
                currentEventsStatus = 'All';
                currentEventsDate = '';
                currentEventsPage = 0;
                loadEvents('', 'All', 'All', '', 0);
            });
        }
    });
}

async function loadEvents(search = '', category = 'All', status = 'All', date = '', page = 0) {
    const container = document.getElementById('events-list-container');
    container.innerHTML = renderEventsSkeleton();
    
    try {
        let endpoint = `/api/events?page=${page}&size=10`;
        if (search) endpoint += `&search=${encodeURIComponent(search)}`;
        if (category && category !== 'All') endpoint += `&category=${encodeURIComponent(category)}`;
        if (status && status !== 'All') endpoint += `&status=${encodeURIComponent(status)}`;
        if (date) endpoint += `&date=${encodeURIComponent(date)}`;
        
        const data = await apiCall(endpoint);
        container.innerHTML = '';
        
        if (data.content.length === 0) {
            const hasFilters = search || (category && category !== 'All') || (status && status !== 'All') || date;
            if (hasFilters) {
                container.innerHTML = renderEmptyState("No events found matching search.", "search", "btn-clear-events-filter");
            } else {
                container.innerHTML = renderEmptyState("No campus events scheduled.", "events");
            }
            document.getElementById('events-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(event => {
            let actionBtn = `<a href="#/events/${event.id}" class="btn btn-gold bg-dark-blue text-white w-100">View Details</a>`;
            if (state.token && state.user && state.user.role === 'ROLE_STUDENT') {
                if (event.userRegistrationStatus === 'REGISTERED') {
                    actionBtn = `
                        <div class="row g-2">
                            <div class="col-8"><a href="#/events/${event.id}" class="btn btn-outline-secondary w-100 btn-sm">Details</a></div>
                            <div class="col-4"><button class="btn btn-success w-100 btn-sm" disabled title="Registered"><i class="bi bi-check-lg"></i></button></div>
                        </div>`;
                } else if (event.userRegistrationStatus === 'WAITLISTED') {
                    actionBtn = `
                        <div class="row g-2">
                            <div class="col-6"><a href="#/events/${event.id}" class="btn btn-outline-secondary w-100 btn-sm">Details</a></div>
                            <div class="col-6"><button class="btn btn-warning text-dark w-100 btn-sm fw-semibold" onclick="cancelWaitlistQuick(${event.id})" title="Waitlisted - Click to Leave"><i class="bi bi-hourglass-split me-1"></i>Waitlist</button></div>
                        </div>`;
                } else {
                    if (event.availableSeats > 0) {
                        actionBtn = `
                            <div class="row g-2">
                                <div class="col-6"><a href="#/events/${event.id}" class="btn btn-outline-secondary w-100 btn-sm">Details</a></div>
                                <div class="col-6"><button class="btn btn-gold w-100 btn-sm" onclick="joinEventQuick(${event.id})">Register</button></div>
                            </div>`;
                    } else {
                        actionBtn = `
                            <div class="row g-2">
                                <div class="col-5"><a href="#/events/${event.id}" class="btn btn-outline-secondary w-100 btn-sm">Details</a></div>
                                <div class="col-7"><button class="btn btn-warning text-dark w-100 btn-sm fw-bold" onclick="joinWaitlistQuick(${event.id})"><i class="bi bi-hourglass me-1"></i>Join Waitlist</button></div>
                            </div>`;
                    }
                }
            }

            const availBadgeClass = event.availableSeats > 0 ? 'bg-success' : 'bg-danger';

            container.innerHTML += `
                <div class="col-md-4">
                    <div class="card cch-card h-100 position-relative">
                        <span class="card-badge"><i class="bi bi-geo-alt"></i> ${event.venue}</span>
                        <div class="card-body pt-5 d-flex flex-column justify-content-between">
                            <div>
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge bg-gold text-dark">${event.category || 'General'}</span>
                                    <span class="badge ${availBadgeClass}">${event.availableSeats > 0 ? 'Available' : 'Event Full'}</span>
                                </div>
                                <h5 class="card-title text-dark-blue fw-bold mb-2">${event.title}</h5>
                                <p class="card-text text-muted mb-3 text-truncate-3">${event.description}</p>
                            </div>
                            <div class="mt-3">
                                <div class="small text-muted mb-2"><i class="bi bi-calendar3"></i> ${formatDateTime(event.date)}</div>
                                <div class="p-2 bg-light rounded mb-3 border">
                                    <div class="d-flex justify-content-between small fw-bold">
                                        <span>Total: ${event.maxSeats}</span>
                                        <span class="text-success">Reg: ${event.registrationCount}</span>
                                        <span class="${event.availableSeats > 0 ? 'text-dark-blue' : 'text-danger'}">Avail: ${event.availableSeats}</span>
                                    </div>
                                    ${event.waitlistedCount > 0 ? `<div class="small text-warning fw-bold text-end mt-1"><i class="bi bi-hourglass-split me-1"></i>Waitlisted: ${event.waitlistedCount}</div>` : ''}
                                </div>
                                ${actionBtn}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        });

        renderPagination('events-pagination-container', data, (targetPage) => {
            currentEventsPage = targetPage;
            loadEvents(search, category, status, date, targetPage);
        });

    } catch (err) {
        console.error(err);
    }
}

async function joinEventQuick(eventId) {
    if (!state.token) { window.location.hash = '#/login'; return; }
    try {
        await apiCall(`/api/events/${eventId}/register`, 'POST');
        const modal = new bootstrap.Modal(document.getElementById('modal-success'));
        document.getElementById('modal-success-message').innerText = "You have successfully registered for the event. See you there!";
        modal.show();
        loadEvents(currentEventsSearch, currentEventsCategory, currentEventsStatus, currentEventsDate, currentEventsPage);
    } catch (err) {
        console.error(err);
    }
}

async function joinWaitlistQuick(eventId) {
    if (!state.token) { window.location.hash = '#/login'; return; }
    try {
        await apiCall(`/api/events/${eventId}/waitlist`, 'POST');
        showToast("You have joined the waitlist for this event!", 'warning');
        loadEvents(currentEventsSearch, currentEventsCategory, currentEventsStatus, currentEventsDate, currentEventsPage);
    } catch (err) {
        console.error(err);
    }
}

async function cancelWaitlistQuick(eventId) {
    if (confirm("Are you sure you want to leave the waitlist for this event?")) {
        try {
            await apiCall(`/api/events/${eventId}/cancel`, 'POST');
            showToast("You have left the waitlist.", 'info');
            loadEvents(currentEventsSearch, currentEventsCategory, currentEventsStatus, currentEventsDate, currentEventsPage);
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// 5. EVENT DETAIL MODULE
// ==========================================
async function renderEventDetail(id) {
    renderView('tpl-event-detail');
    const header = document.getElementById('event-detail-header');
    const desc = document.getElementById('event-detail-desc');
    const date = document.getElementById('event-detail-date');
    const venue = document.getElementById('event-detail-venue');
    const organizer = document.getElementById('event-detail-organizer');
    const registrations = document.getElementById('event-detail-registrations');
    const actionContainer = document.getElementById('event-detail-action-container');

    if (header) header.innerHTML = `<div class="d-flex justify-content-center my-3"><div class="spinner-border text-light spinner-border-sm" role="status"></div></div>`;
    if (desc) desc.innerText = 'Loading description...';
    if (date) date.innerText = 'Loading date & time...';
    if (venue) venue.innerText = 'Loading venue...';
    if (organizer) organizer.innerText = 'Loading organizer...';
    if (registrations) registrations.innerText = 'Loading seat info...';
    if (actionContainer) actionContainer.innerHTML = `<div class="text-center py-2"><div class="spinner-border text-primary spinner-border-sm" role="status"></div></div>`;

    try {
        const event = await apiCall(`/api/events/${id}`);
        let avgRatingHTML = '';
        if (event.averageRating > 0) {
            let stars = '';
            for (let i = 1; i <= 5; i++) {
                if (i <= Math.round(event.averageRating)) {
                    stars += '<i class="bi bi-star-fill text-warning me-0.5"></i>';
                } else {
                    stars += '<i class="bi bi-star text-muted me-0.5"></i>';
                }
            }
            avgRatingHTML = `
                <div class="d-flex align-items-center mt-2">
                    <span class="text-warning d-flex align-items-center me-2">${stars}</span>
                    <span class="fw-bold text-white small">${event.averageRating} / 5.0</span>
                    <span class="text-white opacity-75 small ms-1">(${event.feedbackCount} reviews)</span>
                </div>
            `;
        }
        header.innerHTML = `
            <span class="badge bg-gold text-dark mb-2 py-2 px-3 fw-semibold"><i class="bi bi-geo-alt-fill"></i> ${event.venue}</span>
            <h2 class="fw-extrabold text-white mb-0">${event.title}</h2>
            ${avgRatingHTML}
        `;
        desc.innerText = event.description;
        date.innerText = formatDateTime(event.date);
        venue.innerText = event.venue;
        organizer.innerText = event.createdByName;
        registrations.innerHTML = `
            <div class="fw-bold"><i class="bi bi-people-fill text-gold me-1"></i> Total Seats: ${event.maxSeats} | Registered: ${event.registrationCount} | Available: ${event.availableSeats}</div>
            ${event.waitlistedCount > 0 ? `<div class="small text-warning fw-bold mt-1"><i class="bi bi-hourglass-split me-1"></i> Waitlisted Students: ${event.waitlistedCount}</div>` : ''}
        `;

        if (state.token && state.user && state.user.role === 'ROLE_STUDENT') {
            if (event.userRegistrationStatus === 'REGISTERED') {
                actionContainer.innerHTML = `
                    <div class="alert alert-success d-flex align-items-center mb-3">
                        <i class="bi bi-check-circle-fill me-2"></i> You are registered!
                    </div>
                    <button class="btn btn-danger w-100 py-2" onclick="cancelRegistrationDetail(${event.id})">Cancel Registration</button>
                `;
            } else if (event.userRegistrationStatus === 'WAITLISTED') {
                actionContainer.innerHTML = `
                    <div class="alert alert-warning d-flex align-items-center mb-3 text-dark fw-semibold">
                        <i class="bi bi-hourglass-split me-2"></i> You are on the Waitlist!
                    </div>
                    <button class="btn btn-outline-warning text-dark w-100 py-2 fw-bold" onclick="cancelRegistrationDetail(${event.id})">Leave Waitlist</button>
                `;
            } else {
                if (event.availableSeats > 0) {
                    actionContainer.innerHTML = `
                        <button class="btn btn-gold bg-dark-blue text-white w-100 py-2.5 fw-semibold" onclick="registerDetail(${event.id})">Register Now</button>
                    `;
                } else {
                    actionContainer.innerHTML = `
                        <div class="alert alert-danger text-center fw-bold mb-3">Event Full</div>
                        <button class="btn btn-warning text-dark w-100 py-2.5 fw-bold" onclick="joinWaitlistDetail(${event.id})"><i class="bi bi-hourglass me-1"></i> Join Waitlist</button>
                    `;
                }
            }
        } else if (!state.token) {
            actionContainer.innerHTML = `
                <a href="#/login" class="btn btn-gold bg-dark-blue text-white w-100 py-2.5 fw-semibold">Login to Register</a>
            `;
        } else {
            actionContainer.innerHTML = `<span class="badge bg-secondary p-2.5 w-100">Admin Mode</span>`;
        }

        // Render rating summary label
        const ratingLabel = document.getElementById('event-detail-average-rating-label');
        if (ratingLabel) {
            ratingLabel.innerText = event.averageRating > 0 
                ? `(${event.averageRating} / 5 ★ | ${event.feedbackCount} reviews)` 
                : '(No reviews yet)';
        }

        // Render feedback list
        const feedbacksList = document.getElementById('event-feedbacks-list');
        if (feedbacksList) {
            feedbacksList.innerHTML = '<div class="text-center py-2"><div class="spinner-border text-primary spinner-border-sm"></div></div>';
            try {
                const reviews = await apiCall(`/api/events/${id}/feedback`);
                feedbacksList.innerHTML = '';
                if (!reviews || reviews.length === 0) {
                    feedbacksList.innerHTML = '<div class="text-muted small py-3 text-center bg-light rounded-3">No feedback reviews available yet. Be the first to share!</div>';
                } else {
                    reviews.forEach(rev => {
                        let stars = '';
                        for (let i = 1; i <= 5; i++) {
                            stars += `<i class="bi bi-star${i <= rev.rating ? '-fill text-warning' : ' text-muted'} me-0.5"></i>`;
                        }
                        feedbacksList.innerHTML += `
                            <div class="card border-0 shadow-sm p-3 bg-light rounded-lg">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <div class="fw-bold text-dark-blue small">${rev.studentName}</div>
                                    <div class="small text-muted">${formatDateTime(rev.createdAt)}</div>
                                </div>
                                <div class="mb-2 text-warning d-flex align-items-center">${stars}</div>
                                <p class="mb-0 text-main small" style="white-space: pre-line;">${rev.comment || '<span class="text-muted italic">No comments shared.</span>'}</p>
                            </div>
                        `;
                    });
                }
            } catch (err) {
                feedbacksList.innerHTML = '<div class="text-danger small text-center">Failed to load reviews.</div>';
            }
        }

        // Render feedback form
        const feedbackSubArea = document.getElementById('feedback-submission-area');
        if (feedbackSubArea) {
            if (event.canSubmitFeedback) {
                feedbackSubArea.style.display = 'block';
                const formTitle = document.getElementById('feedback-form-title');
                const btnSubmit = document.getElementById('btn-submit-feedback');
                
                if (event.userFeedback) {
                    formTitle.innerText = "Edit Your Feedback";
                    btnSubmit.innerText = "Update Feedback";
                    document.getElementById('feedback-comment').value = event.userFeedback.comment || '';
                    selectFeedbackRating(event.userFeedback.rating);
                } else {
                    formTitle.innerText = "Submit Your Feedback";
                    btnSubmit.innerText = "Submit Feedback";
                    document.getElementById('feedback-comment').value = '';
                    selectFeedbackRating(0);
                }

                // Bind form submit
                document.getElementById('form-submit-feedback').onsubmit = async (e) => {
                    e.preventDefault();
                    const rating = parseInt(document.getElementById('feedback-rating-value').value);
                    const comment = document.getElementById('feedback-comment').value.trim();
                    if (!rating || rating < 1 || rating > 5) {
                        showToast("Please select a star rating first.", "danger");
                        return;
                    }

                    try {
                        await apiCall(`/api/events/${id}/feedback`, 'POST', { rating, comment });
                        showToast("Thank you for your feedback!", "success");
                        renderEventDetail(id);
                    } catch (err) {
                        console.error(err);
                    }
                };
            } else {
                feedbackSubArea.style.display = 'none';
            }
        }
    } catch (err) {
        console.error(err);
    }
}

window.selectFeedbackRating = (rating) => {
    const inputVal = document.getElementById('feedback-rating-value');
    if (inputVal) inputVal.value = rating;
    const stars = document.querySelectorAll('#feedback-stars i');
    stars.forEach(star => {
        const r = parseInt(star.getAttribute('data-rating'));
        if (star) {
            if (r <= rating) {
                star.className = 'bi bi-star-fill text-warning';
            } else {
                star.className = 'bi bi-star text-secondary';
            }
        }
    });
};

async function registerDetail(eventId) {
    try {
        await apiCall(`/api/events/${eventId}/register`, 'POST');
        const modal = new bootstrap.Modal(document.getElementById('modal-success'));
        modal.show();
        renderEventDetail(eventId);
    } catch (err) {
        console.error(err);
    }
}

async function joinWaitlistDetail(eventId) {
    try {
        await apiCall(`/api/events/${eventId}/waitlist`, 'POST');
        showToast('Successfully joined the waitlist!', 'warning');
        renderEventDetail(eventId);
    } catch (err) {
        console.error(err);
    }
}

async function cancelRegistrationDetail(eventId) {
    try {
        await apiCall(`/api/events/${eventId}/cancel`, 'POST');
        showToast('Registration/Waitlist cancelled.', 'info');
        renderEventDetail(eventId);
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 6. CLUBS MODULE
// ==========================================
let currentClubsPage = 0;
let currentClubsSearch = '';
let currentClubsCategory = 'All';

function renderClubs() {
    renderView('tpl-clubs', () => {
        loadClubs(currentClubsSearch, currentClubsCategory, currentClubsPage);

        const triggerSearch = () => {
            currentClubsSearch = document.getElementById('search-clubs').value;
            currentClubsCategory = document.getElementById('filter-club-category').value;
            currentClubsPage = 0;
            loadClubs(currentClubsSearch, currentClubsCategory, currentClubsPage);
        };

        // Real-time debounced input
        const debouncedSearch = debounce(triggerSearch, 300);
        const searchInput = document.getElementById('search-clubs');
        if (searchInput) {
            searchInput.addEventListener('input', debouncedSearch);
            searchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') triggerSearch();
            });
        }

        // Search button click
        const btnSearch = document.getElementById('btn-search-clubs');
        if (btnSearch) btnSearch.addEventListener('click', triggerSearch);

        // Category filter change
        const catSelect = document.getElementById('filter-club-category');
        if (catSelect) catSelect.addEventListener('change', triggerSearch);

        // Clear filter button
        const btnClear = document.getElementById('btn-clear-clubs-filter');
        if (btnClear) {
            btnClear.addEventListener('click', () => {
                if (searchInput) searchInput.value = '';
                if (catSelect) catSelect.value = 'All';
                currentClubsSearch = '';
                currentClubsCategory = 'All';
                currentClubsPage = 0;
                loadClubs('', 'All', 0);
            });
        }
    });
}

async function loadClubs(search = '', category = 'All', page = 0) {
    const container = document.getElementById('clubs-list-container');
    container.innerHTML = renderClubsSkeleton();

    try {
        let endpoint = `/api/clubs?page=${page}&size=10`;
        if (search) endpoint += `&search=${encodeURIComponent(search)}`;
        if (category && category !== 'All') endpoint += `&category=${encodeURIComponent(category)}`;

        const data = await apiCall(endpoint);
        container.innerHTML = '';

        if (data.content.length === 0) {
            const hasFilters = search || (category && category !== 'All');
            if (hasFilters) {
                container.innerHTML = renderEmptyState("No clubs found matching search.", "search", "btn-clear-clubs-filter");
            } else {
                container.innerHTML = renderEmptyState("No active clubs found.", "clubs");
            }
            document.getElementById('clubs-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(club => {
            let actionBtn = `<button class="btn btn-outline-gold btn-sm px-3" onclick="joinClubQuick(${club.id})">Join Club</button>`;
            if (state.token && state.user && state.user.role === 'ROLE_STUDENT') {
                if (club.joined) {
                    actionBtn = `<button class="btn btn-success btn-sm px-3" onclick="leaveClubQuick(${club.id})"><i class="bi bi-check-lg me-1"></i> Joined</button>`;
                }
            } else if (state.user && state.user.role === 'ROLE_ADMIN') {
                actionBtn = `<span class="badge bg-secondary">Admin</span>`;
            }

            container.innerHTML += `
                <div class="col-md-4">
                    <div class="card cch-card h-100">
                        <div class="card-body d-flex flex-column justify-content-between">
                            <div>
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <h5 class="card-title text-dark-blue fw-bold mb-0"><i class="bi bi-tag-fill text-gold me-2"></i>${club.clubName}</h5>
                                    <span class="badge bg-light text-dark border">${club.category || 'General'}</span>
                                </div>
                                <p class="card-text text-muted mb-4">${club.description}</p>
                            </div>
                            <div class="border-top pt-3 mt-3 d-flex justify-content-between align-items-center">
                                <span class="small text-muted fw-bold"><i class="bi bi-people-fill text-gold"></i> ${club.memberCount} Members</span>
                                ${actionBtn}
                            </div>
                        </div>
                    </div>
                </div>
            `;
        });

        renderPagination('clubs-pagination-container', data, (targetPage) => {
            currentClubsPage = targetPage;
            loadClubs(search, category, targetPage);
        });

    } catch (err) {
        console.error(err);
    }
}

async function joinClubQuick(clubId) {
    if (!state.token) { window.location.hash = '#/login'; return; }
    try {
        await apiCall(`/api/clubs/${clubId}/join`, 'POST');
        showToast('You have joined the club!', 'success');
        loadClubs(currentClubsSearch, currentClubsPage);
    } catch (err) {
        console.error(err);
    }
}

async function leaveClubQuick(clubId) {
    try {
        await apiCall(`/api/clubs/${clubId}/leave`, 'POST');
        showToast('You left the club.', 'info');
        loadClubs(currentClubsSearch, currentClubsPage);
    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 7. ANNOUNCEMENTS MODULE
// ==========================================
let currentAnnouncementsPage = 0;
let currentAnnouncementsSearch = '';

function renderAnnouncements() {
    renderView('tpl-announcements', () => {
        loadAnnouncements(currentAnnouncementsSearch, currentAnnouncementsPage);

        document.getElementById('btn-search-announcements').addEventListener('click', () => {
            currentAnnouncementsSearch = document.getElementById('search-announcements').value;
            currentAnnouncementsPage = 0;
            loadAnnouncements(currentAnnouncementsSearch, currentAnnouncementsPage);
        });

        document.getElementById('search-announcements').addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                currentAnnouncementsSearch = document.getElementById('search-announcements').value;
                currentAnnouncementsPage = 0;
                loadAnnouncements(currentAnnouncementsSearch, currentAnnouncementsPage);
            }
        });
    });
}

async function loadAnnouncements(search = '', page = 0) {
    const container = document.getElementById('announcements-list-container');
    container.innerHTML = renderAnnouncementsSkeleton();

    try {
        let endpoint = `/api/announcements?page=${page}&size=10`;
        if (search) endpoint += `&search=${encodeURIComponent(search)}`;

        const data = await apiCall(endpoint);
        container.innerHTML = '';

        if (data.content.length === 0) {
            if (search) {
                container.innerHTML = renderEmptyState("No announcements matching search.", "search", "search-announcements");
            } else {
                container.innerHTML = renderEmptyState("No official announcements posted yet.", "announcements");
            }
            document.getElementById('announcements-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(ann => {
            let tagClass = 'tag-notice';
            let category = 'Circular';
            if (ann.title.toLowerCase().includes('exam')) { tagClass = 'tag-exam'; category = 'Exam'; }
            else if (ann.title.toLowerCase().includes('hackathon') || ann.title.toLowerCase().includes('fest')) { tagClass = 'tag-event'; category = 'Event'; }
            else if (ann.title.toLowerCase().includes('semester')) { tagClass = 'tag-academic'; category = 'Academic'; }

            container.innerHTML += `
                <div class="col-md-6 col-lg-4">
                    <div class="card cch-card h-100">
                        <div class="card-body d-flex flex-column justify-content-between">
                            <div>
                                <span class="category-tag ${tagClass}">${category}</span>
                                <h5 class="card-title text-dark-blue fw-bold mb-2">${ann.title}</h5>
                                <p class="card-text text-muted mb-4" style="font-size: 0.95rem; white-space: pre-line;">${ann.message}</p>
                            </div>
                            <div class="border-top pt-3 mt-3 d-flex justify-content-between align-items-center">
                                <span class="small text-muted"><i class="bi bi-clock"></i> Posted: ${formatDate(ann.createdAt)}</span>
                                <span class="small text-muted"><i class="bi bi-person-badge"></i> ${ann.createdByName}</span>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        });

        renderPagination('announcements-pagination-container', data, (targetPage) => {
            currentAnnouncementsPage = targetPage;
            loadAnnouncements(search, targetPage);
        });

    } catch (err) {
        console.error(err);
    }
}

// ==========================================
// 8. OPPORTUNITIES MODULE
// ==========================================
let currentOpportunitiesPage = 0;
let currentOpportunitiesSearch = '';
let currentOpportunitiesCategory = 'All';
let currentOpportunitiesCompany = '';

function renderOpportunities() {
    renderView('tpl-opportunities', () => {
        loadOpportunities(currentOpportunitiesCategory, currentOpportunitiesSearch, currentOpportunitiesCompany, currentOpportunitiesPage);

        const triggerSearch = () => {
            currentOpportunitiesSearch = document.getElementById('search-opportunities').value;
            currentOpportunitiesCategory = document.getElementById('filter-opportunity-cat').value;
            currentOpportunitiesCompany = document.getElementById('filter-opportunity-company').value;
            currentOpportunitiesPage = 0;
            loadOpportunities(currentOpportunitiesCategory, currentOpportunitiesSearch, currentOpportunitiesCompany, currentOpportunitiesPage);
        };

        // Real-time debounced input for search
        const debouncedSearch = debounce(triggerSearch, 300);
        const searchInput = document.getElementById('search-opportunities');
        if (searchInput) {
            searchInput.addEventListener('input', debouncedSearch);
            searchInput.addEventListener('keypress', (e) => {
                if (e.key === 'Enter') triggerSearch();
            });
        }

        // Real-time debounced input for company filter
        const companyInput = document.getElementById('filter-opportunity-company');
        if (companyInput) {
            companyInput.addEventListener('input', debouncedSearch);
        }

        // Search button click
        const btnSearch = document.getElementById('btn-search-opportunities');
        if (btnSearch) btnSearch.addEventListener('click', triggerSearch);

        // Category filter change
        const catSelect = document.getElementById('filter-opportunity-cat');
        if (catSelect) catSelect.addEventListener('change', triggerSearch);

        // Clear filter button
        const btnClear = document.getElementById('btn-clear-opportunities-filter');
        if (btnClear) {
            btnClear.addEventListener('click', () => {
                if (searchInput) searchInput.value = '';
                if (catSelect) catSelect.value = 'All';
                if (companyInput) companyInput.value = '';
                currentOpportunitiesSearch = '';
                currentOpportunitiesCategory = 'All';
                currentOpportunitiesCompany = '';
                currentOpportunitiesPage = 0;
                loadOpportunities('All', '', '', 0);
            });
        }
    });
}

async function loadOpportunities(category = 'All', search = '', companyName = '', page = 0) {
    const container = document.getElementById('opportunities-list-container');
    container.innerHTML = renderOpportunitiesSkeleton();

    try {
        let endpoint = `/api/opportunities?page=${page}&size=10`;
        if (category && category !== 'All') endpoint += `&category=${encodeURIComponent(category)}`;
        if (search) endpoint += `&search=${encodeURIComponent(search)}`;
        if (companyName) endpoint += `&companyName=${encodeURIComponent(companyName)}`;

        const data = await apiCall(endpoint);
        container.innerHTML = '';

        if (data.content.length === 0) {
            const hasFilters = search || (category && category !== 'All') || companyName;
            if (hasFilters) {
                container.innerHTML = renderEmptyState("No opportunities found matching search.", "search", "btn-clear-opportunities-filter");
            } else {
                container.innerHTML = renderEmptyState("No career opportunities posted.", "opportunities");
            }
            document.getElementById('opportunities-pagination-container').innerHTML = '';
            return;
        }

        data.content.forEach(opp => {
            let catTag = opp.category.toLowerCase();
            let catClass = 'tag-placement';
            if (catTag === 'hackathon') catClass = 'tag-hackathon';
            else if (catTag === 'internship') catClass = 'tag-internship';
            else if (catTag === 'competition') catClass = 'tag-competition';

            container.innerHTML += `
                <div class="col-md-6 col-lg-4">
                    <div class="card cch-card h-100">
                        <div class="card-body d-flex flex-column justify-content-between">
                            <div>
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="category-tag ${catClass}">${opp.category}</span>
                                    <span class="badge bg-light text-secondary border"><i class="bi bi-building me-1"></i>${opp.companyName || 'Campus Drive'}</span>
                                </div>
                                <h5 class="card-title text-dark-blue fw-bold mb-2">${opp.title}</h5>
                                <p class="card-text text-muted text-truncate-3 mb-4">${opp.description}</p>
                            </div>
                            <div class="border-top pt-3 mt-3 d-flex justify-content-between align-items-center">
                                <span class="small text-danger fw-bold"><i class="bi bi-calendar-x"></i> Deadline: ${formatDate(opp.deadline)}</span>
                                <button class="btn btn-gold btn-sm px-3" onclick="viewOpportunityModal(${opp.id})">View</button>
                            </div>
                        </div>
                    </div>
                </div>
            `;
        });

        renderPagination('opportunities-pagination-container', data, (targetPage) => {
            currentOpportunitiesPage = targetPage;
            loadOpportunities(category, search, companyName, targetPage);
        });

    } catch (err) {
        console.error(err);
    }
}

async function viewOpportunityModal(oppId) {
    const modalEl = document.getElementById('modal-opportunity-view');
    const modal = new bootstrap.Modal(modalEl);
    
    // Set loading placeholders
    document.getElementById('opp-view-title').innerText = 'Loading Specifications...';
    document.getElementById('opp-view-name').innerText = 'Loading Opportunity...';
    document.getElementById('opp-view-date').innerText = 'Loading...';
    document.getElementById('opp-view-desc').innerText = 'Loading details, please wait...';
    
    const badge = document.getElementById('opp-view-badge');
    badge.innerText = 'Loading';
    badge.className = 'category-tag bg-secondary text-white';
    
    modal.show();

    try {
        const opp = await apiCall(`/api/opportunities/${oppId}`);
        document.getElementById('opp-view-title').innerText = `${opp.category} Specifications`;
        document.getElementById('opp-view-name').innerText = opp.title;
        document.getElementById('opp-view-date').innerText = formatDate(opp.deadline);
        document.getElementById('opp-view-desc').innerText = opp.description;
        
        badge.innerText = opp.category;
        badge.className = `category-tag tag-${opp.category.toLowerCase()}`;
    } catch (err) {
        console.error(err);
        document.getElementById('opp-view-desc').innerText = 'Failed to load opportunity details. Please try again.';
    }
}

// ==========================================
// 9. DASHBOARD ROUTER (STUDENT & ADMIN)
// ==========================================
function renderDashboard() {
    if (state.user && state.user.role === 'ROLE_ADMIN') {
        renderView('tpl-admin-dashboard', initAdminDashboard);
    } else {
        renderView('tpl-student-dashboard', initStudentDashboard);
    }
}

// Student Dashboard details
async function initStudentDashboard() {
    document.getElementById('sidebar-student-name').innerText = state.user.email;
    document.getElementById('student-dashboard-welcome').innerText = `Hello, ${state.user.name} 👋`;

    if (state.user && state.user.role === 'ROLE_ADMIN') {
        const adminLink = document.getElementById('side-admin');
        if (adminLink) adminLink.classList.remove('d-none');
    }

    try {
        // Load stats
        const stats = await apiCall('/api/users/stats');
        document.getElementById('stat-student-events').innerText = stats.registeredEventsCount;
        document.getElementById('stat-student-clubs').innerText = stats.joinedClubsCount;
        document.getElementById('stat-student-announcements').innerText = stats.totalAnnouncements;
        document.getElementById('stat-student-opportunities').innerText = stats.totalOpportunities;

        // Load tables
        const eventsTable = document.getElementById('student-events-table-body');
        const clubsTable = document.getElementById('student-clubs-table-body');
        const announcementsList = document.getElementById('student-dashboard-announcements');

        if (eventsTable) eventsTable.innerHTML = '<tr><td colspan="4" class="text-center py-3"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';
        if (clubsTable) clubsTable.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-success spinner-border-sm"></div></td></tr>';
        if (announcementsList) announcementsList.innerHTML = '<div class="text-center py-3"><div class="spinner-border text-warning spinner-border-sm"></div></div>';

        // 1. Registered Events list (Including Registration History: REGISTERED, WAITLISTED, CANCELLED)
        const events = await apiCall('/api/events');
        const userEvents = events.content.filter(e => e.userRegistrationStatus && e.userRegistrationStatus !== 'NONE');
        if (eventsTable) {
            eventsTable.innerHTML = '';
            if (userEvents.length === 0) {
                eventsTable.innerHTML = `<tr><td colspan="4" class="text-center text-muted py-3">No registration history. <a href="#/events">Browse events.</a></td></tr>`;
            } else {
                userEvents.forEach(e => {
                    let statusBadge = '<span class="badge bg-secondary">Not Registered</span>';
                    if (e.userRegistrationStatus === 'REGISTERED') {
                        statusBadge = '<span class="badge bg-success"><i class="bi bi-check-circle me-1"></i>REGISTERED</span>';
                    } else if (e.userRegistrationStatus === 'WAITLISTED') {
                        statusBadge = '<span class="badge bg-warning text-dark"><i class="bi bi-hourglass-split me-1"></i>WAITLISTED</span>';
                    } else if (e.userRegistrationStatus === 'CANCELLED') {
                        statusBadge = '<span class="badge bg-secondary"><i class="bi bi-x-circle me-1"></i>CANCELLED</span>';
                    }

                    const eventDate = new Date(e.date);
                    const hasStarted = eventDate <= new Date();

                    let actionBtn = '';
                    if (e.userRegistrationStatus === 'CANCELLED') {
                        actionBtn = '<span class="small text-muted">Cancelled</span>';
                    } else if (hasStarted) {
                        actionBtn = '<span class="small text-muted" title="Cannot cancel after event starts">Event Started</span>';
                    } else {
                        actionBtn = `<button class="btn btn-outline-danger btn-sm" onclick="cancelStudentDashboardEvent(${e.id})">Cancel Registration</button>`;
                    }

                    eventsTable.innerHTML += `
                        <tr>
                            <td>
                                <a href="#/events/${e.id}" class="fw-semibold text-decoration-none">${e.title}</a>
                                <div class="mt-1">${statusBadge}</div>
                            </td>
                            <td>
                                <div class="small text-dark"><i class="bi bi-calendar-event text-gold me-1"></i> ${formatDateTime(e.date)}</div>
                                <div class="small text-muted"><i class="bi bi-geo-alt me-1"></i> ${e.venue}</div>
                            </td>
                            <td>${e.attendanceStatus === 'PRESENT' ? '<span class="badge bg-success">Present</span>' : e.attendanceStatus === 'ABSENT' ? '<span class="badge bg-danger">Absent</span>' : '<span class="badge bg-secondary">Unmarked</span>'}</td>
                            <td class="text-end">${actionBtn}</td>
                        </tr>
                    `;
                });
            }
        }

        // 2. Joined Clubs list
        const clubs = await apiCall('/api/clubs');
        const joinedClubs = clubs.content.filter(c => c.joined);
        if (clubsTable) {
            clubsTable.innerHTML = '';
            if (joinedClubs.length === 0) {
                clubsTable.innerHTML = `<tr><td colspan="3" class="text-center text-muted py-3">No joined clubs. <a href="#/clubs">Browse clubs.</a></td></tr>`;
            } else {
                joinedClubs.forEach(c => {
                    clubsTable.innerHTML += `
                        <tr>
                            <td class="fw-semibold text-dark-blue">${c.clubName}</td>
                            <td class="small text-muted"><i class="bi bi-people me-1"></i> ${c.memberCount} Members</td>
                            <td class="text-end">
                                <button class="btn btn-outline-danger btn-sm" onclick="leaveStudentDashboardClub(${c.id})">Leave</button>
                            </td>
                        </tr>
                    `;
                });
            }
        }

        // 3. Bulletins list
        const bulletins = await apiCall('/api/announcements?page=0&size=4');
        if (announcementsList) {
            announcementsList.innerHTML = '';
            if (bulletins.content.length === 0) {
                announcementsList.innerHTML = `<p class="text-muted text-center py-3">No bulletins posted.</p>`;
            } else {
                bulletins.content.forEach(b => {
                    announcementsList.innerHTML += `
                        <div class="list-group-item border-0 px-0 py-2.5">
                            <div class="d-flex w-100 justify-content-between align-items-center mb-1">
                                <h6 class="mb-0 fw-bold text-dark-blue">${b.title}</h6>
                                <span class="small text-muted" style="font-size:0.75rem;">${formatDate(b.createdAt)}</span>
                            </div>
                            <p class="mb-0 small text-muted text-truncate-2">${b.message}</p>
                        </div>
                    `;
                });
            }
        }

    } catch (err) {
        console.error(err);
    }
}

async function cancelStudentDashboardEvent(eventId) {
    if (confirm("Are you sure you want to cancel your registration?")) {
        try {
            await apiCall(`/api/events/${eventId}/cancel`, 'POST');
            showToast('Registration status updated to CANCELLED.', 'info');
            initStudentDashboard();
        } catch (err) {
            console.error(err);
        }
    }
}

async function leaveStudentDashboardClub(clubId) {
    if (confirm("Are you sure you want to leave this club?")) {
        try {
            await apiCall(`/api/clubs/${clubId}/leave`, 'POST');
            showToast('You left the club', 'info');
            initStudentDashboard();
        } catch (err) {
            console.error(err);
        }
    }
}

// ==========================================
// 10. ADMIN DASHBOARD MODULE
// ==========================================
async function initAdminDashboard() {
    document.getElementById('sidebar-admin-name').innerText = state.user.email;
    
    // Switch to active tab state
    switchAdminTab(state.currentAdminTab);

    // Dynamic Form binds
    document.getElementById('form-modal-event').onsubmit = handleEventSubmit;
    document.getElementById('form-modal-club').onsubmit = handleClubSubmit;
    document.getElementById('form-modal-announcement').onsubmit = handleAnnouncementSubmit;
    document.getElementById('form-modal-opportunity').onsubmit = handleOpportunitySubmit;
}

// Render Admin Statistics and tables depending on tab clicked
async function switchAdminTab(tabName) {
    state.currentAdminTab = tabName;
    
    // Highlight sidebar links
    document.querySelectorAll('#admin-pills-tab .nav-link').forEach(link => link.classList.remove('active'));
    
    // Hide all panels
    document.getElementById('admin-panel-dashboard').classList.add('d-none');
    document.getElementById('admin-panel-events').classList.add('d-none');
    document.getElementById('admin-panel-clubs').classList.add('d-none');
    document.getElementById('admin-panel-announcements').classList.add('d-none');
    document.getElementById('admin-panel-opportunities').classList.add('d-none');
    document.getElementById('admin-panel-users').classList.add('d-none');

    try {
        if (tabName === 'dashboard') {
            document.getElementById('pill-admin-dashboard').classList.add('active');
            document.getElementById('admin-panel-dashboard').classList.remove('d-none');
            
            // Reload statistics
            const stats = await apiCall('/api/users/stats');
            document.getElementById('stat-admin-events').innerText = stats.totalEvents;
            document.getElementById('stat-admin-clubs').innerText = stats.totalClubs;
            document.getElementById('stat-admin-announcements').innerText = stats.totalAnnouncements;
            document.getElementById('stat-admin-users').innerText = stats.totalUsers;

        } else if (tabName === 'events') {
            document.getElementById('pill-manage-events').classList.add('active');
            document.getElementById('admin-panel-events').classList.remove('d-none');
            loadAdminEventsTable();
        } else if (tabName === 'clubs') {
            document.getElementById('pill-manage-clubs').classList.add('active');
            document.getElementById('admin-panel-clubs').classList.remove('d-none');
            loadAdminClubsTable();
        } else if (tabName === 'announcements') {
            document.getElementById('pill-manage-announcements').classList.add('active');
            document.getElementById('admin-panel-announcements').classList.remove('d-none');
            loadAdminAnnouncementsTable();
        } else if (tabName === 'opportunities') {
            document.getElementById('pill-manage-opportunities').classList.add('active');
            document.getElementById('admin-panel-opportunities').classList.remove('d-none');
            loadAdminOpportunitiesTable();
        } else if (tabName === 'users') {
            document.getElementById('pill-manage-users').classList.add('active');
            document.getElementById('admin-panel-users').classList.remove('d-none');
            loadAdminUsersTable();
        }
    } catch (e) {
        console.error(e);
    }
}

// 10a. Admin Events Operations
async function loadAdminEventsTable() {
    const tbody = document.getElementById('admin-events-table-body');
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3"><div class="spinner-border text-primary spinner-border-sm"></div></td></tr>';
    
    try {
        const data = await apiCall('/api/events?page=0&size=50');
        tbody.innerHTML = '';
        
        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="5" class="text-center text-muted py-3">No events found. Create one.</td></tr>';
            return;
        }

        data.content.forEach(e => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${e.title}</td>
                    <td>${e.venue}</td>
                    <td class="small text-muted">${formatDateTime(e.date)}</td>
                    <td><span class="badge bg-primary">${e.registrationCount} Registrations</span></td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editEventForm(${e.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteEventQuick(${e.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateEventModal() {
    document.getElementById('form-modal-event').reset();
    document.getElementById('modal-event-id').value = '';
    document.getElementById('modal-event-title').innerText = 'Create Campus Event';
    const modal = new bootstrap.Modal(document.getElementById('modal-event'));
    modal.show();
}

async function editEventForm(eventId) {
    try {
        const e = await apiCall(`/api/events/${eventId}`);
        document.getElementById('modal-event-id').value = e.id;
        document.getElementById('modal-event-name').value = e.title;
        document.getElementById('modal-event-desc').value = e.description;
        
        // Format date string for datetime-local input
        const d = new Date(e.date);
        const formattedDate = d.toISOString().slice(0, 16);
        document.getElementById('modal-event-date').value = formattedDate;
        
        document.getElementById('modal-event-venue').value = e.venue;
        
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

    const payload = { title, description, date, venue };
    
    try {
        if (eventId) {
            await apiCall(`/api/events/${eventId}`, 'PUT', payload);
            showToast('Event updated successfully!', 'success');
        } else {
            await apiCall('/api/events', 'POST', payload);
            showToast('Event created successfully!', 'success');
        }
        
        // Hide modal
        const modalEl = document.getElementById('modal-event');
        bootstrap.Modal.getInstance(modalEl).hide();
        switchAdminTab('events');
    } catch (err) {
        console.error(err);
    }
}

async function deleteEventQuick(eventId) {
    if (confirm("Are you sure you want to delete this event? This will remove all registrations.")) {
        try {
            await apiCall(`/api/events/${eventId}`, 'DELETE');
            showToast('Event deleted successfully.', 'info');
            loadAdminEventsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// 10b. Admin Clubs Operations
async function loadAdminClubsTable() {
    const tbody = document.getElementById('admin-clubs-table-body');
    tbody.innerHTML = '<tr><td colspan="4" class="text-center py-3"><div class="spinner-border text-success spinner-border-sm"></div></td></tr>';

    try {
        const data = await apiCall('/api/clubs?page=0&size=50');
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">No clubs found. Create one.</td></tr>';
            return;
        }

        data.content.forEach(c => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${c.clubName}</td>
                    <td class="text-truncate" style="max-width: 250px;">${c.description}</td>
                    <td><span class="badge bg-success">${c.memberCount} Members</span></td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editClubForm(${c.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteClubQuick(${c.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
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
        const c = await apiCall(`/api/clubs/${clubId}`);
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
            await apiCall(`/api/clubs/${clubId}`, 'PUT', payload);
            showToast('Club updated successfully!', 'success');
        } else {
            await apiCall('/api/clubs', 'POST', payload);
            showToast('Club created successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-club');
        bootstrap.Modal.getInstance(modalEl).hide();
        switchAdminTab('clubs');
    } catch (err) {
        console.error(err);
    }
}

async function deleteClubQuick(clubId) {
    if (confirm("Are you sure you want to delete this club? This will remove all member registrations.")) {
        try {
            await apiCall(`/api/clubs/${clubId}`, 'DELETE');
            showToast('Club deleted.', 'info');
            loadAdminClubsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// 10c. Admin Announcement Operations
async function loadAdminAnnouncementsTable() {
    const tbody = document.getElementById('admin-announcements-table-body');
    tbody.innerHTML = '<tr><td colspan="3" class="text-center py-3"><div class="spinner-border text-warning spinner-border-sm"></div></td></tr>';

    try {
        const data = await apiCall('/api/announcements?page=0&size=50');
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="3" class="text-center text-muted py-3">No announcements found.</td></tr>';
            return;
        }

        data.content.forEach(a => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${a.title}</td>
                    <td class="small text-muted">${formatDate(a.createdAt)}</td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editAnnouncementForm(${a.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteAnnouncementQuick(${a.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateAnnouncementModal() {
    document.getElementById('form-modal-announcement').reset();
    document.getElementById('modal-announcement-id').value = '';
    document.getElementById('modal-announcement-title').innerText = 'Post Campus Notice';
    const modal = new bootstrap.Modal(document.getElementById('modal-announcement'));
    modal.show();
}

async function editAnnouncementForm(annId) {
    try {
        const a = await apiCall(`/api/announcements/${annId}`);
        document.getElementById('modal-announcement-id').value = a.id;
        document.getElementById('modal-announcement-name').value = a.title;
        document.getElementById('modal-announcement-msg').value = a.message;

        document.getElementById('modal-announcement-title').innerText = 'Edit Bulletin';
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
    const message = document.getElementById('modal-announcement-msg').value;

    const payload = { title, message };

    try {
        if (annId) {
            await apiCall(`/api/announcements/${annId}`, 'PUT', payload);
            showToast('Announcement updated successfully!', 'success');
        } else {
            await apiCall('/api/announcements', 'POST', payload);
            showToast('Announcement posted successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-announcement');
        bootstrap.Modal.getInstance(modalEl).hide();
        switchAdminTab('announcements');
    } catch (err) {
        console.error(err);
    }
}

async function deleteAnnouncementQuick(annId) {
    if (confirm("Are you sure you want to delete this notice?")) {
        try {
            await apiCall(`/api/announcements/${annId}`, 'DELETE');
            showToast('Announcement deleted.', 'info');
            loadAdminAnnouncementsTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// 10d. Admin Opportunities Operations
async function loadAdminOpportunitiesTable() {
    const tbody = document.getElementById('admin-opportunities-table-body');
    tbody.innerHTML = '<tr><td colspan="4" class="text-center py-3"><div class="spinner-border text-info spinner-border-sm"></div></td></tr>';

    try {
        const data = await apiCall('/api/opportunities?page=0&size=50');
        tbody.innerHTML = '';

        if (data.content.length === 0) {
            tbody.innerHTML = '<tr><td colspan="4" class="text-center text-muted py-3">No opportunities found.</td></tr>';
            return;
        }

        data.content.forEach(o => {
            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold text-dark-blue">${o.title}</td>
                    <td><span class="badge bg-secondary">${o.category}</span></td>
                    <td class="small text-danger fw-bold">${formatDate(o.deadline)}</td>
                    <td class="text-end">
                        <button class="btn btn-outline-primary btn-sm me-1" onclick="editOpportunityForm(${o.id})"><i class="bi bi-pencil"></i></button>
                        <button class="btn btn-outline-danger btn-sm" onclick="deleteOpportunityQuick(${o.id})"><i class="bi bi-trash"></i></button>
                    </td>
                </tr>
            `;
        });
    } catch (err) {
        console.error(err);
    }
}

function showCreateOpportunityModal() {
    document.getElementById('form-modal-opportunity').reset();
    document.getElementById('modal-opportunity-id').value = '';
    document.getElementById('modal-opportunity-title').innerText = 'Post Career Opportunity';
    const modal = new bootstrap.Modal(document.getElementById('modal-opportunity'));
    modal.show();
}

async function editOpportunityForm(oppId) {
    try {
        const o = await apiCall(`/api/opportunities/${oppId}`);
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
            await apiCall(`/api/opportunities/${oppId}`, 'PUT', payload);
            showToast('Opportunity specifications updated!', 'success');
        } else {
            await apiCall('/api/opportunities', 'POST', payload);
            showToast('Opportunity posted successfully!', 'success');
        }

        const modalEl = document.getElementById('modal-opportunity');
        bootstrap.Modal.getInstance(modalEl).hide();
        switchAdminTab('opportunities');
    } catch (err) {
        console.error(err);
    }
}

async function deleteOpportunityQuick(oppId) {
    if (confirm("Are you sure you want to delete this listing?")) {
        try {
            await apiCall(`/api/opportunities/${oppId}`, 'DELETE');
            showToast('Opportunity removed.', 'info');
            loadAdminOpportunitiesTable();
        } catch (err) {
            console.error(err);
        }
    }
}

// 10e. Admin Users Operations
async function loadAdminUsersTable() {
    const tbody = document.getElementById('admin-users-table-body');
    tbody.innerHTML = '<tr><td colspan="5" class="text-center py-3"><div class="spinner-border text-secondary spinner-border-sm"></div></td></tr>';

    try {
        const data = await apiCall('/api/users?page=0&size=100');
        tbody.innerHTML = '';

        data.content.forEach(u => {
            // Cannot delete yourself
            let deleteBtn = `<button class="btn btn-outline-danger btn-sm" onclick="deleteUserQuick(${u.id})"><i class="bi bi-trash"></i></button>`;
            if (u.email === state.user.email) {
                deleteBtn = `<span class="badge bg-secondary">Current User</span>`;
            }

            tbody.innerHTML += `
                <tr>
                    <td class="fw-bold">${u.name}</td>
                    <td>${u.email}</td>
                    <td class="small text-muted">${u.department || 'N/A'}</td>
                    <td><span class="badge bg-${u.role === 'ROLE_ADMIN' ? 'danger' : 'success'}">${u.role.replace('ROLE_', '')}</span></td>
                    <td class="text-end">${deleteBtn}</td>
                </tr>
            `;
        });
    } catch (err) {
        console.error(err);
    }
}

async function deleteUserQuick(userId) {
    if (confirm("Are you sure you want to remove this user from database? This action is irreversible and drops all their registrations.")) {
        try {
            await apiCall(`/api/users/${userId}`, 'DELETE');
            showToast('User removed successfully.', 'info');
            loadAdminUsersTable();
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
                <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-page-prev"><i class="bi bi-chevron-left"></i> Previous</a>
            </li>
        `;

        for (let i = 0; i < pageData.totalPages; i++) {
            html += `
                <li class="page-item ${pageData.number === i ? 'active' : ''}">
                    <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-page-num-${i}">${i + 1}</a>
                </li>
            `;
        }

        // Next Page
        html += `
            <li class="page-item ${pageData.last ? 'disabled' : ''}">
                <a class="page-link" href="#" onclick="event.preventDefault();" id="${containerId}-page-next">Next <i class="bi bi-chevron-right"></i></a>
            </li>
        `;

        html += `</ul></nav>`;
    }

    html += `</div>`;
    container.innerHTML = html;

    // Attach click events safely
    if (pageData.totalPages > 1) {
        if (!pageData.first) {
            const prevBtn = document.getElementById(`${containerId}-page-prev`);
            if (prevBtn) prevBtn.addEventListener('click', () => onPageClick(pageData.number - 1));
        }
        if (!pageData.last) {
            const nextBtn = document.getElementById(`${containerId}-page-next`);
            if (nextBtn) nextBtn.addEventListener('click', () => onPageClick(pageData.number + 1));
        }
        for (let i = 0; i < pageData.totalPages; i++) {
            const numBtn = document.getElementById(`${containerId}-page-num-${i}`);
            if (numBtn) numBtn.addEventListener('click', () => onPageClick(i));
        }
    }
}

// ==========================================
// 11. STUDENT PROFILE MODULE
// ==========================================
let currentProfileData = null;
let isProfileEditMode = false;

async function initProfile() {
    updateNavState();
    await fetchAndRenderProfile();
    setupProfileEventListeners();
}

async function fetchAndRenderProfile() {
    try {
        const profile = await apiCall('/api/student/profile');
        currentProfileData = profile;
        populateProfileFields(profile);
    } catch (err) {
        console.error("Failed to load profile:", err);
    }
}

function populateProfileFields(p) {
    if (!p) return;

    // Header Display
    const headerName = document.getElementById('header-profile-name');
    if (headerName) headerName.innerText = p.fullName || (state.user ? state.user.name : 'Student Profile');

    const headerDeptYear = document.getElementById('header-profile-dept-year');
    if (headerDeptYear) headerDeptYear.innerHTML = `<i class="bi bi-mortarboard me-1 text-gold"></i> ${p.department || 'N/A'} | ${p.yearOfStudy || 'N/A'}`;

    const headerReg = document.getElementById('header-profile-reg');
    if (headerReg) headerReg.innerText = p.registerNumber ? `Reg: ${p.registerNumber}` : 'Reg: Not Set';

    // Profile Photo
    const previewImg = document.getElementById('profile-img-preview');
    if (previewImg) {
        if (p.profilePhotoPath && p.profilePhotoPath.trim() !== '') {
            previewImg.src = p.profilePhotoPath;
        } else {
            const defaultName = encodeURIComponent(p.fullName || (state.user ? state.user.name : 'Student'));
            previewImg.src = `https://ui-avatars.com/api/?name=${defaultName}&background=0b1c3a&color=f5b800&size=128`;
        }
    }

    // Form inputs
    const setVal = (id, val) => {
        const el = document.getElementById(id);
        if (el) el.value = val || '';
    };

    setVal('profile-fullName', p.fullName);
    setVal('profile-email', p.email || (state.user ? state.user.email : ''));
    setVal('profile-registerNumber', p.registerNumber);
    
    if (p.department) setVal('profile-department', p.department);
    if (p.yearOfStudy) setVal('profile-yearOfStudy', p.yearOfStudy);
    
    setVal('profile-phoneNumber', p.phoneNumber);
}

function setupProfileEventListeners() {
    const toggleBtn = document.getElementById('btn-toggle-edit');
    const cancelBtn = document.getElementById('btn-cancel-edit');
    const form = document.getElementById('form-profile');
    const photoInput = document.getElementById('profile-photo-input');

    if (toggleBtn) {
        toggleBtn.onclick = (e) => {
            e.preventDefault();
            toggleProfileEditMode(true);
        };
    }

    if (cancelBtn) {
        cancelBtn.onclick = (e) => {
            e.preventDefault();
            if (currentProfileData) {
                populateProfileFields(currentProfileData);
            }
            toggleProfileEditMode(false);
        };
    }

    if (photoInput) {
        photoInput.onchange = handlePhotoUpload;
    }

    if (form) {
        form.onsubmit = handleProfileSave;
    }
}

function toggleProfileEditMode(enableEdit) {
    isProfileEditMode = enableEdit;
    const fields = document.querySelectorAll('.profile-field');
    const actionsCard = document.getElementById('profile-actions-card');
    const toggleBtn = document.getElementById('btn-toggle-edit');

    fields.forEach(field => {
        field.disabled = !enableEdit;
    });

    if (enableEdit) {
        if (actionsCard) actionsCard.classList.remove('d-none');
        if (toggleBtn) toggleBtn.classList.add('d-none');
    } else {
        if (actionsCard) actionsCard.classList.add('d-none');
        if (toggleBtn) toggleBtn.classList.remove('d-none');
    }
}

async function handlePhotoUpload(e) {
    const file = e.target.files[0];
    if (!file) return;

    // Validate size (5MB)
    if (file.size > 5 * 1024 * 1024) {
        showToast('Image size exceeds maximum limit of 5MB', 'danger');
        e.target.value = '';
        return;
    }

    // Validate type
    const validTypes = ['image/jpeg', 'image/jpg', 'image/png'];
    const validExts = ['.jpg', '.jpeg', '.png'];
    const fileName = file.name.toLowerCase();
    const isValidExt = validExts.some(ext => fileName.endsWith(ext));

    if (!validTypes.includes(file.type.toLowerCase()) && !isValidExt) {
        showToast('Only JPG, JPEG, and PNG images are allowed', 'danger');
        e.target.value = '';
        return;
    }

    const formData = new FormData();
    formData.append('file', file);

    try {
        showToast('Uploading profile photo...', 'info');
        const response = await fetch(`${API_BASE}/api/student/profile/photo`, {
            method: 'POST',
            headers: {
                'Authorization': `Bearer ${state.token}`
            },
            body: formData
        });

        const result = await response.json();
        if (!response.ok) {
            throw new Error(result.message || 'Failed to upload photo');
        }

        currentProfileData = result;
        populateProfileFields(result);
        showToast('Profile photo updated successfully!', 'success');
    } catch (err) {
        showToast(err.message || 'Error uploading photo', 'danger');
    } finally {
        e.target.value = '';
    }
}

async function handleProfileSave(e) {
    e.preventDefault();

    const fullName = document.getElementById('profile-fullName').value.trim();
    const registerNumber = document.getElementById('profile-registerNumber').value.trim();
    const department = document.getElementById('profile-department').value;
    const yearOfStudy = document.getElementById('profile-yearOfStudy').value;
    const phoneNumber = document.getElementById('profile-phoneNumber').value.trim();

    // Validation checks
    if (!fullName) {
        showToast('Full Name is required', 'danger');
        return;
    }
    if (!registerNumber) {
        showToast('Register Number is required', 'danger');
        return;
    }
    if (!department) {
        showToast('Department is required', 'danger');
        return;
    }
    if (!yearOfStudy) {
        showToast('Year of Study is required', 'danger');
        return;
    }

    if (phoneNumber && !/^[0-9]{10}$/.test(phoneNumber)) {
        showToast('Phone number must be a valid 10-digit number', 'danger');
        return;
    }

    const payload = {
        fullName,
        email: state.user ? state.user.email : '',
        registerNumber,
        department,
        yearOfStudy,
        phoneNumber
    };

    try {
        const updatedProfile = await apiCall('/api/student/profile', 'PUT', payload);
        currentProfileData = updatedProfile;

        // Sync local user object state
        if (state.user) {
            state.user.name = updatedProfile.fullName;
            state.user.department = updatedProfile.department;
            state.user.year = updatedProfile.yearOfStudy;
            localStorage.setItem('user', JSON.stringify(state.user));
        }

        populateProfileFields(updatedProfile);
        toggleProfileEditMode(false);
        updateNavState();
        showToast('Student Profile updated successfully!', 'success');
    } catch (err) {
        console.error("Profile save error:", err);
    }
}

