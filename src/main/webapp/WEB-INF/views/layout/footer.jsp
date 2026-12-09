<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
</main>

<footer class="ls-footer py-4 mt-5">
    <div class="container">
        <div class="row align-items-center gy-3">
            <div class="col-md-6 d-flex align-items-center gap-2 flex-wrap">
                <img src="${pageContext.request.contextPath}/assets/images/brand/learnsphere-mark.png"
                     alt="LearnSphere" width="28" height="28" class="ls-brand-icon" style="width: 28px; height: 28px;">
                <span class="fw-bold ls-brand-text"><span class="ls-brand-learn">Learn</span><span class="ls-brand-sphere">Sphere</span></span>
                <span class="text-muted small">· Learn Without Limits</span>
            </div>
            <div class="col-md-6 text-md-end small text-muted">
                <a href="${pageContext.request.contextPath}/catalog" class="text-decoration-none text-muted me-3">Catalog</a>
                <a href="${pageContext.request.contextPath}/certificates/verify" class="text-decoration-none text-muted me-3">Verify Certificate</a>
                <c:choose>
                    <c:when test="${currentUser != null}">
                        <a href="${pageContext.request.contextPath}${currentUser.dashboardPath}" class="text-decoration-none text-muted me-3">Dashboard</a>
                    </c:when>
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/login" class="text-decoration-none text-muted me-3">Sign In</a>
                    </c:otherwise>
                </c:choose>
                <span>&copy; 2026 LearnSphere</span>
            </div>
        </div>
    </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/learnsphere.js?v=2"></script>
</body>
</html>
