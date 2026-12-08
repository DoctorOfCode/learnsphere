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
                    <h1 class="h3 fw-bold mb-1">Welcome back, <c:out value="${currentUser.fullName}"/></h1>
                    <p class="text-muted small mb-0">Track your active courses, study consistency, and earned credentials.</p>
                </div>
                <a href="${pageContext.request.contextPath}/catalog" class="btn btn-ls-primary btn-sm">
                    <i class="bi bi-plus-lg me-1"></i>Find New Course
                </a>
            </div>

            <!-- KPI Cards -->
            <div class="row g-3 mb-4">
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card d-flex align-items-center gap-3">
                        <div class="ls-stat-icon" style="background: var(--ls-primary-soft); color: var(--ls-primary);">
                            <i class="bi bi-journal-bookmark-fill"></i>
                        </div>
                        <div>
                            <div class="fs-4 fw-bold">${dashboard.enrollments.size()}</div>
                            <div class="small text-muted">Enrolled Courses</div>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card d-flex align-items-center gap-3">
                        <div class="ls-stat-icon" style="background: rgba(245, 158, 11, 0.15); color: #d97706;">
                            <i class="bi bi-fire"></i>
                        </div>
                        <div>
                            <div class="fs-4 fw-bold"><c:out value="${currentUser.currentStreak}"/>d</div>
                            <div class="small text-muted">Current Streak</div>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card d-flex align-items-center gap-3">
                        <div class="ls-stat-icon" style="background: var(--ls-accent-soft); color: var(--ls-accent);">
                            <i class="bi bi-award-fill"></i>
                        </div>
                        <div>
                            <div class="fs-4 fw-bold">${dashboard.certificates.size()}</div>
                            <div class="small text-muted">Certificates</div>
                        </div>
                    </div>
                </div>
                <div class="col-6 col-xl-3">
                    <div class="ls-stat-card d-flex align-items-center gap-3">
                        <div class="ls-stat-icon" style="background: rgba(236, 72, 153, 0.14); color: #db2777;">
                            <i class="bi bi-patch-check-fill"></i>
                        </div>
                        <div>
                            <div class="fs-4 fw-bold">${dashboard.badges.size()}</div>
                            <div class="small text-muted">Badges Unlocked</div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Continue Where You Left Off -->
            <c:if test="${dashboard.resumeCourse != null}">
                <div class="ls-surface p-4 mb-4 border-primary">
                    <div class="row align-items-center g-3">
                        <div class="col-md-8">
                            <span class="badge badge-ls-accent mb-2">Continue Where You Left Off</span>
                            <h2 class="h5 fw-bold mb-1"><c:out value="${dashboard.resumeCourse.courseTitle}"/></h2>
                            <p class="small text-muted mb-2">
                                <c:if test="${not empty dashboard.resumeCourse.lastLessonTitle}">
                                    Last lesson: <strong><c:out value="${dashboard.resumeCourse.lastLessonTitle}"/></strong> ·
                                </c:if>
                                Progress: <strong><c:out value="${dashboard.resumeCourse.progressPercent}"/>%</strong>
                            </p>
                            <div class="progress" style="height: 8px;">
                                <div class="progress-bar bg-success" role="progressbar"
                                     style="width: ${dashboard.resumeCourse.progressPercent}%"
                                     aria-valuenow="${dashboard.resumeCourse.progressPercent}" aria-valuemin="0" aria-valuemax="100"
                                     aria-label="Course completion progress"></div>
                            </div>
                        </div>
                        <div class="col-md-4 text-md-end">
                            <a href="${pageContext.request.contextPath}/learn?courseId=${dashboard.resumeCourse.courseId}"
                               class="btn btn-ls-primary">
                                <i class="bi bi-play-fill me-1"></i>Resume Lesson
                            </a>
                        </div>
                    </div>
                </div>
            </c:if>

            <div class="row g-4 mb-4">
                <!-- Study Time Chart -->
                <div class="col-lg-7">
                    <div class="ls-surface p-4 h-100">
                        <h2 class="h6 fw-bold mb-3">7-Day Study Activity (Minutes)</h2>
                        <canvas id="studentStudyChart" height="150"
                                data-labels="<c:out value='${dashboard.studyLabelsJson}'/>"
                                data-values="<c:out value='${dashboard.studyValuesJson}'/>"></canvas>
                    </div>
                </div>

                <!-- Badges & Streak Leaderboard -->
                <div class="col-lg-5">
                    <div class="ls-surface p-4 h-100">
                        <h2 class="h6 fw-bold mb-3">Streak Leaderboard</h2>
                        <div class="d-flex flex-column gap-2 mb-3">
                            <c:forEach items="${dashboard.leaderboard}" var="leader" varStatus="st">
                                <div class="d-flex justify-content-between align-items-center p-2 rounded-3 ${leader.id == currentUser.id ? 'border border-primary' : ''}"
                                     style="background: var(--ls-surface-alt);">
                                    <div class="small fw-semibold">
                                        #${st.index + 1} <c:out value="${leader.fullName}"/>
                                    </div>
                                    <span class="badge text-bg-warning">
                                        <i class="bi bi-fire"></i> <c:out value="${leader.currentStreak}"/>d
                                    </span>
                                </div>
                            </c:forEach>
                        </div>
                        <h3 class="h6 fw-bold mb-2">Recent Badges</h3>
                        <div class="d-flex flex-wrap gap-2">
                            <c:forEach items="${dashboard.badges}" var="ub">
                                <span class="badge badge-ls-soft py-2 px-3">
                                    <i class="bi <c:out value='${ub.badge.iconClass}'/> me-1"></i>
                                    <c:out value="${ub.badge.name}"/>
                                </span>
                            </c:forEach>
                            <c:if test="${empty dashboard.badges}">
                                <span class="small text-muted">Complete lessons and quizzes to unlock badges!</span>
                            </c:if>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Enrolled Courses -->
            <div class="ls-surface p-4 mb-4">
                <h2 class="h5 fw-bold mb-3">My Enrolled Courses</h2>
                <c:choose>
                    <c:when test="${empty dashboard.enrollments}">
                        <div class="ls-empty-state">
                            <i class="bi bi-mortarboard fs-1 text-muted mb-2 d-block"></i>
                            <h5>You haven't enrolled in any courses yet</h5>
                            <p class="text-muted small mb-3">Explore our catalog to begin your learning journey.</p>
                            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-ls-primary btn-sm">Browse Catalog</a>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="row g-3">
                            <c:forEach items="${dashboard.enrollments}" var="enr">
                                <div class="col-md-6">
                                    <div class="border rounded-3 p-3 h-100 d-flex flex-column">
                                        <div class="d-flex justify-content-between align-items-start gap-2 mb-2">
                                            <div>
                                                <span class="badge badge-ls-soft mb-1"><c:out value="${enr.categoryName}"/></span>
                                                <h3 class="h6 fw-bold mb-0"><c:out value="${enr.courseTitle}"/></h3>
                                            </div>
                                            <span class="badge ${enr.status == 'COMPLETED' ? 'text-bg-success' : 'text-bg-primary'}">
                                                <c:out value="${enr.status}"/>
                                            </span>
                                        </div>
                                        <div class="small text-muted mb-2">Instructor: <c:out value="${enr.instructorName}"/></div>
                                        <div class="progress mb-2" style="height: 8px;">
                                            <div class="progress-bar" role="progressbar"
                                                 style="width: ${enr.progressPercent}%"
                                                 aria-valuenow="${enr.progressPercent}" aria-valuemin="0" aria-valuemax="100"
                                                 aria-label="Course progress"></div>
                                        </div>
                                        <div class="mt-auto d-flex justify-content-between align-items-center pt-2">
                                            <span class="small fw-semibold"><c:out value="${enr.progressPercent}"/>% complete</span>
                                            <a href="${pageContext.request.contextPath}/learn?courseId=${enr.courseId}" class="btn btn-sm btn-ls-primary">
                                                Open Player
                                            </a>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Personalized Recommendations -->
            <c:if test="${not empty dashboard.recommendations}">
                <div class="ls-surface p-4">
                    <h2 class="h5 fw-bold mb-3">Recommended Next for You</h2>
                    <div class="row g-3">
                        <c:forEach items="${dashboard.recommendations}" var="rec">
                            <div class="col-md-4">
                                <div class="border rounded-3 p-3 h-100 d-flex flex-column">
                                    <span class="badge badge-ls-soft align-self-start mb-2"><c:out value="${rec.categoryName}"/></span>
                                    <h3 class="h6 fw-bold mb-1"><c:out value="${rec.title}"/></h3>
                                    <p class="small text-muted mb-3"><c:out value="${rec.subtitle}"/></p>
                                    <a href="${pageContext.request.contextPath}/course?id=${rec.id}" class="btn btn-sm btn-outline-primary mt-auto">View Course</a>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
