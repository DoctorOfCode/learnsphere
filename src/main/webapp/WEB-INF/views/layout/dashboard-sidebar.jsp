<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="ls-sidebar" aria-label="Dashboard navigation">
    <div class="d-flex align-items-center gap-2 pb-3 mb-3 border-bottom">
        <span class="ls-avatar-pill"><c:out value="${currentUser.initials}"/></span>
        <div class="overflow-hidden">
            <div class="fw-semibold small text-truncate"><c:out value="${currentUser.fullName}"/></div>
            <div class="text-muted" style="font-size: 0.75rem;"><c:out value="${currentUser.roleType.displayName}"/></div>
        </div>
    </div>
    <nav class="nav flex-column gap-1">
        <c:if test="${currentUser.roleName == 'STUDENT'}">
            <a class="nav-link ${activeNav == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/student/dashboard">
                <i class="bi bi-grid-1x2-fill"></i> My Learning
            </a>
            <a class="nav-link ${activeNav == 'catalog' ? 'active' : ''}" href="${pageContext.request.contextPath}/catalog">
                <i class="bi bi-compass-fill"></i> Browse Catalog
            </a>
            <a class="nav-link ${activeNav == 'wishlist' ? 'active' : ''}" href="${pageContext.request.contextPath}/student/wishlist">
                <i class="bi bi-heart-fill"></i> Wishlist
            </a>
            <a class="nav-link ${activeNav == 'certificates' ? 'active' : ''}" href="${pageContext.request.contextPath}/certificates">
                <i class="bi bi-award-fill"></i> Certificates
            </a>
        </c:if>
        <c:if test="${currentUser.roleName == 'INSTRUCTOR'}">
            <a class="nav-link ${activeNav == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/instructor/dashboard">
                <i class="bi bi-bar-chart-line-fill"></i> Instructor Studio
            </a>
            <a class="nav-link ${activeNav == 'builder' ? 'active' : ''}" href="${pageContext.request.contextPath}/instructor/course-builder">
                <i class="bi bi-plus-square-fill"></i> Course Builder
            </a>
            <a class="nav-link ${activeNav == 'submissions' ? 'active' : ''}" href="${pageContext.request.contextPath}/instructor/submissions">
                <i class="bi bi-inbox-fill"></i> Submissions
            </a>
        </c:if>
        <c:if test="${currentUser.roleName == 'ADMIN'}">
            <a class="nav-link ${activeNav == 'dashboard' ? 'active' : ''}" href="${pageContext.request.contextPath}/admin/dashboard">
                <i class="bi bi-shield-check"></i> Admin Overview
            </a>
            <a class="nav-link ${activeNav == 'builder' ? 'active' : ''}" href="${pageContext.request.contextPath}/instructor/course-builder">
                <i class="bi bi-plus-square-fill"></i> Create Course
            </a>
            <a class="nav-link ${activeNav == 'catalog' ? 'active' : ''}" href="${pageContext.request.contextPath}/catalog">
                <i class="bi bi-collection-fill"></i> Public Catalog
            </a>
        </c:if>
        <a class="nav-link ${activeNav == 'profile' ? 'active' : ''}" href="${pageContext.request.contextPath}/profile">
            <i class="bi bi-person-circle"></i> Profile &amp; Security
        </a>
    </nav>
</aside>
