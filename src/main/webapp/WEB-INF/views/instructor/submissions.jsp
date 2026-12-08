<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="submissions" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <h1 class="h3 fw-bold mb-4">Assignment Submissions</h1>
            <c:choose>
                <c:when test="${empty dashboard.submissions}">
                    <div class="ls-empty-state">
                        <i class="bi bi-inbox fs-1 text-muted mb-2 d-block" aria-hidden="true"></i>
                        <h5>No submissions awaiting review</h5>
                        <p class="text-muted small mb-3">Student project submissions will appear here when enrolled learners upload work.</p>
                        <a href="${pageContext.request.contextPath}/instructor/dashboard" class="btn btn-outline-primary btn-sm">Back to Instructor Studio</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="d-flex flex-column gap-3">
                        <c:forEach items="${dashboard.submissions}" var="sub">
                            <div class="ls-surface p-4">
                                <div class="d-flex justify-content-between align-items-start flex-wrap gap-2 mb-2">
                                    <div class="min-w-0">
                                        <span class="badge badge-ls-soft mb-1"><c:out value="${sub.courseTitle}"/></span>
                                        <h2 class="h6 fw-bold mb-0"><c:out value="${sub.assignmentTitle}"/></h2>
                                        <div class="small text-muted text-break">Student: <c:out value="${sub.studentName}"/> (<c:out value="${sub.studentEmail}"/>)</div>
                                    </div>
                                    <span class="badge ${sub.status == 'GRADED' ? 'text-bg-success' : 'text-bg-warning'}"><c:out value="${sub.status}"/></span>
                                </div>
                                <p class="small p-3 rounded-3 border mb-3 text-break" style="background: var(--ls-surface-alt);"><c:out value="${sub.submissionText}"/></p>
                                <c:if test="${not empty sub.attachmentUrl}">
                                    <p class="small mb-3"><a href="<c:out value='${sub.attachmentUrl}'/>" target="_blank" rel="noopener noreferrer">View Attachment</a></p>
                                </c:if>
                                <form method="post" action="${pageContext.request.contextPath}/assignment" class="row g-2 align-items-start needs-validation" novalidate>
                                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                    <input type="hidden" name="action" value="grade">
                                    <input type="hidden" name="submissionId" value="${sub.id}">
                                    <div class="col-12 col-sm-3 col-md-2">
                                        <label for="score_${sub.id}" class="visually-hidden">Score out of ${sub.maxPoints}</label>
                                        <input id="score_${sub.id}" name="score" type="number" min="0" max="${sub.maxPoints}" class="form-control form-control-sm"
                                               value="${sub.score != null ? sub.score : ''}" placeholder="0–${sub.maxPoints}" required>
                                        <div class="invalid-feedback">Enter 0–${sub.maxPoints}.</div>
                                    </div>
                                    <div class="col-12 col-sm-6 col-md-8">
                                        <label for="feedback_${sub.id}" class="visually-hidden">Feedback for student</label>
                                        <input id="feedback_${sub.id}" name="feedback" type="text" class="form-control form-control-sm"
                                               value="<c:out value='${sub.feedback}'/>" placeholder="Constructive feedback...">
                                    </div>
                                    <div class="col-12 col-sm-3 col-md-2 d-grid">
                                        <button type="submit" class="btn btn-sm btn-ls-primary">Save Grade</button>
                                    </div>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
