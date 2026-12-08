<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="ls-surface p-4 p-md-5">
                <h1 class="h3 fw-bold mb-1">Welcome back</h1>
                <p class="text-muted small mb-4">Sign in to continue your courses, streaks, and certificates.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger small" role="alert">
                        <c:out value="${errorMessage}"/>
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/login" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                    <input type="hidden" name="next" value="<c:out value='${nextUrl}'/>">

                    <div class="mb-3">
                        <label for="loginEmail" class="form-label small fw-semibold">Email Address</label>
                        <input id="loginEmail" name="email" type="email" class="form-control" required
                               value="<c:out value='${enteredEmail}'/>" placeholder="you@learnsphere.dev">
                        <div class="invalid-feedback">Please enter a valid email address.</div>
                    </div>

                    <div class="mb-3">
                        <div class="d-flex justify-content-between">
                            <label for="loginPassword" class="form-label small fw-semibold">Password</label>
                            <a href="${pageContext.request.contextPath}/forgot-password" class="small text-decoration-none">Forgot password?</a>
                        </div>
                        <input id="loginPassword" name="password" type="password" class="form-control" required minlength="6">
                        <div class="invalid-feedback">Password is required.</div>
                    </div>

                    <div class="form-check mb-4">
                        <input class="form-check-input" type="checkbox" id="rememberMeCheck" name="rememberMe">
                        <label class="form-check-label small" for="rememberMeCheck">Keep me signed in for 14 days</label>
                    </div>

                    <button type="submit" class="btn btn-ls-primary w-100 py-2">Sign In</button>
                </form>

                <c:if test="${showDemoButtons}">
                    <div class="mt-4 pt-3 border-top">
                        <div class="small text-muted fw-semibold mb-2">Demo Quick-Fill (Development Mode)</div>
                        <div class="d-flex flex-wrap gap-2">
                            <button type="button" class="btn btn-outline-secondary btn-sm js-demo-fill"
                                    data-email="alex@learnsphere.dev">Student</button>
                            <button type="button" class="btn btn-outline-secondary btn-sm js-demo-fill"
                                    data-email="marcus@learnsphere.dev">Instructor</button>
                            <button type="button" class="btn btn-outline-secondary btn-sm js-demo-fill"
                                    data-email="admin@learnsphere.dev">Admin</button>
                        </div>
                    </div>
                </c:if>

                <p class="text-center small text-muted mt-4 mb-0">
                    New to LearnSphere?
                    <a href="${pageContext.request.contextPath}/register" class="text-decoration-none fw-semibold">Create an account</a>
                </p>
            </div>
        </div>
    </div>
</div>

<c:if test="${showDemoButtons}">
<script>
    document.querySelectorAll('.js-demo-fill').forEach(function (btn) {
        btn.addEventListener('click', function () {
            document.getElementById('loginEmail').value = btn.dataset.email;
            document.getElementById('loginPassword').value = 'LearnSphere@2026';
        });
    });
</script>
</c:if>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
