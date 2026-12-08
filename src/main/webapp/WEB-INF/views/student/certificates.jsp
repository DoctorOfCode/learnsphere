<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="certificates" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <h1 class="h3 fw-bold mb-1">My Certificates</h1>
            <p class="text-muted small mb-4">Download verifiable OpenPDF completion credentials or verify any certificate ID.</p>

            <form method="get" action="${pageContext.request.contextPath}/certificates/verify" class="ls-surface p-3 mb-4 d-flex gap-2 flex-wrap align-items-center">
                <label for="verifyCertCode" class="visually-hidden">Certificate verification code</label>
                <input id="verifyCertCode" name="code" type="text" class="form-control form-control-sm"
                       style="flex: 1 1 220px; max-width: 340px;"
                       placeholder="Verify certificate code (e.g. LS-2026-JAVA17-0001)" value="<c:out value='${verifyCode}'/>">
                <button type="submit" class="btn btn-sm btn-outline-primary">Verify Credential</button>
            </form>

            <c:if test="${not empty verifyCode}">
                <c:choose>
                    <c:when test="${verifiedCertificate != null}">
                        <div class="alert alert-success" role="status">
                            Verified: <strong><c:out value="${verifiedCertificate.studentName}"/></strong> completed
                            <strong><c:out value="${verifiedCertificate.courseTitle}"/></strong>
                            (Code: <code><c:out value="${verifiedCertificate.certificateCode}"/></code>).
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="alert alert-warning" role="status">No certificate found matching code <code><c:out value="${verifyCode}"/></code>.</div>
                    </c:otherwise>
                </c:choose>
            </c:if>

            <c:choose>
                <c:when test="${empty certificates}">
                    <div class="ls-empty-state">
                        <i class="bi bi-award fs-1 text-muted mb-2 d-block" aria-hidden="true"></i>
                        <h5>No certificates earned yet</h5>
                        <p class="text-muted small mb-3">Complete 100% of lessons in any enrolled course to unlock your PDF certificate.</p>
                        <a href="${pageContext.request.contextPath}/student/dashboard" class="btn btn-ls-primary btn-sm">Resume Learning</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row g-3">
                        <c:forEach items="${certificates}" var="cert">
                            <c:url var="downloadCertUrl" value="/certificates/download">
                                <c:param name="code" value="${cert.certificateCode}"/>
                            </c:url>
                            <div class="col-md-6">
                                <div class="ls-surface p-4 h-100 d-flex flex-column">
                                    <span class="badge badge-ls-accent align-self-start mb-2">Verified Credential</span>
                                    <h2 class="h5 fw-bold mb-1"><c:out value="${cert.courseTitle}"/></h2>
                                    <div class="small text-muted mb-2">Instructor: <c:out value="${cert.instructorName}"/></div>
                                    <div class="small font-mono text-muted text-break mb-3">ID: <c:out value="${cert.certificateCode}"/></div>
                                    <a href="${downloadCertUrl}" class="btn btn-ls-primary btn-sm mt-auto align-self-start">
                                        <i class="bi bi-file-earmark-pdf-fill me-1" aria-hidden="true"></i>Download PDF
                                    </a>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
