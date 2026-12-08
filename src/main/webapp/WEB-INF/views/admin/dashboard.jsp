<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="dashboard" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <h1 class="h3 fw-bold mb-1">Platform Administration</h1>
            <p class="text-muted small mb-4">Real-time platform health, enrollment analytics, user governance, and course moderation.</p>

            <div class="row g-3 mb-4">
                <div class="col-6 col-xl-3"><div class="ls-stat-card"><div class="small text-muted">Total Users</div><div class="fs-3 fw-bold">${dashboard.totalUsers}</div></div></div>
                <div class="col-6 col-xl-3"><div class="ls-stat-card"><div class="small text-muted">Published Courses</div><div class="fs-3 fw-bold">${dashboard.publishedCourses}</div></div></div>
                <div class="col-6 col-xl-3"><div class="ls-stat-card"><div class="small text-muted">Enrollments</div><div class="fs-3 fw-bold text-primary">${dashboard.totalEnrollments}</div></div></div>
                <div class="col-6 col-xl-3"><div class="ls-stat-card"><div class="small text-muted">Active Sessions</div><div class="fs-3 fw-bold text-success">${dashboard.activeSessions} (${onlineUsers} users)</div></div></div>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-lg-7">
                    <div class="ls-surface p-4 h-100">
                        <h2 class="h6 fw-bold mb-3">7-Day Enrollment Trend</h2>
                        <canvas id="adminEnrollmentsChart" height="140"
                                data-labels="<c:out value='${dashboard.enrollLabelsJson}'/>"
                                data-values="<c:out value='${dashboard.enrollValuesJson}'/>"></canvas>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="ls-surface p-4 h-100">
                        <h2 class="h6 fw-bold mb-3">Courses by Category</h2>
                        <canvas id="adminCategoryChart" height="140"
                                data-labels="<c:out value='${dashboard.categoryLabelsJson}'/>"
                                data-values="<c:out value='${dashboard.categoryValuesJson}'/>"></canvas>
                    </div>
                </div>
            </div>

            <!-- User Management -->
            <div class="ls-surface p-4 mb-4">
                <h2 class="h5 fw-bold mb-3">Users</h2>
                <div class="table-responsive">
                    <table class="table table-sm align-middle mb-0">
                        <thead><tr><th>Name</th><th>Email</th><th>Role</th><th>Status</th><th class="text-end">Actions</th></tr></thead>
                        <tbody>
                        <c:forEach items="${dashboard.users}" var="u">
                            <tr>
                                <td class="fw-semibold"><c:out value="${u.fullName}"/></td>
                                <td class="small text-muted"><c:out value="${u.email}"/></td>
                                <td>
                                    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" class="d-flex gap-1 align-items-center">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="action" value="changeRole">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <select name="role" class="form-select form-select-sm" style="width: auto;" aria-label="Role for <c:out value='${u.fullName}'/>" ${u.id == currentUser.id ? 'disabled' : ''}>
                                            <option value="STUDENT" ${u.roleName == 'STUDENT' ? 'selected' : ''}>STUDENT</option>
                                            <option value="INSTRUCTOR" ${u.roleName == 'INSTRUCTOR' ? 'selected' : ''}>INSTRUCTOR</option>
                                            <option value="ADMIN" ${u.roleName == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                                        </select>
                                        <c:if test="${u.id != currentUser.id}">
                                            <button type="submit" class="btn btn-sm btn-outline-primary">Save</button>
                                        </c:if>
                                    </form>
                                </td>
                                <td><span class="badge ${u.active ? 'text-bg-success' : 'text-bg-danger'}">${u.active ? 'Active' : 'Suspended'}</span></td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" class="d-inline">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="action" value="toggleUser">
                                        <input type="hidden" name="userId" value="${u.id}">
                                        <input type="hidden" name="active" value="${!u.active}">
                                        <button type="submit" class="btn btn-sm btn-outline-secondary" ${u.id == currentUser.id ? 'disabled' : ''}>${u.active ? 'Suspend' : 'Activate'}</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <!-- Course Moderation -->
            <div class="ls-surface p-4">
                <h2 class="h5 fw-bold mb-3">Course Catalog Moderation</h2>
                <div class="table-responsive">
                    <table class="table table-sm align-middle mb-0">
                        <thead><tr><th>Course</th><th>Instructor</th><th>Status</th><th>Enrolled</th><th class="text-end">Action</th></tr></thead>
                        <tbody>
                        <c:forEach items="${dashboard.courses}" var="c">
                            <tr>
                                <td class="fw-semibold"><c:out value="${c.title}"/></td>
                                <td class="small text-muted"><c:out value="${c.instructorName}"/></td>
                                <td><span class="badge ${c.status == 'PUBLISHED' ? 'text-bg-success' : 'text-bg-secondary'}"><c:out value="${c.status}"/></span></td>
                                <td><c:out value="${c.enrolledCount}"/></td>
                                <td class="text-end">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" class="d-inline">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="action" value="moderateCourse">
                                        <input type="hidden" name="courseId" value="${c.id}">
                                        <input type="hidden" name="status" value="${c.status == 'PUBLISHED' ? 'ARCHIVED' : 'PUBLISHED'}">
                                        <button type="submit" class="btn btn-sm btn-outline-primary">${c.status == 'PUBLISHED' ? 'Archive' : 'Publish'}</button>
                                    </form>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
