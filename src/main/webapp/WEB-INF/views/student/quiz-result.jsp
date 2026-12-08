<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-4">
    <div class="row justify-content-center">
        <div class="col-lg-8">
            <div class="ls-surface p-4 mb-4 text-center">
                <span class="badge ${attempt.passed ? 'text-bg-success' : 'text-bg-warning'} px-3 py-2 mb-2">
                    ${attempt.passed ? 'Assessment Passed' : 'Keep Practicing'}
                </span>
                <h1 class="h3 fw-bold mb-1"><c:out value="${quiz.title}"/></h1>
                <div class="display-5 fw-bold my-2">${attempt.percentage}%</div>
                <p class="text-muted small mb-4">
                    Score: ${attempt.scorePoints} / ${attempt.totalPoints} points (Passing threshold: ${quiz.passingScorePercent}%)
                </p>
                <div class="d-flex justify-content-center flex-wrap gap-2">
                    <a href="${pageContext.request.contextPath}/learn?courseId=${quiz.courseId}" class="btn btn-ls-primary">Back to Course</a>
                    <a href="${pageContext.request.contextPath}/quiz?id=${quiz.id}" class="btn btn-outline-secondary">View Attempts</a>
                </div>
            </div>

            <div class="ls-surface p-4">
                <h2 class="h6 fw-bold mb-3">Answer Review</h2>
                <c:forEach items="${quiz.questions}" var="q" varStatus="st">
                    <div class="border rounded-3 p-3 mb-3">
                        <div class="fw-semibold small mb-2">Q${st.index + 1}. <c:out value="${q.questionText}"/></div>
                        <c:forEach items="${q.options}" var="opt">
                            <c:set var="isChosen" value="${chosenAnswers[q.id] == opt.id}"/>
                            <div class="small px-2 py-1 rounded mb-1 ${opt.correct ? 'bg-success bg-opacity-10 text-success fw-semibold' : (isChosen ? 'bg-danger bg-opacity-10 text-danger fw-semibold' : '')}">
                                <i class="bi ${opt.correct ? 'bi-check-circle-fill' : (isChosen ? 'bi-x-circle-fill' : 'bi-circle')} me-1" aria-hidden="true"></i>
                                <c:out value="${opt.optionText}"/>
                                <c:if test="${isChosen}">
                                    <span class="badge ${opt.correct ? 'text-bg-success' : 'text-bg-danger'} ms-2">Your Answer</span>
                                </c:if>
                            </div>
                        </c:forEach>
                        <c:if test="${not empty q.explanation}">
                            <div class="small text-muted mt-2"><i class="bi bi-info-circle me-1" aria-hidden="true"></i><c:out value="${q.explanation}"/></div>
                        </c:if>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
