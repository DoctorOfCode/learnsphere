<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="ls-surface p-4 p-md-5">
                <h1 class="h4 fw-bold mb-1">Choose a new password</h1>
                <p class="text-muted small mb-4">Use 8+ characters with a mix of letters and numbers.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger small"><c:out value="${errorMessage}"/></div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/reset-password" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                    <input type="hidden" name="token" value="<c:out value='${token}'/>">
                    <div class="mb-3">
                        <label for="newPass" class="form-label small fw-semibold">New Password</label>
                        <input id="newPass" name="newPassword" type="password" class="form-control js-password-primary" required minlength="8">
                        <div class="invalid-feedback">Password must be at least 8 characters.</div>
                    </div>
                    <div class="mb-4">
                        <label for="confirmNewPass" class="form-label small fw-semibold">Confirm Password</label>
                        <input id="confirmNewPass" name="confirmPassword" type="password" class="form-control js-password-confirm" required minlength="8">
                        <div class="invalid-feedback">Passwords must match.</div>
                    </div>
                    <button type="submit" class="btn btn-ls-primary w-100">Update Password</button>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
