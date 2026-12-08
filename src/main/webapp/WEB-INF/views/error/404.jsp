<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-5 text-center">
    <div class="ls-surface p-5 mx-auto" style="max-width: 540px;">
        <div class="display-3 fw-bold text-primary mb-2">404</div>
        <h1 class="h4 fw-bold mb-2">Page Not Found</h1>
        <p class="text-muted mb-4"><c:out value="${errorMessage != null ? errorMessage : 'The page you requested could not be found.'}"/></p>
        <div class="d-flex justify-content-center gap-2">
            <a href="${pageContext.request.contextPath}/" class="btn btn-ls-primary">Home</a>
            <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline-secondary">Explore Catalog</a>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
