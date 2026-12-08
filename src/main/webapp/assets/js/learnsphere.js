(() => {
    'use strict';

    const ctxPath = document.body.dataset.contextPath || '';
    const csrfMeta = document.querySelector('meta[name="csrf-token"]');
    const csrfToken = csrfMeta ? csrfMeta.getAttribute('content') : '';
    const activeCharts = [];

    // 1. Dark / Light Theme Toggle
    const themeToggle = document.getElementById('themeToggleBtn');
    const themeIcon = document.getElementById('themeToggleIcon');

    function applyTheme(theme) {
        document.documentElement.setAttribute('data-bs-theme', theme);
        localStorage.setItem('ls-theme', theme);
        if (themeIcon) {
            themeIcon.className = theme === 'dark' ? 'bi bi-sun-fill' : 'bi bi-moon-stars-fill';
        }
        if (themeToggle) {
            themeToggle.setAttribute('aria-pressed', theme === 'dark' ? 'true' : 'false');
            themeToggle.setAttribute('aria-label', theme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme');
        }
        updateChartsTheme(theme);
    }

    function chartColors(theme) {
        const isDark = theme === 'dark';
        return {
            text: isDark ? '#cbd5e1' : '#475569',
            grid: isDark ? 'rgba(148, 163, 184, 0.14)' : 'rgba(15, 23, 42, 0.08)'
        };
    }

    function updateChartsTheme(theme) {
        const colors = chartColors(theme);
        activeCharts.forEach((chart) => {
            if (chart.options.scales) {
                Object.values(chart.options.scales).forEach((axis) => {
                    if (axis.ticks) axis.ticks.color = colors.text;
                    if (axis.grid) axis.grid.color = colors.grid;
                });
            }
            if (chart.options.plugins?.legend?.labels) {
                chart.options.plugins.legend.labels.color = colors.text;
            }
            chart.update();
        });
    }

    applyTheme(localStorage.getItem('ls-theme') || 'light');

    if (themeToggle) {
        themeToggle.addEventListener('click', () => {
            const current = document.documentElement.getAttribute('data-bs-theme') || 'light';
            applyTheme(current === 'dark' ? 'light' : 'dark');
        });
    }

    // 2. Toast Notifications Helper
    function showToast(message, variant = 'primary') {
        const container = document.getElementById('lsToastContainer');
        if (!container) return;
        const el = document.createElement('div');
        el.className = `toast align-items-center text-bg-${variant} border-0`;
        el.setAttribute('role', 'alert');
        el.setAttribute('aria-live', 'assertive');
        el.setAttribute('aria-atomic', 'true');
        el.innerHTML = `
            <div class="d-flex">
                <div class="toast-body"></div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast" aria-label="Close"></button>
            </div>`;
        el.querySelector('.toast-body').textContent = message;
        container.appendChild(el);
        const toast = new bootstrap.Toast(el, { delay: 3800 });
        toast.show();
        el.addEventListener('hidden.bs.toast', () => el.remove());
    }
    window.LearnSphereToast = showToast;

    // 3. Bootstrap Client-Side Validation & Password Match Check
    const passInput = document.querySelector('.js-password-primary');
    const confirmInput = document.querySelector('.js-password-confirm');
    if (passInput && confirmInput) {
        const syncMatch = () => {
            confirmInput.setCustomValidity(
                confirmInput.value && confirmInput.value !== passInput.value
                    ? 'Passwords do not match.'
                    : ''
            );
        };
        passInput.addEventListener('input', syncMatch);
        confirmInput.addEventListener('input', syncMatch);
    }

    document.querySelectorAll('.needs-validation').forEach((form) => {
        form.addEventListener('submit', (event) => {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        }, false);
    });

    // 4. AJAX Notifications Drawer
    const notifBtn = document.getElementById('notifBellBtn');
    const notifList = document.getElementById('notifDropdownList');
    const notifBadge = document.getElementById('notifUnreadBadge');
    const markAllBtn = document.getElementById('markAllReadBtn');

    async function loadNotifications() {
        if (!notifList) return;
        try {
            const res = await fetch(`${ctxPath}/api/notifications`, { credentials: 'same-origin' });
            if (!res.ok) {
                notifList.innerHTML = '<div class="px-3 py-3 text-center text-muted small">Unable to load notifications.</div>';
                return;
            }
            const json = await res.json();
            if (!json.success) return;
            const { unreadCount, items } = json.data;
            if (notifBadge) {
                notifBadge.textContent = unreadCount;
                notifBadge.classList.toggle('d-none', unreadCount === 0);
            }
            notifList.innerHTML = '';
            if (!items || items.length === 0) {
                notifList.innerHTML = '<div class="px-3 py-4 text-center text-muted small">All caught up! No notifications yet.</div>';
                return;
            }
            items.forEach((n) => {
                const a = document.createElement('a');
                const safeTarget = (n.targetUrl && n.targetUrl.startsWith('/') && !n.targetUrl.startsWith('//'))
                    ? `${ctxPath}${n.targetUrl}`
                    : '#';
                a.setAttribute('href', safeTarget);
                a.className = `dropdown-item py-2 px-3 border-bottom ${n.read ? 'opacity-75' : 'fw-semibold'}`;
                const titleDiv = document.createElement('div');
                titleDiv.className = 'small';
                titleDiv.textContent = n.title;
                const msgDiv = document.createElement('div');
                msgDiv.className = 'text-muted text-wrap';
                msgDiv.style.fontSize = '0.78rem';
                msgDiv.textContent = n.message;
                a.appendChild(titleDiv);
                a.appendChild(msgDiv);
                notifList.appendChild(a);
            });
        } catch (err) {
            notifList.innerHTML = '<div class="px-3 py-3 text-center text-muted small">Unable to load notifications.</div>';
        }
    }

    if (notifBtn) {
        notifBtn.addEventListener('click', loadNotifications);
    }
    if (markAllBtn) {
        markAllBtn.addEventListener('click', async (e) => {
            e.preventDefault();
            e.stopPropagation();
            try {
                const res = await fetch(`${ctxPath}/api/notifications/read`, {
                    method: 'POST',
                    headers: { 'X-CSRF-Token': csrfToken },
                    credentials: 'same-origin'
                });
                if (!res.ok) {
                    throw new Error('Request failed');
                }
                loadNotifications();
                showToast('All notifications marked as read.', 'success');
            } catch (err) {
                showToast('Could not mark notifications as read.', 'danger');
            }
        });
    }

    // 5. AJAX Wishlist Toggle
    document.addEventListener('click', async (e) => {
        const btn = e.target.closest('.js-wishlist-toggle');
        if (!btn) return;
        e.preventDefault();
        const courseId = btn.dataset.courseId;
        try {
            const body = new URLSearchParams({ courseId });
            const res = await fetch(`${ctxPath}/api/wishlist/toggle`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                    'X-CSRF-Token': csrfToken
                },
                body: body.toString(),
                credentials: 'same-origin'
            });
            if (res.status === 401) {
                window.location.href = `${ctxPath}/login`;
                return;
            }
            const json = await res.json();
            if (json.success) {
                const saved = json.data.saved;
                const icon = btn.querySelector('i');
                if (icon) {
                    icon.className = saved ? 'bi bi-heart-fill text-danger' : 'bi bi-heart';
                }
                btn.setAttribute('aria-pressed', saved ? 'true' : 'false');
                showToast(json.message, saved ? 'success' : 'secondary');
            }
        } catch (err) {
            showToast('Could not update wishlist.', 'danger');
        }
    });

    // 6. Live AJAX Catalog Search (with Skeleton Loader)
    const catalogForm = document.getElementById('catalogFilterForm');
    const catalogSearchInput = document.getElementById('catalogSearchInput');
    const catalogGrid = document.getElementById('catalogCourseGrid');
    let searchTimer = null;

    function renderSkeletons() {
        if (!catalogGrid) return;
        catalogGrid.innerHTML = Array.from({ length: 3 }).map(() => `
            <div class="col-md-6 col-lg-4">
                <div class="ls-course-card p-3">
                    <div class="ls-skeleton mb-3" style="height: 165px;"></div>
                    <div class="ls-skeleton mb-2" style="height: 18px; width: 70%;"></div>
                    <div class="ls-skeleton mb-3" style="height: 14px; width: 95%;"></div>
                    <div class="ls-skeleton mt-auto" style="height: 36px;"></div>
                </div>
            </div>`).join('');
    }

    function buildSafeCourseCard(c) {
        const col = document.createElement('div');
        col.className = 'col-md-6 col-lg-4';

        const card = document.createElement('article');
        card.className = 'ls-course-card';

        const imgWrap = document.createElement('div');
        imgWrap.className = 'position-relative';

        const img = document.createElement('img');
        const thumbPath = (c.thumbnailUrl && c.thumbnailUrl.startsWith('/') && !c.thumbnailUrl.startsWith('//'))
            ? `${ctxPath}${c.thumbnailUrl}`
            : `${ctxPath}/assets/images/courses/java-systems.svg`;
        img.setAttribute('src', thumbPath);
        img.setAttribute('alt', c.title || 'Course cover');
        img.className = 'ls-course-thumb';
        imgWrap.appendChild(img);

        const wishBtn = document.createElement('button');
        wishBtn.type = 'button';
        wishBtn.className = 'btn ls-theme-btn btn-sm rounded-circle position-absolute top-0 end-0 m-2 shadow-sm js-wishlist-toggle';
        wishBtn.dataset.courseId = c.id;
        wishBtn.setAttribute('aria-label', 'Save course to wishlist');
        wishBtn.setAttribute('aria-pressed', 'false');
        const heart = document.createElement('i');
        heart.className = 'bi bi-heart';
        heart.setAttribute('aria-hidden', 'true');
        wishBtn.appendChild(heart);
        imgWrap.appendChild(wishBtn);
        card.appendChild(imgWrap);

        const body = document.createElement('div');
        body.className = 'p-3 d-flex flex-column flex-grow-1';

        const badgeRow = document.createElement('div');
        badgeRow.className = 'd-flex justify-content-between align-items-center mb-2';
        const catBadge = document.createElement('span');
        catBadge.className = 'badge badge-ls-soft';
        catBadge.textContent = c.categoryName || '';
        const lvlBadge = document.createElement('span');
        lvlBadge.className = 'badge text-bg-secondary';
        lvlBadge.textContent = c.level || '';
        badgeRow.appendChild(catBadge);
        badgeRow.appendChild(lvlBadge);
        body.appendChild(badgeRow);

        const titleEl = document.createElement('h2');
        titleEl.className = 'h6 fw-bold mb-1';
        titleEl.textContent = c.title || '';
        body.appendChild(titleEl);

        const subEl = document.createElement('p');
        subEl.className = 'text-muted small mb-3';
        subEl.textContent = c.subtitle || '';
        body.appendChild(subEl);

        const metaEl = document.createElement('div');
        metaEl.className = 'small text-muted mb-3';
        const mins = Number(c.durationMinutes || 0);
        const hrs = Math.floor(mins / 60);
        const rem = mins % 60;
        const durText = hrs === 0 ? `${rem}m` : (rem === 0 ? `${hrs}h` : `${hrs}h ${rem}m`);
        metaEl.textContent = `${c.instructorName || ''} · ${durText} · ★ ${Number(c.averageRating || 0).toFixed(1)}`;
        body.appendChild(metaEl);

        const footer = document.createElement('div');
        footer.className = 'mt-auto d-flex justify-content-between align-items-center pt-2 border-top';
        const priceEl = document.createElement('span');
        priceEl.className = 'fw-bold';
        priceEl.textContent = Number(c.price) > 0 ? `$${Number(c.price).toFixed(0)}` : 'Free';
        const link = document.createElement('a');
        link.setAttribute('href', `${ctxPath}/course?id=${encodeURIComponent(c.id)}`);
        link.className = 'btn btn-sm btn-ls-primary';
        link.textContent = 'View Course';
        footer.appendChild(priceEl);
        footer.appendChild(link);
        body.appendChild(footer);

        card.appendChild(body);
        col.appendChild(card);
        return col;
    }

    async function runLiveCatalogSearch() {
        if (!catalogForm || !catalogGrid) return;
        const params = new URLSearchParams(new FormData(catalogForm));
        params.set('page', '1');
        catalogGrid.setAttribute('aria-busy', 'true');
        renderSkeletons();
        const paginationEl = document.getElementById('catalogPagination');
        if (paginationEl) {
            paginationEl.classList.add('d-none');
        }
        try {
            const res = await fetch(`${ctxPath}/api/courses/search?${params.toString()}`, {
                credentials: 'same-origin'
            });
            if (!res.ok) throw new Error('Search request failed');
            const json = await res.json();
            if (!json.success) throw new Error(json.message || 'Search failed');
            const items = json.data.content || [];
            catalogGrid.innerHTML = '';
            if (items.length === 0) {
                catalogGrid.innerHTML = `
                    <div class="col-12">
                        <div class="ls-empty-state">
                            <i class="bi bi-search fs-1 text-muted mb-2 d-block" aria-hidden="true"></i>
                            <h5>No matching courses found</h5>
                            <p class="text-muted mb-0">Try adjusting your search keywords or clearing filters.</p>
                        </div>
                    </div>`;
                return;
            }
            items.forEach((c) => catalogGrid.appendChild(buildSafeCourseCard(c)));
        } catch (err) {
            catalogGrid.innerHTML = `
                <div class="col-12">
                    <div class="ls-empty-state" role="alert">
                        <i class="bi bi-exclamation-triangle fs-1 text-warning mb-2 d-block" aria-hidden="true"></i>
                        <h5>Unable to load courses</h5>
                        <p class="text-muted small mb-3">A network or server error interrupted live filtering.</p>
                        <button type="button" class="btn btn-sm btn-ls-primary js-retry-catalog">Retry Search</button>
                    </div>
                </div>`;
            const retryBtn = catalogGrid.querySelector('.js-retry-catalog');
            if (retryBtn) {
                retryBtn.addEventListener('click', runLiveCatalogSearch);
            }
            showToast('Search temporarily unavailable.', 'warning');
        } finally {
            catalogGrid.removeAttribute('aria-busy');
        }
    }

    if (catalogSearchInput) {
        catalogSearchInput.addEventListener('input', () => {
            clearTimeout(searchTimer);
            searchTimer = setTimeout(runLiveCatalogSearch, 300);
        });
    }
    ['categoryFilter', 'levelFilter', 'sortFilter'].forEach((id) => {
        const el = document.getElementById(id);
        if (el) {
            el.addEventListener('change', runLiveCatalogSearch);
        }
    });

    // 7. Learning Player Progress Button
    const markCompleteBtn = document.getElementById('markLessonCompleteBtn');
    if (markCompleteBtn) {
        markCompleteBtn.addEventListener('click', async () => {
            const courseId = markCompleteBtn.dataset.courseId;
            const lessonId = markCompleteBtn.dataset.lessonId;
            const originalHtml = markCompleteBtn.innerHTML;
            markCompleteBtn.disabled = true;
            markCompleteBtn.innerHTML = '<span class="spinner-border spinner-border-sm me-1" aria-hidden="true"></span>Saving...';
            try {
                const res = await fetch(`${ctxPath}/api/progress`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                        'X-CSRF-Token': csrfToken
                    },
                    body: JSON.stringify({
                        courseId: Number(courseId),
                        lessonId: Number(lessonId),
                        completed: true,
                        positionSeconds: 0,
                        studySeconds: 600
                    }),
                    credentials: 'same-origin'
                });
                const json = await res.json();
                if (!res.ok || !json.success) {
                    throw new Error(json.message || 'Progress update failed');
                }
                const data = json.data;
                const bar = document.getElementById('courseProgressBar');
                const label = document.getElementById('courseProgressLabel');
                if (bar) {
                    bar.style.width = `${data.progressPercent}%`;
                    bar.setAttribute('aria-valuenow', data.progressPercent);
                }
                if (label) {
                    label.textContent = `${data.progressPercent}% (${data.completedLessons}/${data.totalLessons} lessons)`;
                }
                markCompleteBtn.innerHTML = '<i class="bi bi-check-circle-fill me-1"></i> Completed';
                markCompleteBtn.classList.remove('btn-ls-primary');
                markCompleteBtn.classList.add('btn-success');
                const sidebarBadge = document.querySelector(`.ls-lesson-item[data-lesson-id="${lessonId}"] .js-lesson-status`);
                if (sidebarBadge) {
                    sidebarBadge.innerHTML = '<i class="bi bi-check-circle-fill text-success"></i>';
                }
                showToast(data.certificateIssued
                        ? '100% Complete! Your certificate has been issued.'
                        : 'Lesson marked complete!', 'success');
            } catch (err) {
                markCompleteBtn.disabled = false;
                markCompleteBtn.innerHTML = originalHtml;
                showToast(err.message || 'Failed to update progress.', 'danger');
            }
        });
    }

    // 8. Quiz Countdown Timer
    const timerEl = document.getElementById('quizTimerBadge');
    const quizForm = document.getElementById('quizAttemptForm');
    if (timerEl && quizForm) {
        let remainingSeconds = Number(timerEl.dataset.minutes || 15) * 60;
        const tick = () => {
            const mins = Math.floor(remainingSeconds / 60);
            const secs = remainingSeconds % 60;
            timerEl.textContent = `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`;
            if (remainingSeconds <= 60) {
                timerEl.classList.remove('text-bg-primary');
                timerEl.classList.add('text-bg-danger');
            }
            if (remainingSeconds <= 0) {
                clearInterval(interval);
                quizForm.submit();
            }
            remainingSeconds -= 1;
        };
        tick();
        const interval = setInterval(tick, 1000);
    }

    // 9. Chart.js Initializers for Student, Instructor, and Admin Dashboards
    function renderCharts() {
        if (typeof Chart === 'undefined') return;
        const theme = document.documentElement.getAttribute('data-bs-theme') || 'light';
        const colors = chartColors(theme);

        const studyCanvas = document.getElementById('studentStudyChart');
        if (studyCanvas) {
            const labels = JSON.parse(studyCanvas.dataset.labels || '[]');
            const values = JSON.parse(studyCanvas.dataset.values || '[]');
            activeCharts.push(new Chart(studyCanvas, {
                type: 'bar',
                data: {
                    labels,
                    datasets: [{
                        label: 'Minutes Studied',
                        data: values,
                        backgroundColor: 'rgba(79, 70, 229, 0.82)',
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { display: false } },
                    scales: {
                        x: { ticks: { color: colors.text }, grid: { color: colors.grid } },
                        y: { beginAtZero: true, ticks: { color: colors.text }, grid: { color: colors.grid } }
                    }
                }
            }));
        }

        const quizCanvas = document.getElementById('instructorQuizChart');
        if (quizCanvas) {
            const labels = JSON.parse(quizCanvas.dataset.labels || '[]');
            const values = JSON.parse(quizCanvas.dataset.values || '[]');
            activeCharts.push(new Chart(quizCanvas, {
                type: 'bar',
                data: {
                    labels,
                    datasets: [{
                        label: 'Avg Quiz Score (%)',
                        data: values,
                        backgroundColor: 'rgba(13, 148, 136, 0.82)',
                        borderRadius: 8
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { labels: { color: colors.text } } },
                    scales: {
                        x: { ticks: { color: colors.text }, grid: { color: colors.grid } },
                        y: { beginAtZero: true, max: 100, ticks: { color: colors.text }, grid: { color: colors.grid } }
                    }
                }
            }));
        }

        const adminEnrollCanvas = document.getElementById('adminEnrollmentsChart');
        if (adminEnrollCanvas) {
            activeCharts.push(new Chart(adminEnrollCanvas, {
                type: 'line',
                data: {
                    labels: JSON.parse(adminEnrollCanvas.dataset.labels || '[]'),
                    datasets: [{
                        label: 'Enrollments',
                        data: JSON.parse(adminEnrollCanvas.dataset.values || '[]'),
                        borderColor: '#6366f1',
                        backgroundColor: 'rgba(99, 102, 241, 0.16)',
                        fill: true,
                        tension: 0.35
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { labels: { color: colors.text } } },
                    scales: {
                        x: { ticks: { color: colors.text }, grid: { color: colors.grid } },
                        y: { beginAtZero: true, ticks: { precision: 0, color: colors.text }, grid: { color: colors.grid } }
                    }
                }
            }));
        }

        const adminCategoryCanvas = document.getElementById('adminCategoryChart');
        if (adminCategoryCanvas) {
            activeCharts.push(new Chart(adminCategoryCanvas, {
                type: 'doughnut',
                data: {
                    labels: JSON.parse(adminCategoryCanvas.dataset.labels || '[]'),
                    datasets: [{
                        data: JSON.parse(adminCategoryCanvas.dataset.values || '[]'),
                        backgroundColor: ['#4f46e5', '#0d9488', '#f59e0b', '#ec4899', '#3b82f6']
                    }]
                },
                options: {
                    responsive: true,
                    plugins: { legend: { labels: { color: colors.text } } }
                }
            }));
        }
    }
    renderCharts();
})();
