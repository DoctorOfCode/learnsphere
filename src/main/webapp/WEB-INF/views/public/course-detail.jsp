<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<section class="ls-hero py-5">
    <div class="container">
        <div class="row g-4 align-items-center">
            <div class="col-lg-8">
                <div class="d-flex flex-wrap gap-2 mb-3">
                    <span class="badge badge-ls-soft"><c:out value="${course.categoryName}"/></span>
                    <span class="badge text-bg-secondary"><c:out value="${course.level.label}"/></span>
                    <span class="badge badge-ls-accent"><c:out value="${course.language}"/></span>
                </div>
                <h1 class="display-6 fw-bold mb-2"><c:out value="${course.title}"/></h1>
                <p class="lead text-muted mb-3"><c:out value="${course.subtitle}"/></p>
                <div class="d-flex flex-wrap gap-4 small text-muted">
                    <span><i class="bi bi-person-badge me-1"></i>Instructor: <strong><c:out value="${course.instructorName}"/></strong></span>
                    <span><i class="bi bi-star-fill text-warning me-1"></i><strong><c:out value="${course.averageRating}"/></strong> (<c:out value="${course.reviewCount}"/> reviews)</span>
                    <span><i class="bi bi-people-fill me-1"></i><c:out value="${course.enrolledCount}"/> learners</span>
                    <span><i class="bi bi-clock me-1"></i><c:out value="${course.formattedDuration}"/></span>
                </div>
            </div>
            <div class="col-lg-4">
                <div class="ls-surface p-3">
                    <img src="${pageContext.request.contextPath}<c:out value='${course.thumbnailUrl}'/>"
                         alt="<c:out value='${course.title}'/>" class="ls-course-thumb rounded-3 mb-3">
                    <div class="d-flex justify-content-between align-items-center mb-3">
                        <span class="fs-3 fw-bold">
                            <c:choose>
                                <c:when test="${course.free}">Free</c:when>
                                <c:otherwise>$<c:out value="${course.price}"/></c:otherwise>
                            </c:choose>
                        </span>
                        <span class="small text-muted"><c:out value="${remainingSeats}"/> seats left</span>
                    </div>
                    <c:choose>
                        <c:when test="${enrolled}">
                            <a href="${pageContext.request.contextPath}/learn?courseId=${course.id}" class="btn btn-success w-100 mb-2">
                                <i class="bi bi-play-circle-fill me-1"></i>Continue Learning
                            </a>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${pageContext.request.contextPath}/enroll" class="mb-2">
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="courseId" value="${course.id}">
                                <button type="submit" class="btn btn-ls-primary w-100">
                                    <i class="bi bi-lightning-fill me-1"></i>Enroll Now
                                </button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                    <button type="button" class="btn btn-outline-secondary w-100 js-wishlist-toggle" data-course-id="${course.id}">
                        <i class="bi ${wishlisted ? 'bi-heart-fill text-danger' : 'bi-heart'} me-1"></i>Save to Wishlist
                    </button>
                </div>
            </div>
        </div>
    </div>
</section>

