<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-3 mb-3">
        <div>
            <a href="${pageContext.request.contextPath}/student/dashboard" class="small text-decoration-none text-muted">
                <i class="bi bi-arrow-left me-1"></i>Back to Dashboard
            </a>
            <h1 class="h4 fw-bold mb-0 mt-1"><c:out value="${player.course.title}"/></h1>
        </div>
        <div style="min-width: min(240px, 100%); flex: 0 1 280px;">
            <div class="d-flex justify-content-between small fw-semibold mb-1">
                <span>Course Progress</span>
                <span id="courseProgressLabel">
                    <c:out value="${player.enrollment.progressPercent}"/>% (<c:out value="${player.completedCount}"/>/<c:out value="${player.totalCount}"/> lessons)
                </span>
            </div>
            <div class="progress" style="height: 10px;">
                <div id="courseProgressBar" class="progress-bar bg-success" role="progressbar"
                     style="width: ${player.enrollment.progressPercent}%"
                     aria-valuenow="${player.enrollment.progressPercent}" aria-valuemin="0" aria-valuemax="100"></div>
            </div>
        </div>
    </div>

    <div class="ls-player-grid">
        <!-- Main Lesson Stage -->
        <div>
            <div class="ls-surface p-3 p-md-4 mb-4">
                <c:choose>
                    <c:when test="${player.activeLesson == null}">
                        <div class="ls-empty-state">
                            <p class="mb-0 text-muted">This course does not have any lessons published yet.</p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <c:set var="lesson" value="${player.activeLesson}"/>
                        <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-3">
                            <div>
                                <span class="badge badge-ls-soft me-2"><c:out value="${lesson.lessonType}"/></span>
                                <h2 class="h5 fw-bold d-inline"><c:out value="${lesson.title}"/></h2>
                            </div>
                            <button id="markLessonCompleteBtn" type="button"
                                    class="btn btn-sm ${lesson.completed ? 'btn-success' : 'btn-ls-primary'}"
                                    data-course-id="${player.course.id}" data-lesson-id="${lesson.id}"
                                    ${lesson.completed ? 'disabled' : ''}>
                                <i class="bi ${lesson.completed ? 'bi-check-circle-fill' : 'bi-check2-circle'} me-1"></i>
                                ${lesson.completed ? 'Completed' : 'Mark Lesson Complete'}
                            </button>
                        </div>

                        <c:if test="${lesson.lessonType == 'VIDEO'}">
                            <c:choose>
                                <c:when test="${lesson.embeddableVideo}">
                                    <div class="ratio ratio-16x9 rounded-3 overflow-hidden mb-3 bg-dark">
                                        <iframe src="<c:out value='${lesson.youtubeEmbedUrl}'/>"
                                                title="<c:out value='${lesson.title}'/>"
                                                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                                                allowfullscreen></iframe>
                                    </div>
                                </c:when>
                                <c:when test="${not empty lesson.videoUrl}">
                                    <div class="p-4 rounded-3 border mb-3 d-flex justify-content-between align-items-center flex-wrap gap-3"
                                         style="background: var(--ls-surface-alt);">
                                        <div>
                                            <div class="fw-bold mb-1"><i class="bi bi-youtube text-danger me-2"></i>Creator Tutorial Playlist / Search</div>
                                            <div class="small text-muted">Open the curated creator series on YouTube in a new tab.</div>
                                        </div>
                                        <a href="<c:out value='${lesson.videoUrl}'/>" target="_blank" rel="noopener noreferrer"
                                           class="btn btn-danger btn-sm">
                                            Open Video Resource <i class="bi bi-box-arrow-up-right ms-1"></i>
                                        </a>
                                    </div>
                                </c:when>
                            </c:choose>
                        </c:if>

                        <c:if test="${not empty renderedNotesHtml}">
                            <div class="p-3 rounded-3 border mb-3" style="background: var(--ls-surface-alt);">
                                <c:out value="${renderedNotesHtml}" escapeXml="false"/>
                            </div>
                        </c:if>

                        <c:if test="${not empty lesson.resourceUrl}">
                            <div class="mb-3">
                                <a href="<c:out value='${lesson.resourceUrl}'/>" target="_blank" rel="noopener noreferrer"
                                   class="btn btn-outline-primary btn-sm">
                                    <i class="bi bi-download me-1"></i>Open Reference Documentation
                                </a>
                            </div>
                        </c:if>

                        <div class="d-flex justify-content-between pt-3 border-top">
                            <c:choose>
                                <c:when test="${player.previousLesson != null}">
                                    <a href="${pageContext.request.contextPath}/learn?courseId=${player.course.id}&lessonId=${player.previousLesson.id}"
                                       class="btn btn-outline-secondary btn-sm">
                                        <i class="bi bi-chevron-left me-1"></i>Previous
                                    </a>
                                </c:when>
                                <c:otherwise><span></span></c:otherwise>
                            </c:choose>
                            <c:if test="${player.nextLesson != null}">
                                <a href="${pageContext.request.contextPath}/learn?courseId=${player.course.id}&lessonId=${player.nextLesson.id}"
                                   class="btn btn-outline-primary btn-sm">
                                    Next Lesson<i class="bi bi-chevron-right ms-1"></i>
                                </a>
                            </c:if>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <!-- Assessments & Q&A Tabs -->
            <div class="ls-surface p-4">
                <ul class="nav nav-tabs mb-3" role="tablist">
                    <li class="nav-item" role="presentation"><button class="nav-link active" data-bs-toggle="tab" data-bs-target="#tabQuizzes" type="button" role="tab" aria-selected="true">Quizzes (${quizzes.size()})</button></li>
                    <li class="nav-item" role="presentation"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabAssignments" type="button" role="tab" aria-selected="false">Assignments (${assignments.size()})</button></li>
                    <li class="nav-item" role="presentation"><button class="nav-link" data-bs-toggle="tab" data-bs-target="#tabQa" type="button" role="tab" aria-selected="false">Q&amp;A (${discussions.size()})</button></li>
                </ul>
                <div class="tab-content">
                    <div class="tab-pane fade show active" id="tabQuizzes" role="tabpanel">
                        <c:choose>
                            <c:when test="${empty quizzes}">
                                <p class="small text-muted mb-0">No quizzes in this course yet.</p>
                            </c:when>
                            <c:otherwise>
                                <c:forEach items="${quizzes}" var="q">
                                    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 p-3 border rounded-3 mb-2">
                                        <div>
                                            <div class="fw-semibold small"><c:out value="${q.title}"/></div>
                                            <div class="text-muted" style="font-size: 0.78rem;">
                                                ${q.timeLimitMinutes} min · Pass: ${q.passingScorePercent}% · Max attempts: ${q.maxAttempts}
                                            </div>
                                        </div>
                                        <a href="${pageContext.request.contextPath}/quiz?id=${q.id}" class="btn btn-sm btn-ls-primary">Start Quiz</a>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="tab-pane fade" id="tabAssignments" role="tabpanel">
                        <c:choose>
                            <c:when test="${empty assignments}">
                                <p class="small text-muted mb-0">No assignments for this course.</p>
                            </c:when>
                            <c:otherwise>
                                <c:forEach items="${assignments}" var="a">
                                    <c:set var="sub" value="${mySubmissions[a.id]}"/>
                                    <div class="border rounded-3 p-3 mb-3">
                                        <div class="d-flex justify-content-between align-items-center mb-1">
                                            <strong class="small"><c:out value="${a.title}"/></strong>
                                            <span class="badge text-bg-secondary">Max: ${a.maxPoints} pts</span>
                                        </div>
                                        <p class="small text-muted mb-3"><c:out value="${a.instructions}"/></p>
                                        <c:if test="${sub != null}">
                                            <div class="alert alert-info py-2 small">
                                                Status: <strong><c:out value="${sub.status}"/></strong>
                                                <c:if test="${sub.score != null}">
                                                    · Score: <strong>${sub.score}/${a.maxPoints}</strong>
                                                    · Feedback: <c:out value="${sub.feedback}"/>
                                                </c:if>
                                            </div>
                                        </c:if>
                                        <form method="post" action="${pageContext.request.contextPath}/assignment" class="needs-validation" novalidate>
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="assignmentId" value="${a.id}">
                                            <input type="hidden" name="courseId" value="${player.course.id}">
                                            <div class="mb-2">
                                                <textarea name="submissionText" rows="2" class="form-control form-control-sm" required
                                                          aria-label="Assignment submission text"
                                                          placeholder="Describe your implementation or solution..."><c:out value="${sub.submissionText}"/></textarea>
                                                <div class="invalid-feedback">Please enter your solution notes.</div>
                                            </div>
                                            <div class="mb-2">
                                                <input name="attachmentUrl" type="url" class="form-control form-control-sm"
                                                       aria-label="Optional attachment URL"
                                                       placeholder="Optional GitHub/Gist URL (https://...)"
                                                       value="<c:out value='${sub.attachmentUrl}'/>">
                                            </div>
                                            <button type="submit" class="btn btn-sm btn-ls-primary">
                                                ${sub != null ? 'Update Submission' : 'Submit Assignment'}
                                            </button>
                                        </form>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <div class="tab-pane fade" id="tabQa" role="tabpanel">
                        <form method="post" action="${pageContext.request.contextPath}/discussion" class="mb-3 needs-validation" novalidate>
                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                            <input type="hidden" name="courseId" value="${player.course.id}">
                            <input type="hidden" name="source" value="learn">
                            <input name="title" type="text" class="form-control form-control-sm mb-2" aria-label="Question title" placeholder="Question title..." required>
                            <textarea name="body" rows="2" class="form-control form-control-sm mb-2" aria-label="Question details" placeholder="Ask the instructor or peers..." required></textarea>
                            <button type="submit" class="btn btn-sm btn-outline-primary">Ask Question</button>
                        </form>
                        <c:choose>
                            <c:when test="${empty discussions}">
                                <p class="small text-muted mb-0">No Q&amp;A threads yet. Ask the first question above!</p>
                            </c:when>
                            <c:otherwise>
                                <c:forEach items="${discussions}" var="d">
                                    <div class="border rounded-3 p-3 mb-2 small">
                                        <div class="fw-bold"><c:out value="${d.title}"/></div>
                                        <div class="text-muted mb-1">by <c:out value="${d.authorName}"/></div>
                                        <p class="mb-2"><c:out value="${d.body}"/></p>
                                        <c:forEach items="${d.replies}" var="r">
                                            <div class="ms-3 ps-2 border-start text-muted mb-1">
                                                <strong><c:out value="${r.authorName}"/>:</strong> <c:out value="${r.body}"/>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>

        <!-- Lesson Curriculum Sidebar -->
        <aside class="ls-surface p-3 h-100" aria-label="Course curriculum">
            <h2 class="h6 fw-bold pb-2 mb-3 border-bottom">Course Content</h2>
            <c:forEach items="${player.course.sections}" var="sec">
                <div class="mb-3">
                    <div class="small fw-bold text-uppercase text-muted mb-2"><c:out value="${sec.title}"/></div>
                    <div class="d-flex flex-column gap-1">
                        <c:forEach items="${sec.lessons}" var="les">
                            <a href="${pageContext.request.contextPath}/learn?courseId=${player.course.id}&lessonId=${les.id}"
                               class="ls-lesson-item ${player.activeLesson != null && player.activeLesson.id == les.id ? 'active' : ''}"
                               data-lesson-id="${les.id}">
                                <span class="small text-truncate">
                                    <i class="bi ${les.lessonType == 'VIDEO' ? 'bi-play-circle' : 'bi-file-earmark-text'} me-2"></i>
                                    <c:out value="${les.title}"/>
                                </span>
                                <span class="js-lesson-status">
                                    <c:choose>
                                        <c:when test="${les.completed}"><i class="bi bi-check-circle-fill text-success"></i></c:when>
                                        <c:otherwise><i class="bi bi-circle text-muted"></i></c:otherwise>
                                    </c:choose>
                                </span>
                            </a>
                        </c:forEach>
                    </div>
                </div>
            </c:forEach>
        </aside>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
