<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center flex-wrap gap-2 mb-4">
        <div>
            <h1 class="h2 fw-bold mb-1">Course Catalog</h1>
            <p class="text-muted mb-0">Filter by discipline, level, or search live across all published tracks.</p>
        </div>
        <span class="badge badge-ls-soft px-3 py-2">
            <c:out value="${coursePage.totalElements}"/> courses available
        </span>
    </div>

    <form id="catalogFilterForm" method="get" action="${pageContext.request.contextPath}/catalog" class="ls-surface p-3 mb-4">
        <div class="row g-2 align-items-end">
            <div class="col-md-4">
                <label for="catalogSearchInput" class="form-label small fw-semibold">Search</label>
                <div class="input-group">
                    <span class="input-group-text"><i class="bi bi-search"></i></span>
                    <input id="catalogSearchInput" name="q" type="search" class="form-control"
                           placeholder="Search courses, skills, or instructors..." value="<c:out value='${q}'/>">
                </div>
            </div>
            <div class="col-6 col-md-3">
                <label for="categoryFilter" class="form-label small fw-semibold">Category</label>
                <select id="categoryFilter" name="category" class="form-select">
                    <option value="">All Categories</option>
                    <c:forEach items="${categories}" var="cat">
                        <option value="${cat.id}" ${selectedCategory == cat.id ? 'selected' : ''}>
                            <c:out value="${cat.name}"/> (<c:out value="${cat.courseCount}"/>)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-6 col-md-2">
                <label for="levelFilter" class="form-label small fw-semibold">Level</label>
                <select id="levelFilter" name="level" class="form-select">
                    <option value="">All Levels</option>
                    <option value="BEGINNER" ${selectedLevel == 'BEGINNER' ? 'selected' : ''}>Beginner</option>
                    <option value="INTERMEDIATE" ${selectedLevel == 'INTERMEDIATE' ? 'selected' : ''}>Intermediate</option>
                    <option value="ADVANCED" ${selectedLevel == 'ADVANCED' ? 'selected' : ''}>Advanced</option>
                </select>
            </div>
            <div class="col-8 col-md-2">
                <label for="sortFilter" class="form-label small fw-semibold">Sort By</label>
                <select id="sortFilter" name="sort" class="form-select">
                    <option value="popular" ${selectedSort == 'popular' ? 'selected' : ''}>Most Popular</option>
                    <option value="rating" ${selectedSort == 'rating' ? 'selected' : ''}>Highest Rated</option>
                    <option value="newest" ${selectedSort == 'newest' ? 'selected' : ''}>Newest</option>
                    <option value="price_asc" ${selectedSort == 'price_asc' ? 'selected' : ''}>Price: Low to High</option>
                    <option value="title" ${selectedSort == 'title' ? 'selected' : ''}>Title A–Z</option>
                </select>
            </div>
            <div class="col-4 col-md-1 d-grid">
                <button type="submit" class="btn btn-ls-primary">Apply</button>
            </div>
        </div>
    </form>

    <div id="catalogCourseGrid" class="row g-4" aria-live="polite">
        <c:choose>
            <c:when test="${empty coursePage.content}">
                <div class="col-12">
                    <div class="ls-empty-state">
                        <i class="bi bi-journal-x fs-1 text-muted mb-2 d-block"></i>
                        <h5>No courses match your filters</h5>
                        <p class="text-muted mb-3">Try clearing your search or choosing another category.</p>
                        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-outline-primary btn-sm">Reset Filters</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${coursePage.content}" var="c">
                    <div class="col-md-6 col-lg-4">
                        <article class="ls-course-card">
                            <div class="position-relative">
                                <img src="${pageContext.request.contextPath}<c:out value='${c.thumbnailUrl}'/>"
                                     alt="<c:out value='${c.title}'/>" class="ls-course-thumb">
                                <button type="button"
                                        class="btn ls-theme-btn btn-sm rounded-circle position-absolute top-0 end-0 m-2 shadow-sm js-wishlist-toggle"
                                        data-course-id="${c.id}" aria-label="Save course to wishlist"
                                        aria-pressed="${wishlistIds != null && wishlistIds.contains(c.id) ? 'true' : 'false'}">
                                    <i class="bi ${wishlistIds != null && wishlistIds.contains(c.id) ? 'bi-heart-fill text-danger' : 'bi-heart'}"></i>
                                </button>
                            </div>
                            <div class="p-3 d-flex flex-column flex-grow-1">
                                <div class="d-flex justify-content-between align-items-center mb-2">
                                    <span class="badge badge-ls-soft"><c:out value="${c.categoryName}"/></span>
                                    <span class="badge text-bg-secondary"><c:out value="${c.level.label}"/></span>
                                </div>
                                <h2 class="h6 fw-bold mb-1"><c:out value="${c.title}"/></h2>
                                <p class="text-muted small mb-3"><c:out value="${c.subtitle}"/></p>
                                <div class="small text-muted mb-3">
                                    <i class="bi bi-person-circle me-1"></i><c:out value="${c.instructorName}"/>
                                    <span class="mx-2">·</span>
                                    <i class="bi bi-clock me-1"></i><c:out value="${c.formattedDuration}"/>
                                    <span class="mx-2">·</span>
                                    <i class="bi bi-star-fill text-warning me-1"></i><c:out value="${c.averageRating}"/>
                                </div>
                                <div class="mt-auto d-flex justify-content-between align-items-center pt-2 border-top">
                                    <span class="fw-bold">
                                        <c:choose>
                                            <c:when test="${c.free}">Free</c:when>
                                            <c:otherwise>$<c:out value="${c.price}"/></c:otherwise>
                                        </c:choose>
                                    </span>
                                    <a href="${pageContext.request.contextPath}/course?id=${c.id}" class="btn btn-sm btn-ls-primary">View Course</a>
                                </div>
                            </div>
                        </article>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </div>

    <c:if test="${coursePage.totalPages > 1}">
        <nav id="catalogPagination" class="mt-4 d-flex justify-content-center" aria-label="Catalog pagination">
            <ul class="pagination">
                <c:url var="prevUrl" value="/catalog">
                    <c:param name="page" value="${coursePage.pageNumber - 1}"/>
                    <c:param name="q" value="${q}"/>
                    <c:param name="category" value="${selectedCategory}"/>
                    <c:param name="level" value="${selectedLevel}"/>
                    <c:param name="sort" value="${selectedSort}"/>
                </c:url>
                <li class="page-item ${!coursePage.hasPrevious ? 'disabled' : ''}">
                    <a class="page-link" href="${prevUrl}">Previous</a>
                </li>
                <c:forEach begin="1" end="${coursePage.totalPages}" var="p">
                    <c:url var="pageUrl" value="/catalog">
                        <c:param name="page" value="${p}"/>
                        <c:param name="q" value="${q}"/>
                        <c:param name="category" value="${selectedCategory}"/>
                        <c:param name="level" value="${selectedLevel}"/>
                        <c:param name="sort" value="${selectedSort}"/>
                    </c:url>
                    <li class="page-item ${p == coursePage.pageNumber ? 'active' : ''}">
                        <a class="page-link" href="${pageUrl}">${p}</a>
                    </li>
                </c:forEach>
                <c:url var="nextUrl" value="/catalog">
                    <c:param name="page" value="${coursePage.pageNumber + 1}"/>
                    <c:param name="q" value="${q}"/>
                    <c:param name="category" value="${selectedCategory}"/>
                    <c:param name="level" value="${selectedLevel}"/>
                    <c:param name="sort" value="${selectedSort}"/>
                </c:url>
                <li class="page-item ${!coursePage.hasNext ? 'disabled' : ''}">
                    <a class="page-link" href="${nextUrl}">Next</a>
                </li>
            </ul>
        </nav>
    </c:if>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp"/>
