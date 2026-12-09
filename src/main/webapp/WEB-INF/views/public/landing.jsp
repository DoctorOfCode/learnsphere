<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<section class="ls-hero py-5">
    <div class="container py-lg-4">
        <div class="row align-items-center g-5">
            <div class="col-lg-7">
                <span class="badge badge-ls-accent rounded-pill px-3 py-2 mb-3">
                    <i class="bi bi-mortarboard-fill me-1" aria-hidden="true"></i> Industry-Guided Curricula · Learn Without Limits
                </span>
                <h1 class="display-5 fw-bold mb-3">Master in-demand skills with structured courses, assessments, and verified certificates.</h1>
                <p class="lead text-muted mb-4">
                    LearnSphere brings together practitioner-led curricula, interactive video modules,
                    timed evaluations, and measurable study progress in a focused academic workspace.
                </p>
                <div class="d-flex flex-wrap gap-3">
                    <a href="${pageContext.request.contextPath}/catalog" class="btn btn-ls-primary btn-lg px-4">
                        <i class="bi bi-compass me-2"></i>Explore Catalog
                    </a>
                    <c:choose>
                        <c:when test="${currentUser != null}">
                            <a href="${pageContext.request.contextPath}${currentUser.dashboardPath}" class="btn btn-outline-secondary btn-lg px-4">
                                Go to Dashboard
                            </a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/register" class="btn btn-outline-secondary btn-lg px-4">
                                Create Free Account
                            </a>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
            <div class="col-lg-5">
                <div class="ls-surface p-4">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <span class="fw-bold">Platform Highlights</span>
                        <span class="badge text-bg-success">Open Enrollment</span>
                    </div>
                    <div class="row g-3">
                        <div class="col-6">
                            <div class="p-3 rounded-3" style="background: var(--ls-surface-alt);">
                                <div class="fs-3 fw-bold text-primary">8+</div>
                                <div class="small text-muted">Curated Tracks</div>
                            </div>
                        </div>
                        <div class="col-6">
                            <div class="p-3 rounded-3" style="background: var(--ls-surface-alt);">
                                <div class="fs-3 fw-bold text-success">PDF</div>
                                <div class="small text-muted">Verified Certificates</div>
                            </div>
                        </div>
                        <div class="col-6">
                            <div class="p-3 rounded-3" style="background: var(--ls-surface-alt);">
                                <div class="fs-3 fw-bold text-warning">MCQ</div>
                                <div class="small text-muted">Timed Assessments</div>
                            </div>
                        </div>
                        <div class="col-6">
                            <div class="p-3 rounded-3" style="background: var(--ls-surface-alt);">
                                <div class="fs-3 fw-bold text-info">Q&amp;A</div>
                                <div class="small text-muted">Course Discussions</div>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</section>

<section class="py-5">
    <div class="container">
        <div class="d-flex justify-content-between align-items-end mb-4 flex-wrap gap-2">
            <div>
                <h2 class="h3 fw-bold mb-1">Browse by Discipline</h2>
                <p class="text-muted mb-0">Jump straight into focused technical and creative tracks.</p>
            </div>
        </div>
        <div class="row g-3">
            <c:forEach items="${categories}" var="cat">
                <div class="col-6 col-md-4 col-lg">
                    <a href="${pageContext.request.contextPath}/catalog?category=${cat.id}" class="text-decoration-none">
                        <div class="ls-surface p-3 h-100 text-center">
                            <div class="ls-stat-icon mx-auto mb-2" style="background: var(--ls-primary-soft); color: var(--ls-primary);">
                                <i class="bi <c:out value='${cat.iconClass}'/>"></i>
                            </div>
                            <div class="fw-semibold text-body"><c:out value="${cat.name}"/></div>
                            <div class="small text-muted"><c:out value="${cat.courseCount}"/> courses</div>
                        </div>
                    </a>
                </div>
            </c:forEach>
        </div>
    </div>
</section>

<section class="pb-5">
    <div class="container">
        <div class="d-flex justify-content-between align-items-end mb-4 flex-wrap gap-2">
            <div>
                <h2 class="h3 fw-bold mb-1">Featured Courses</h2>
                <p class="text-muted mb-0">Top-rated curricula led by experienced practitioners.</p>
            </div>
            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline-primary btn-sm">
                View All Courses <i class="bi bi-arrow-right ms-1"></i>
            </a>
        </div>
        <div class="row g-4">
            <c:choose>
                <c:when test="${empty featuredCourses}">
                    <div class="col-12">
                        <div class="ls-empty-state">
                            <i class="bi bi-journal-bookmark fs-1 text-muted mb-2 d-block" aria-hidden="true"></i>
                            <h5>No published courses available yet</h5>
                            <p class="text-muted small mb-3">Browse the full catalog or check back soon for newly published curricula.</p>
                            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-ls-primary btn-sm">Open Catalog</a>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <c:forEach items="${featuredCourses}" var="c">
                        <div class="col-md-6 col-lg-4">
                            <article class="ls-course-card">
                                <img src="${pageContext.request.contextPath}<c:out value='${c.thumbnailUrl}'/>"
                                     alt="<c:out value='${c.title}'/>" class="ls-course-thumb">
                                <div class="p-3 d-flex flex-column flex-grow-1">
                                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-2">
                                        <span class="badge badge-ls-soft"><c:out value="${c.categoryName}"/></span>
                                        <span class="badge text-bg-secondary"><c:out value="${c.level.label}"/></span>
                                    </div>
                                    <h3 class="h6 fw-bold mb-1"><c:out value="${c.title}"/></h3>
                                    <p class="text-muted small mb-3"><c:out value="${c.subtitle}"/></p>
                                    <div class="small text-muted mb-3">
                                        <i class="bi bi-person-circle me-1" aria-hidden="true"></i><c:out value="${c.instructorName}"/>
                                        <span class="mx-2">·</span>
                                        <i class="bi bi-star-fill text-warning me-1" aria-hidden="true"></i><c:out value="${c.averageRating}"/>
                                        (<c:out value="${c.reviewCount}"/>)
                                    </div>
                                    <div class="mt-auto d-flex justify-content-between align-items-center pt-2 border-top">
                                        <span class="fw-bold">
                                            <c:choose>
                                                <c:when test="${c.free}">Free</c:when>
                                                <c:otherwise>$<c:out value="${c.price}"/></c:otherwise>
                                            </c:choose>
                                        </span>
                                        <a href="${pageContext.request.contextPath}/course?id=${c.id}" class="btn btn-sm btn-ls-primary">View Course</a>
                                    </div>
                                </div>
                            </article>
                        </div>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</section>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
