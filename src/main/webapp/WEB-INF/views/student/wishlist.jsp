<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<jsp:include page="/WEB-INF/views/layout/header.jsp"/>
<c:set var="activeNav" value="wishlist" scope="request"/>

<div class="container py-4">
    <div class="ls-dashboard-shell">
        <jsp:include page="/WEB-INF/views/layout/dashboard-sidebar.jsp"/>

        <div>
            <h1 class="h3 fw-bold mb-4">Saved Wishlist</h1>
            <c:choose>
                <c:when test="${empty wishlistCourses}">
                    <div class="ls-empty-state">
                        <i class="bi bi-heart fs-1 text-muted mb-2 d-block"></i>
                        <h5>Your wishlist is empty</h5>
                        <p class="text-muted small mb-3">Tap the heart icon on any course in the catalog to save it here.</p>
                        <a href="${pageContext.request.contextPath}/catalog" class="btn btn-ls-primary btn-sm">Explore Catalog</a>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="row g-3">
                        <c:forEach items="${wishlistCourses}" var="c">
                            <div class="col-md-6">
                                <div class="ls-surface p-3 h-100 d-flex flex-column">
                                    <div class="d-flex justify-content-between align-items-start mb-2">
                                        <span class="badge badge-ls-soft"><c:out value="${c.categoryName}"/></span>
                                        <button type="button" class="btn btn-sm ls-theme-btn js-wishlist-toggle" data-course-id="${c.id}" aria-label="Remove from wishlist">
                                            <i class="bi bi-heart-fill text-danger"></i>
                                        </button>
                                    </div>
                                    <h2 class="h6 fw-bold mb-1"><c:out value="${c.title}"/></h2>
                                    <p class="small text-muted mb-3"><c:out value="${c.subtitle}"/></p>
                                    <a href="${pageContext.request.contextPath}/course?id=${c.id}" class="btn btn-sm btn-ls-primary mt-auto align-self-start">View Course</a>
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
