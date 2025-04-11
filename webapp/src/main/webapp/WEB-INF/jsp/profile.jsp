<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
            <html>

            <head>
                <title>
                    <spring:message code="profile.title" />
                </title>
                <jsp:include page="/WEB-INF/fragments/head.jsp" />
                <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css" />
                <link href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap"
                    rel="stylesheet">
            </head>

            <body>
                <div class="profile-container">
                    <div class="profile-header">
                        <div class="profile-avatar">
                            <c:out value="${user.firstName.charAt(0)}${user.lastName.charAt(0)}" />
                        </div>
                        <div>
                            <h1 class="profile-title">
                                <spring:message code="profile.title" />
                            </h1>
                            <p>
                                <c:out value="${user.mail}" />
                            </p>
                        </div>
                    </div>

                    <div class="profile-info">
                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.firstName" />
                            </div>
                            <div class="profile-value">
                                <c:choose>
                                    <c:when test="${empty user.firstName}">
                                        <spring:message code="profile.notProvided" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${user.firstName}" />
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.lastName" />
                            </div>
                            <div class="profile-value">
                                <c:choose>
                                    <c:when test="${empty user.lastName}">
                                        <spring:message code="profile.notProvided" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${user.lastName}" />
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.email" />
                            </div>
                            <div class="profile-value">
                                <c:out value="${user.mail}" />
                            </div>
                        </div>

                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.birthDate" />
                            </div>
                            <div class="profile-value">
                                <c:choose>
                                    <c:when test="${empty user.birthDate}">
                                        <spring:message code="profile.notProvided" />
                                    </c:when>
                                    <c:otherwise>
                                        <fmt:formatDate value="${user.birthDate}" pattern="dd/MM/yyyy" />
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.gender" />
                            </div>
                            <div class="profile-value">
                                <c:choose>
                                    <c:when test="${empty user.gender}">
                                        <spring:message code="profile.notProvided" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${user.gender}" />
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <div class="profile-field">
                            <div class="profile-label">
                                <spring:message code="profile.language" />
                            </div>
                            <div class="profile-value">
                                <c:choose>
                                    <c:when test="${empty user.u_language}">
                                        <spring:message code="profile.notProvided" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${user.u_language}" />
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>

                    <div class="profile-actions">
                        <a href="<c:url value='/session/'/>" class="back-to-sessions-button">
                            <spring:message code="profile.backToSessions" />
                        </a>
                    </div>
                </div>
            </body>

            </html>