<div class="container py-5">
    <div class="row g-4">
        <div class="col-lg-8">
            <div class="ls-surface p-4 mb-4">
                <h2 class="h5 fw-bold mb-3">What You Will Learn</h2>
                <div class="row g-2">
                    <c:forEach items="${course.outcomeList}" var="outcome">
                        <div class="col-md-6 d-flex gap-2 align-items-start small">
                            <i class="bi bi-check-circle-fill text-success mt-1"></i>
                            <span><c:out value="${outcome}"/></span>
                        </div>
                    </c:forEach>
                </div>
                <hr class="my-4">
                <h2 class="h5 fw-bold mb-2">Course Overview</h2>
                <p class="text-muted mb-0"><c:out value="${course.description}"/></p>
            </div>

            <div class="ls-surface p-4 mb-4">
                <h2 class="h5 fw-bold mb-3">Curriculum (<c:out value="${course.lessonCount}"/> lessons)</h2>
                <div class="accordion" id="syllabusAccordion">
                    <c:forEach items="${course.sections}" var="sec" varStatus="st">
                        <div class="accordion-item">
                            <h3 class="accordion-header">
                                <button class="accordion-button ${st.index > 0 ? 'collapsed' : ''}" type="button"
                                        data-bs-toggle="collapse" data-bs-target="#sec_${sec.id}">
                                    <span class="fw-semibold"><c:out value="${sec.title}"/></span>
                                    <span class="badge badge-ls-soft ms-auto me-2">${sec.lessons.size()} lessons</span>
                                </button>
                            </h3>
                            <div id="sec_${sec.id}" class="accordion-collapse collapse ${st.index == 0 ? 'show' : ''}">
                                <div class="accordion-body p-2">
                                    <c:forEach items="${sec.lessons}" var="les">
                                        <div class="d-flex justify-content-between align-items-center gap-2 p-2 border-bottom small">
                                            <div class="min-w-0 text-break">
                                                <i class="bi ${les.lessonType == 'VIDEO' ? 'bi-play-btn' : 'bi-file-text'} me-2 text-primary" aria-hidden="true"></i>
                                                <c:out value="${les.title}"/>
                                                <c:if test="${les.preview}">
                                                    <span class="badge badge-ls-accent ms-2">Preview</span>
                                                </c:if>
                                            </div>
                                            <span class="text-muted text-nowrap"><c:out value="${les.formattedDuration}"/></span>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>

            <div id="reviews" class="ls-surface p-4 mb-4">
                <h2 class="h5 fw-bold mb-3">Student Reviews</h2>
                <c:if test="${enrolled}">
                    <form method="post" action="${pageContext.request.contextPath}/review" class="mb-4 p-3 rounded-3 border needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <div class="row g-2 mb-2">
                            <div class="col-md-4">
                                <label for="reviewRating" class="form-label small fw-semibold">Rating</label>
                                <select id="reviewRating" name="rating" class="form-select form-select-sm" required>
                                    <option value="5">5 Stars — Excellent</option>
                                    <option value="4">4 Stars — Very Good</option>
                                    <option value="3">3 Stars — Solid</option>
                                    <option value="2">2 Stars — Fair</option>
                                    <option value="1">1 Star — Needs Work</option>
                                </select>
                            </div>
                            <div class="col-md-8">
                                <label for="reviewTitle" class="form-label small fw-semibold">Headline</label>
                                <input id="reviewTitle" name="title" type="text" class="form-control form-control-sm" placeholder="Summarize your experience" maxlength="150">
                            </div>
                        </div>
                        <div class="mb-2">
                            <textarea name="comment" rows="2" class="form-control form-control-sm" aria-label="Review comment" placeholder="Share helpful feedback..." required></textarea>
                            <div class="invalid-feedback">Please write a review comment.</div>
                        </div>
                        <button type="submit" class="btn btn-sm btn-ls-primary">Submit Review</button>
                    </form>
                </c:if>
                <c:choose>
                    <c:when test="${empty reviews}">
                        <p class="text-muted small mb-0">No reviews yet. Be the first enrolled student to review!</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${reviews}" var="rev">
                            <div class="border-bottom pb-3 mb-3">
                                <div class="d-flex justify-content-between small">
                                    <strong><c:out value="${rev.studentName}"/></strong>
                                    <span class="text-warning"><i class="bi bi-star-fill"></i> <c:out value="${rev.rating}"/>/5</span>
                                </div>
                                <c:if test="${not empty rev.title}">
                                    <div class="fw-semibold small mt-1"><c:out value="${rev.title}"/></div>
                                </c:if>
                                <p class="small text-muted mb-0 mt-1"><c:out value="${rev.comment}"/></p>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <div id="discussions" class="ls-surface p-4">
                <h2 class="h5 fw-bold mb-3">Course Q&amp;A Discussions</h2>
                <c:if test="${currentUser != null}">
                    <form method="post" action="${pageContext.request.contextPath}/discussion" class="mb-4 p-3 rounded-3 border needs-validation" novalidate>
                        <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                        <input type="hidden" name="courseId" value="${course.id}">
                        <div class="mb-2">
                            <input name="title" type="text" class="form-control form-control-sm" aria-label="Question title" placeholder="Ask a question..." required>
                            <div class="invalid-feedback">Please enter a question title.</div>
                        </div>
                        <div class="mb-2">
                            <textarea name="body" rows="2" class="form-control form-control-sm" aria-label="Question details" placeholder="Provide context or code details..." required></textarea>
                            <div class="invalid-feedback">Please add question details.</div>
                        </div>
                        <button type="submit" class="btn btn-sm btn-outline-primary">Post Question</button>
                    </form>
                </c:if>
                <c:if test="${empty discussions}">
                    <p class="text-muted small mb-0">No Q&amp;A threads yet. Ask a question to start the discussion.</p>
                </c:if>
                <c:forEach items="${discussions}" var="disc">
                    <div class="border rounded-3 p-3 mb-3">
                        <div class="d-flex justify-content-between align-items-center mb-1">
                            <strong class="small"><c:out value="${disc.title}"/></strong>
                            <c:if test="${disc.resolved}">
                                <span class="badge text-bg-success">Resolved</span>
                            </c:if>
                        </div>
                        <div class="small text-muted mb-2">
                            by <c:out value="${disc.authorName}"/> (<c:out value="${disc.authorRole}"/>)
                        </div>
                        <p class="small mb-2 text-break"><c:out value="${disc.body}"/></p>
                        <c:forEach items="${disc.replies}" var="rep">
                            <div class="ms-3 ps-3 border-start small mb-2 text-break">
                                <div class="fw-semibold">
                                    <c:out value="${rep.authorName}"/>
                                    <c:if test="${rep.accepted}"><span class="badge text-bg-success ms-1">Accepted</span></c:if>
                                </div>
                                <div class="text-muted"><c:out value="${rep.body}"/></div>
                            </div>
                        </c:forEach>
                        <c:if test="${currentUser != null}">
                            <form method="post" action="${pageContext.request.contextPath}/discussion" class="d-flex flex-wrap gap-2 mt-2 needs-validation" novalidate>
                                <input type="hidden" name="_csrf" value="<c:out value='${csrfToken}'/>">
                                <input type="hidden" name="action" value="reply">
                                <input type="hidden" name="courseId" value="${course.id}">
                                <input type="hidden" name="discussionId" value="${disc.id}">
                                <input name="body" type="text" class="form-control form-control-sm" style="flex: 1 1 200px;" aria-label="Reply text" placeholder="Write a reply..." required>
                                <button type="submit" class="btn btn-sm btn-secondary">Reply</button>
                            </form>
                        </c:if>
                    </div>
                </c:forEach>
            </div>
        </div>

        <div class="col-lg-4">
            <div class="ls-surface p-4">
                <h2 class="h6 fw-bold mb-2">About the Instructor</h2>
                <div class="fw-semibold"><c:out value="${course.instructorName}"/></div>
                <div class="small text-muted mb-3"><c:out value="${course.instructorHeadline}"/></div>
                <h3 class="h6 fw-bold mb-2">Assessments Included</h3>
                <ul class="list-unstyled small text-muted mb-0">
                    <li><i class="bi bi-check2-square me-2 text-primary"></i>${quizzes.size()} graded quizzes</li>
                    <li><i class="bi bi-file-earmark-code me-2 text-primary"></i>${assignments.size()} practical assignments</li>
                    <li><i class="bi bi-award me-2 text-primary"></i>PDF completion certificate</li>
                </ul>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
