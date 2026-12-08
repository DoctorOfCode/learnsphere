<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="builder" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
                <h1 class="h3 fw-bold mb-0">${course != null ? 'Edit Course Curriculum' : 'Create New Course'}</h1>
                <c:if test="${course != null}">
                    <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="d-flex gap-2">
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="action" value="publish">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <input type="hidden" name="status" value="${course.status == 'PUBLISHED' ? 'DRAFT' : 'PUBLISHED'}">
                        <button type="submit" class="btn btn-sm ${course.status == 'PUBLISHED' ? 'btn-outline-warning' : 'btn-success'}">
                            ${course.status == 'PUBLISHED' ? 'Move to Draft' : 'Publish Course'}
                        </button>
                    </form>
                </c:if>
            </div>

            <!-- Course Metadata Form -->
            <div class="ls-surface p-4 mb-4">
                <h2 class="h6 fw-bold mb-3">1. Course Details</h2>
                <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="needs-validation" novalidate>
                    <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                    <input type="hidden" name="action" value="saveCourse">
                    <c:if test="${course != null}">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <input type="hidden" name="status" value="${course.status}">
                    </c:if>

                    <div class="row g-3">
                        <div class="col-md-8">
                            <label for="cbTitle" class="form-label small fw-semibold">Course Title</label>
                            <input id="cbTitle" name="title" type="text" class="form-control" required maxlength="180"
                                   value="<c:out value='${course.title}'/>">
                            <div class="invalid-feedback">Please enter a course title.</div>
                        </div>
                        <div class="col-md-4">
                            <label for="cbCategory" class="form-label small fw-semibold">Category</label>
                            <select id="cbCategory" name="categoryId" class="form-select" required>
                                <c:forEach items="${categories}" var="cat">
                                    <option value="${cat.id}" ${course != null && course.categoryId == cat.id ? 'selected' : ''}>
                                        <c:out value="${cat.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="col-12">
                            <label for="cbSubtitle" class="form-label small fw-semibold">Subtitle</label>
                            <input id="cbSubtitle" name="subtitle" type="text" class="form-control" required maxlength="300"
                                   value="<c:out value='${course.subtitle}'/>">
                            <div class="invalid-feedback">Please enter a concise subtitle.</div>
                        </div>
                        <div class="col-12">
                            <label for="cbDescription" class="form-label small fw-semibold">Description</label>
                            <textarea id="cbDescription" name="description" rows="3" class="form-control" required><c:out value="${course.description}"/></textarea>
                            <div class="invalid-feedback">Please enter a course overview description.</div>
                        </div>
                        <div class="col-12">
                            <label for="cbOutcomes" class="form-label small fw-semibold">Learning Outcomes (one per line)</label>
                            <textarea id="cbOutcomes" name="learningOutcomes" rows="3" class="form-control"><c:out value="${course.learningOutcomes}"/></textarea>
                        </div>
                        <div class="col-6 col-md-3">
                            <label for="cbLevel" class="form-label small fw-semibold">Level</label>
                            <select id="cbLevel" name="level" class="form-select">
                                <option value="BEGINNER" ${course.level == 'BEGINNER' ? 'selected' : ''}>Beginner</option>
                                <option value="INTERMEDIATE" ${course.level == 'INTERMEDIATE' ? 'selected' : ''}>Intermediate</option>
                                <option value="ADVANCED" ${course.level == 'ADVANCED' ? 'selected' : ''}>Advanced</option>
                            </select>
                        </div>
                        <div class="col-6 col-md-3">
                            <label for="cbPrice" class="form-label small fw-semibold">Price (USD)</label>
                            <input id="cbPrice" name="price" type="number" step="0.01" min="0" class="form-control"
                                   value="${course != null ? course.price : '0.00'}">
                        </div>
                        <div class="col-6 col-md-3">
                            <label for="cbMaxSeats" class="form-label small fw-semibold">Max Seats</label>
                            <input id="cbMaxSeats" name="maxSeats" type="number" min="1" class="form-control"
                                   value="${course != null ? course.maxSeats : 250}">
                        </div>
                        <div class="col-6 col-md-3">
                            <label for="cbThumbnail" class="form-label small fw-semibold">Thumbnail Path</label>
                            <input id="cbThumbnail" name="thumbnailUrl" type="text" class="form-control"
                                   value="<c:out value='${course != null ? course.thumbnailUrl : "/assets/images/courses/java-systems.svg"}'/>">
                        </div>
                    </div>
                    <button type="submit" class="btn btn-ls-primary mt-3">Save Course Details</button>
                </form>
            </div>

            <c:if test="${course != null}">
                <!-- Sections & Lessons -->
                <div class="ls-surface p-4 mb-4">
                    <h2 class="h6 fw-bold mb-3">2. Sections &amp; Lessons</h2>
                    <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="d-flex flex-wrap gap-2 mb-4 needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="action" value="addSection">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <input name="sectionTitle" type="text" class="form-control form-control-sm"
                               style="flex: 1 1 220px;" aria-label="New section title" placeholder="New section title..." required>
                        <button type="submit" class="btn btn-sm btn-outline-primary text-nowrap">Add Section</button>
                    </form>

                    <c:if test="${empty course.sections}">
                        <p class="small text-muted mb-0">No curriculum sections yet. Add a section above to begin structuring lessons.</p>
                    </c:if>

                    <c:forEach items="${course.sections}" var="sec">
                        <div class="border rounded-3 p-3 mb-3">
                            <h3 class="h6 fw-bold mb-2"><c:out value="${sec.title}"/></h3>
                            <ul class="list-group list-group-flush mb-3">
                                <c:forEach items="${sec.lessons}" var="les">
                                    <li class="list-group-item d-flex justify-content-between align-items-center flex-wrap gap-2 px-0 small">
                                        <span class="text-break"><span class="badge badge-ls-soft me-2">${les.lessonType}</span><c:out value="${les.title}"/> (${les.formattedDuration})</span>
                                        <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="m-0">
                                            <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                            <input type="hidden" name="action" value="deleteLesson">
                                            <input type="hidden" name="courseId" value="${course.id}">
                                            <input type="hidden" name="lessonId" value="${les.id}">
                                            <button type="submit" class="btn btn-link btn-sm text-danger p-0">Remove</button>
                                        </form>
                                    </li>
                                </c:forEach>
                            </ul>
                            <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="row g-2 needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="action" value="addLesson">
                                <input type="hidden" name="courseId" value="${course.id}">
                                <input type="hidden" name="sectionId" value="${sec.id}">
                                <div class="col-12 col-md-4"><input name="lessonTitle" type="text" class="form-control form-control-sm" aria-label="Lesson title" placeholder="Lesson title" required></div>
                                <div class="col-6 col-md-2">
                                    <select name="lessonType" class="form-select form-select-sm" aria-label="Lesson type">
                                        <option value="VIDEO">Video</option>
                                        <option value="TEXT">Notes</option>
                                        <option value="RESOURCE">Resource</option>
                                    </select>
                                </div>
                                <div class="col-12 col-md-4"><input name="videoUrl" type="url" class="form-control form-control-sm" aria-label="YouTube URL" placeholder="YouTube URL (optional)"></div>
                                <div class="col-6 col-md-2"><input name="durationMinutes" type="number" min="1" value="15" class="form-control form-control-sm" aria-label="Duration minutes" placeholder="Mins"></div>
                                <div class="col-12 col-md-9"><input name="contentBody" type="text" class="form-control form-control-sm" aria-label="Lesson summary notes" placeholder="Lesson notes / summary..."></div>
                                <div class="col-12 col-md-3 d-grid"><button type="submit" class="btn btn-sm btn-ls-primary">Add Lesson</button></div>
                            </form>
                        </div>
                    </c:forEach>
                </div>

                <!-- Quizzes & Assignments -->
                <div class="row g-4">
                    <div class="col-lg-6">
                        <div class="ls-surface p-4 h-100">
                            <h2 class="h6 fw-bold mb-3">3. Quizzes &amp; Questions</h2>
                            <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="row g-2 mb-3 needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="action" value="addQuiz">
                                <input type="hidden" name="courseId" value="${course.id}">
                                <div class="col-12">
                                    <input name="quizTitle" type="text" class="form-control form-control-sm" aria-label="Quiz title" placeholder="Quiz title" required>
                                    <div class="invalid-feedback">Please enter a quiz title.</div>
                                </div>
                                <div class="col-12">
                                    <input name="quizDescription" type="text" class="form-control form-control-sm" aria-label="Quiz description" placeholder="Quiz description">
                                </div>
                                <div class="col-6 col-sm-3">
                                    <label class="form-label small text-muted mb-1">Minutes</label>
                                    <input name="timeLimitMinutes" type="number" min="1" value="15" class="form-control form-control-sm" aria-label="Time limit in minutes">
                                </div>
                                <div class="col-6 col-sm-3">
                                    <label class="form-label small text-muted mb-1">Pass %</label>
                                    <input name="passingScorePercent" type="number" min="1" max="100" value="70" class="form-control form-control-sm" aria-label="Passing percentage">
                                </div>
                                <div class="col-6 col-sm-3">
                                    <label class="form-label small text-muted mb-1">Attempts</label>
                                    <input name="maxAttempts" type="number" min="1" value="3" class="form-control form-control-sm" aria-label="Max attempts">
                                </div>
                                <div class="col-6 col-sm-3">
                                    <label class="form-label small text-muted mb-1">Mode</label>
                                    <select name="gradingMode" class="form-select form-select-sm" aria-label="Grading mode">
                                        <option value="STANDARD">Standard</option>
                                        <option value="PENALTY">Penalty</option>
                                    </select>
                                </div>
                                <div class="col-12 mt-2"><button type="submit" class="btn btn-sm btn-outline-primary">Create Quiz</button></div>
                            </form>

                            <c:if test="${empty quizzes}">
                                <p class="small text-muted mb-0">No quizzes created for this course yet.</p>
                            </c:if>

                            <c:forEach items="${quizzes}" var="q">
                                <div class="border rounded-3 p-3 mb-3">
                                    <div class="small mb-2">
                                        <strong><c:out value="${q.title}"/></strong> (${q.timeLimitMinutes}m · Pass ${q.passingScorePercent}%)
                                    </div>
                                    <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="row g-2 needs-validation" novalidate>
                                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                        <input type="hidden" name="action" value="addQuestion">
                                        <input type="hidden" name="courseId" value="${course.id}">
                                        <input type="hidden" name="quizId" value="${q.id}">
                                        <div class="col-12 col-sm-9"><input name="questionText" type="text" class="form-control form-control-sm" aria-label="Question prompt" placeholder="Question prompt..." required></div>
                                        <div class="col-12 col-sm-3"><input name="points" type="number" min="1" value="2" class="form-control form-control-sm" aria-label="Question points" title="Points"></div>
                                        <div class="col-12 col-sm-6"><input name="option1" type="text" class="form-control form-control-sm" aria-label="Option 1" placeholder="Option 1" required></div>
                                        <div class="col-12 col-sm-6"><input name="option2" type="text" class="form-control form-control-sm" aria-label="Option 2" placeholder="Option 2" required></div>
                                        <div class="col-12 col-sm-6"><input name="option3" type="text" class="form-control form-control-sm" aria-label="Option 3" placeholder="Option 3"></div>
                                        <div class="col-12 col-sm-6"><input name="option4" type="text" class="form-control form-control-sm" aria-label="Option 4" placeholder="Option 4"></div>
                                        <div class="col-12 col-sm-5">
                                            <select name="correctOption" class="form-select form-select-sm" aria-label="Correct option">
                                                <option value="1">Correct: Option 1</option>
                                                <option value="2">Correct: Option 2</option>
                                                <option value="3">Correct: Option 3</option>
                                                <option value="4">Correct: Option 4</option>
                                            </select>
                                        </div>
                                        <div class="col-12 col-sm-7"><input name="explanation" type="text" class="form-control form-control-sm" aria-label="Answer explanation" placeholder="Explanation (optional)"></div>
                                        <div class="col-12"><button type="submit" class="btn btn-sm btn-ls-primary">Add Question</button></div>
                                    </form>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                    <div class="col-lg-6">
                        <div class="ls-surface p-4 h-100">
                            <h2 class="h6 fw-bold mb-3">4. Assignments</h2>
                            <form method="post" action="${pageContext.request.contextPath}/instructor/course-builder" class="row g-2 mb-3 needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="action" value="addAssignment">
                                <input type="hidden" name="courseId" value="${course.id}">
                                <div class="col-12 col-sm-8"><input name="assignmentTitle" type="text" class="form-control form-control-sm" aria-label="Assignment title" placeholder="Assignment title" required></div>
                                <div class="col-12 col-sm-4"><input name="maxPoints" type="number" min="1" value="100" class="form-control form-control-sm" aria-label="Maximum points" placeholder="Max pts"></div>
                                <div class="col-12"><textarea name="instructions" rows="2" class="form-control form-control-sm" aria-label="Assignment instructions" placeholder="Instructions..." required></textarea></div>
                                <div class="col-12"><button type="submit" class="btn btn-sm btn-outline-primary">Add Assignment</button></div>
                            </form>
                            <c:if test="${empty assignments}">
                                <p class="small text-muted mb-0">No assignments added to this course yet.</p>
                            </c:if>
                            <c:forEach items="${assignments}" var="a">
                                <div class="border rounded p-2 mb-2 small">
                                    <strong><c:out value="${a.title}"/></strong> (Max ${a.maxPoints} pts)
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
