<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
</main>

<footer class="ls-footer py-4 mt-5">
    <div class="container">
        <div class="row align-items-center gy-3">
            <div class="col-md-6 d-flex align-items-center gap-2">
                <span class="ls-brand-mark" style="width: 28px; height: 28px; font-size: 0.8rem;">LS</span>
                <span class="fw-semibold">LearnSphere</span>
                <span class="text-muted small">· Open-source Java 17 LMS</span>
            </div>
            <div class="col-md-6 text-md-end small text-muted">
                <a href="${pageContext.request.contextPath}/catalog" class="text-decoration-none text-muted me-3">Catalog</a>
                <a href="${pageContext.request.contextPath}/login" class="text-decoration-none text-muted me-3">Sign In</a>
                <span>MIT Licensed</span>
            </div>
        </div>
    </div>
</footer>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/chart.js@4.4.3/dist/chart.umd.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/learnsphere.js"></script>
</body>
</html>
