<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="profile" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <h1 class="h3 fw-bold mb-4">Profile &amp; Account Settings</h1>

            <div class="row g-4">
                <div class="col-lg-7">
                    <div class="ls-surface p-4 mb-4">
                        <h2 class="h6 fw-bold mb-3">Profile Details</h2>
                        <form method="post" action="${pageContext.request.contextPath}/profile" class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <input type="hidden" name="action" value="updateProfile">

                            <div class="mb-3">
                                <label for="profileFullName" class="form-label small fw-semibold">Full Name</label>
                                <input id="profileFullName" name="fullName" type="text" class="form-control" required maxlength="120"
                                       value="<c:out value='${currentUser.fullName}'/>">
                                <div class="invalid-feedback">Please enter your full name.</div>
                            </div>
                            <div class="mb-3">
                                <label for="profileEmail" class="form-label small fw-semibold">Email</label>
                                <input id="profileEmail" type="email" class="form-control" value="<c:out value='${currentUser.email}'/>" disabled>
                            </div>
                            <div class="mb-3">
                                <label for="profileHeadline" class="form-label small fw-semibold">Headline</label>
                                <input id="profileHeadline" name="headline" type="text" class="form-control" maxlength="180"
                                       value="<c:out value='${currentUser.headline}'/>">
                            </div>
                            <div class="mb-3">
                                <label for="profileBio" class="form-label small fw-semibold">Bio</label>
                                <textarea id="profileBio" name="bio" rows="3" class="form-control" maxlength="2000"><c:out value="${currentUser.bio}"/></textarea>
                            </div>
                            <button type="submit" class="btn btn-ls-primary">Save Changes</button>
                        </form>
                    </div>

                    <div class="ls-surface p-4">
                        <h2 class="h6 fw-bold mb-3">Change Password</h2>
                        <form method="post" action="${pageContext.request.contextPath}/profile" class="needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <input type="hidden" name="action" value="changePassword">
                            <div class="mb-3">
                                <label for="currentPassInput" class="form-label small fw-semibold">Current Password</label>
                                <input id="currentPassInput" name="currentPassword" type="password" class="form-control" required>
                                <div class="invalid-feedback">Current password is required.</div>
                            </div>
                            <div class="mb-3">
                                <label for="newPassInput" class="form-label small fw-semibold">New Password</label>
                                <input id="newPassInput" name="newPassword" type="password" class="form-control" required minlength="8">
                                <div class="invalid-feedback">New password must be at least 8 characters.</div>
                            </div>
                            <button type="submit" class="btn btn-outline-primary">Update Password</button>
                        </form>
                    </div>
                </div>

                <div class="col-lg-5">
                    <div class="ls-surface p-4">
                        <h2 class="h6 fw-bold mb-3">Earned Badges</h2>
                        <c:choose>
                            <c:when test="${empty badges}">
                                <p class="text-muted small mb-0">Complete courses, maintain streaks, and ace quizzes to unlock badges.</p>
                            </c:when>
                            <c:otherwise>
                                <div class="d-flex flex-column gap-2">
                                    <c:forEach items="${badges}" var="ub">
                                        <div class="d-flex align-items-center gap-3 p-2 rounded-3 border">
                                            <i class="bi <c:out value='${ub.badge.iconClass}'/> fs-4 text-warning" aria-hidden="true"></i>
                                            <div>
                                                <div class="fw-semibold small"><c:out value="${ub.badge.name}"/></div>
                                                <div class="text-muted" style="font-size: 0.78rem;"><c:out value="${ub.badge.description}"/></div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
