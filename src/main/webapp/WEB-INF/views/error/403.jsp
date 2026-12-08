<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5 text-center">
    <div class="ls-surface p-5 mx-auto" style="max-width: 540px;">
        <div class="display-3 fw-bold text-warning mb-2">403</div>
        <h1 class="h4 fw-bold mb-2">Access Denied</h1>
        <p class="text-muted mb-4"><c:out value="${errorMessage != null ? errorMessage : 'You do not have permission to access this area.'}"/></p>
        <a href="${pageContext.request.contextPath}/" class="btn btn-ls-primary">Return Home</a>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
