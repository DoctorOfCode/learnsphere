<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="ls-surface p-4 p-md-5">
                <h1 class="h4 fw-bold mb-1">Reset your password</h1>
                <p class="text-muted small mb-4">Enter your registered email to receive a recovery link.</p>

                <c:if test="${not empty errorMessage}">
                    <div class="alert alert-danger small"><c:out value="${errorMessage}"/></div>
                </c:if>
                <c:if test="${not empty infoMessage}">
                    <div class="alert alert-info small">
                        <c:out value="${infoMessage}"/>
                    </div>
                </c:if>

                <form method="post" action="${pageContext.request.contextPath}/forgot-password" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                    <div class="mb-3">
                        <label for="forgotEmail" class="form-label small fw-semibold">Email Address</label>
                        <input id="forgotEmail" name="email" type="email" class="form-control" required>
                        <div class="invalid-feedback">Please enter a valid email address.</div>
                    </div>
                    <button type="submit" class="btn btn-ls-primary w-100">Send Recovery Link</button>
                </form>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
