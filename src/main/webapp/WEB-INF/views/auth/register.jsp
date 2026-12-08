<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-5">
            <div class="ls-surface p-4 p-md-5">
                <h1 class="h3 fw-bold mb-1">Create your account</h1>
                <p class="text-muted small mb-4">Join LearnSphere as a learner or course instructor.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger small" role="alert"><c:out value="${errorMessage}"/></div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/register" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">

                    <div class="mb-3">
                        <label for="regName" class="form-label small fw-semibold">Full Name</label>
                        <input id="regName" name="fullName" type="text" class="form-control" required maxlength="120"
                               value="<c:out value='${enteredName}'/>" placeholder="Alex Rivera">
                        <div class="invalid-feedback">Please enter your full name.</div>
                    </div>

                    <div class="mb-3">
                        <label for="regEmail" class="form-label small fw-semibold">Email Address</label>
                        <input id="regEmail" name="email" type="email" class="form-control" required maxlength="180"
                               value="<c:out value='${enteredEmail}'/>" placeholder="alex@example.com">
                        <div class="invalid-feedback">Please enter a valid email address.</div>
                    </div>

                    <div class="mb-3">
                        <label for="regRole" class="form-label small fw-semibold">Account Role</label>
                        <select id="regRole" name="role" class="form-select">
                            <option value="STUDENT" ${enteredRole == 'STUDENT' ? 'selected' : ''}>Student (Learner)</option>
                            <option value="INSTRUCTOR" ${enteredRole == 'INSTRUCTOR' ? 'selected' : ''}>Instructor (Course Author)</option>
                        </select>
                    </div>

                    <div class="mb-3">
                        <label for="regPass" class="form-label small fw-semibold">Password</label>
                        <input id="regPass" name="password" type="password" class="form-control js-password-primary" required minlength="8">
                        <div class="form-text">8+ characters including letters and numbers.</div>
                        <div class="invalid-feedback">Password must be at least 8 characters.</div>
                    </div>

                    <div class="mb-4">
                        <label for="regConfirm" class="form-label small fw-semibold">Confirm Password</label>
                        <input id="regConfirm" name="confirmPassword" type="password" class="form-control js-password-confirm" required minlength="8">
                        <div class="invalid-feedback">Passwords must match.</div>
                    </div>

                    <button type="submit" class="btn btn-ls-primary w-100 py-2">Create Account</button>
                </form>

                <p class="text-center small text-muted mt-4 mb-0">
                    Already registered?
                    <a href="${pageContext.request.contextPath}/login" class="text-decoration-none fw-semibold">Sign In</a>
                </p>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
