<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="ls-surface p-4 mb-4">
                <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                    <div>
                        <h1 class="h4 fw-bold mb-1"><c:out value="${quiz.title}"/></h1>
                        <p class="small text-muted mb-0"><c:out value="${quiz.description}"/></p>
                    </div>
                    <span id="quizTimerBadge" class="badge text-bg-primary fs-6 px-3 py-2 font-mono"
                          data-minutes="${quiz.timeLimitMinutes}">
                        ${quiz.timeLimitMinutes}:00
                    </span>
                </div>

                <div class="d-flex flex-wrap gap-3 small text-muted pb-3 mb-3 border-bottom">
                    <span>Passing Score: <strong>${quiz.passingScorePercent}%</strong></span>
                    <span>Grading Mode: <strong><c:out value="${quiz.gradingMode}"/></strong></span>
                    <span>Remaining Attempts: <strong>${remainingAttempts}</strong></span>
                </div>

                <c:choose>
                    <c:when test="${empty quiz.questions}">
                        <div class="alert alert-info">This quiz does not have any questions yet. Check back soon!</div>
                        <a href="${pageContext.request.contextPath}/learn?courseId=${quiz.courseId}" class="btn btn-outline-primary">Back to Course</a>
                    </c:when>
                    <c:when test="${remainingAttempts == 0}">
                        <div class="alert alert-warning">You have used all attempts for this assessment.</div>
                        <a href="${pageContext.request.contextPath}/learn?courseId=${quiz.courseId}" class="btn btn-outline-primary">Back to Course</a>
                    </c:when>
                    <c:otherwise>
                        <form id="quizAttemptForm" method="post" action="${pageContext.request.contextPath}/quiz">
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <input type="hidden" name="quizId" value="${quiz.id}">

                            <c:forEach items="${quiz.questions}" var="q" varStatus="st">
                                <fieldset class="border rounded-3 p-3 mb-3">
                                    <legend class="d-flex justify-content-between align-items-center mb-2 fs-6 float-none w-100">
                                        <span class="fw-semibold">Q${st.index + 1}. <c:out value="${q.questionText}"/></span>
                                        <span class="badge badge-ls-soft">${q.points} pts</span>
                                    </legend>
                                    <div class="d-flex flex-column gap-2">
                                        <c:forEach items="${q.options}" var="opt">
                                            <label class="form-check p-2 border rounded-2 m-0 ls-quiz-option">
                                                <input class="form-check-input ms-1 me-2" type="radio"
                                                       name="q_${q.id}" value="${opt.id}">
                                                <span class="form-check-label small"><c:out value="${opt.optionText}"/></span>
                                            </label>
                                        </c:forEach>
                                    </div>
                                </fieldset>
                            </c:forEach>

                            <div class="d-flex justify-content-between">
                                <a href="${pageContext.request.contextPath}/learn?courseId=${quiz.courseId}" class="btn btn-outline-secondary">Cancel</a>
                                <button type="submit" class="btn btn-ls-primary px-4">Submit Quiz</button>
                            </div>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>

            <c:if test="${not empty attempts}">
                <div class="ls-surface p-4">
                    <h2 class="h6 fw-bold mb-3">Previous Attempts</h2>
                    <div class="table-responsive">
                        <table class="table table-sm align-middle mb-0">
                            <thead><tr><th>Score</th><th>Percentage</th><th>Status</th><th>Submitted</th></tr></thead>
                            <tbody>
                            <c:forEach items="${attempts}" var="a">
                                <tr>
                                    <td>${a.scorePoints} / ${a.totalPoints}</td>
                                    <td>${a.percentage}%</td>
                                    <td><span class="badge ${a.passed ? 'text-bg-success' : 'text-bg-warning'}">${a.passed ? 'Passed' : 'Retry'}</span></td>
                                    <td class="small text-muted">${a.submittedAt}</td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
