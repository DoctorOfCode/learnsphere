<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="en" data-bs-theme="light">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="csrf-token" content="<c:out value='${csrfToken}'/>">
    <title><c:out value="${pageTitle != null ? pageTitle : 'LearnSphere — Learn Without Limits'}"/></title>
    <link rel="icon" type="image/png" href="${pageContext.request.contextPath}/assets/images/brand/learnsphere-mark.png">
    <link rel="apple-touch-icon" href="${pageContext.request.contextPath}/assets/images/brand/learnsphere-mark.png">
    <script>
        (function () {
            var t = localStorage.getItem('ls-theme') || 'light';
            document.documentElement.setAttribute('data-bs-theme', t);
        })();
    </script>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&family=JetBrains+Mono:wght@400;500&family=Plus+Jakarta+Sans:wght@600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/learnsphere.css?v=2" rel="stylesheet">
</head>
<body data-context-path="${pageContext.request.contextPath}">

<a class="visually-hidden-focusable position-absolute top-0 start-0 m-2 btn btn-sm btn-ls-primary" style="z-index: 1100;" href="#mainContent">Skip to main content</a>

<nav class="navbar navbar-expand-lg sticky-top ls-navbar" aria-label="Primary navigation">
    <div class="container">
        <a class="navbar-brand d-flex align-items-center gap-2 text-decoration-none py-1 me-3" href="${pageContext.request.contextPath}/">
            <img src="${pageContext.request.contextPath}/assets/images/brand/learnsphere-mark.png"
                 alt="LearnSphere" width="40" height="40" class="ls-brand-icon">
            <span class="ls-brand-lockup d-flex flex-column">
                <span class="ls-brand-wordmark"><span class="ls-brand-learn">Learn</span><span class="ls-brand-sphere">Sphere</span></span>
                <span class="ls-brand-motto">Learn Without Limits</span>
            </span>
        </a>

        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
                aria-controls="mainNav" aria-expanded="false" aria-label="Toggle navigation">
            <span class="navbar-toggler-icon"></span>
        </button>

        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto mb-2 mb-lg-0 ms-lg-3">
                <li class="nav-item">
                    <a class="nav-link" href="${pageContext.request.contextPath}/catalog">Explore Courses</a>
                </li>
                <c:if test="${currentUser != null}">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}${currentUser.dashboardPath}">Dashboard</a>
                    </li>
                    <c:if test="${currentUser.roleName == 'STUDENT'}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/certificates">Certificates</a>
                        </li>
                    </c:if>
                    <c:if test="${currentUser.roleName == 'INSTRUCTOR' || currentUser.roleName == 'ADMIN'}">
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/instructor/course-builder">Course Builder</a>
                        </li>
                    </c:if>
                </c:if>
            </ul>

            <div class="d-flex align-items-center gap-2 flex-wrap">
                <button id="themeToggleBtn" type="button" class="btn btn-outline-secondary btn-sm rounded-pill px-3"
                        aria-label="Toggle dark or light theme">
                    <i id="themeToggleIcon" class="bi bi-moon-stars-fill" aria-hidden="true"></i>
                </button>

                <c:choose>
                    <c:when test="${currentUser != null}">
                        <div class="dropdown">
                            <button id="notifBellBtn" class="btn btn-outline-secondary btn-sm rounded-pill position-relative px-3"
                                    type="button" data-bs-toggle="dropdown" aria-expanded="false" aria-label="Notifications">
                                <i class="bi bi-bell-fill" aria-hidden="true"></i>
                                <span id="notifUnreadBadge"
                                      class="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger ${unreadNotificationCount == null || unreadNotificationCount == 0 ? 'd-none' : ''}">
                                    <c:out value="${unreadNotificationCount != null ? unreadNotificationCount : 0}"/>
                                </span>
                            </button>
                            <div class="dropdown-menu dropdown-menu-lg-end shadow p-0 ls-notif-dropdown">
                                <div class="d-flex justify-content-between align-items-center px-3 py-2 border-bottom">
                                    <span class="fw-semibold small">Notifications</span>
                                    <button id="markAllReadBtn" type="button" class="btn btn-link btn-sm p-0 text-decoration-none">Mark all read</button>
                                </div>
                                <div id="notifDropdownList">
                                    <div class="px-3 py-4 text-center text-muted small">Loading...</div>
                                </div>
                            </div>
                        </div>

                        <div class="dropdown">
                            <button class="btn ls-theme-btn btn-sm rounded-pill d-flex align-items-center gap-2 dropdown-toggle ps-1 pe-3"
                                    type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                <span class="ls-avatar-pill"><c:out value="${currentUser.initials}"/></span>
                                <span class="d-none d-sm-inline small fw-semibold"><c:out value="${currentUser.fullName}"/></span>
                            </button>
                            <ul class="dropdown-menu dropdown-menu-lg-end shadow">
                                <li class="px-3 py-2 border-bottom">
                                    <div class="fw-semibold small"><c:out value="${currentUser.fullName}"/></div>
                                    <div class="text-muted" style="font-size: 0.75rem;"><c:out value="${currentUser.roleType.displayName}"/></div>
                                </li>
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}${currentUser.dashboardPath}"><i class="bi bi-speedometer2 me-2"></i>Dashboard</a></li>
                                <li><a class="dropdown-item" href="${pageContext.request.contextPath}/profile"><i class="bi bi-person-gear me-2"></i>Profile &amp; Settings</a></li>
                                <c:if test="${currentUser.roleName == 'STUDENT'}">
                                    <li><a class="dropdown-item" href="${pageContext.request.contextPath}/student/wishlist"><i class="bi bi-heart me-2"></i>Wishlist</a></li>
                                </c:if>
                                <li><hr class="dropdown-divider"></li>
                                <li>
                                    <form method="post" action="${pageContext.request.contextPath}/logout">
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <button type="submit" class="dropdown-item text-danger"><i class="bi bi-box-arrow-right me-2"></i>Sign Out</button>
                                    </form>
                                </li>
                            </ul>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-secondary btn-sm px-3">Sign In</a>
                        <a href="${pageContext.request.contextPath}/register" class="btn btn-ls-primary btn-sm px-3">Get Started</a>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </div>
</nav>

<div id="lsToastContainer" class="toast-container position-fixed bottom-0 end-0 p-3" style="z-index: 1080;"></div>

<c:if test="${not empty flashMessage}">
    <div class="container mt-3">
        <div class="alert alert-${flashType != null ? flashType : 'info'} alert-dismissible fade show shadow-sm" role="alert">
            <c:out value="${flashMessage}"/>
            <button type="button" class="btn-close" data-bs-dismiss="alert" aria-label="Close"></button>
        </div>
    </div>
</c:if>

<main id="mainContent">
