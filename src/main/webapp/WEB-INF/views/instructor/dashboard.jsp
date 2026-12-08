<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="dashboard" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
                <div>
                    <h1 class="h3 fw-bold mb-1">Instructor Studio</h1>
                    <p class="text-muted small mb-0">Manage your courses, quiz performance, and student submissions.</p>
                </div>
                <a href="${pageContext.request.contextPath}/instructor/course-builder" class="btn btn-ls-primary btn-sm">
                    <i class="bi bi-plus-lg me-1"></i>New Course
                </a>
            </div>

            <div class="row g-3 mb-4">
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card">
                        <div class="small text-muted">Courses Authored</div>
                        <div class="fs-3 fw-bold">${dashboard.courses.size()}</div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card">
                        <div class="small text-muted">Total Enrollments</div>
                        <div class="fs-3 fw-bold">${dashboard.totalStudents}</div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card">
                        <div class="small text-muted">Estimated Revenue</div>
                        <div class="fs-3 fw-bold text-success">$${dashboard.estimatedRevenue}</div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card">
                        <div class="small text-muted">Pending Submissions</div>
                        <div class="fs-3 fw-bold text-warning">${dashboard.pendingGradingCount}</div>
                    </div>
                </div>
            </div>

            <div class="ls-surface p-4 mb-4">
                <h2 class="h6 fw-bold mb-3">Quiz Performance by Course (%)</h2>
                <canvas id="instructorQuizChart" height="100"
                        data-labels="<c:out value='${dashboard.quizLabelsJson}'/>"
                        data-values="<c:out value='${dashboard.quizValuesJson}'/>"></canvas>
            </div>

            <div class="ls-surface p-4">
                <h2 class="h5 fw-bold mb-3">Your Courses</h2>
                <c:choose>
                    <c:when test="${empty dashboard.courses}">
                        <div class="ls-empty-state">
                            <i class="bi bi-easel fs-1 text-muted mb-2 d-block"></i>
                            <h5>No courses created yet</h5>
                            <p class="text-muted small mb-3">Build your first structured course with video lessons, quizzes, and assignments.</p>
                            <a href="${pageContext.request.contextPath}/instructor/course-builder" class="btn btn-ls-primary btn-sm">Create Your First Course</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-responsive">
                            <table class="table align-middle mb-0">
                                <thead>
                                <tr><th>Course</th><th>Status</th><th>Students</th><th>Rating</th><th class="text-end">Actions</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${dashboard.courses}" var="c">
                                    <tr>
                                        <td>
                                            <div class="fw-semibold"><c:out value="${c.title}"/></div>
                                            <div class="small text-muted"><c:out value="${c.categoryName}"/> · <c:out value="${c.level.label}"/></div>
                                        </td>
                                        <td><span class="badge ${c.status == 'PUBLISHED' ? 'text-bg-success' : 'text-bg-secondary'}"><c:out value="${c.status}"/></span></td>
                                        <td><c:out value="${c.enrolledCount}"/> / <c:out value="${c.maxSeats}"/></td>
                                        <td><i class="bi bi-star-fill text-warning me-1"></i><c:out value="${c.averageRating}"/></td>
                                        <td class="text-end">
                                            <a href="${pageContext.request.contextPath}/instructor/course-builder?courseId=${c.id}"
                                               class="btn btn-sm btn-outline-primary me-1">Edit</a>
                                            <a href="${pageContext.request.contextPath}/export/grades?courseId=${c.id}&type=quizzes"
                                               class="btn btn-sm btn-outline-secondary">CSV Grades</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
