<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
    <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
            <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>

                <head>
                    <title>
                        <spring:message code="profile.title" />
                    </title>
                    <jsp:include page="/WEB-INF/fragments/head.jsp" />
                    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css" />
                    <link
                        href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap"
                        rel="stylesheet">
                </head>

                <body>
                    <header>
                        <h1>
                            <spring:message code="profile.title" />
                        </h1>
                        <div class="user-info">
                            <a href="<c:url value='/session/'/>" class="back-to-sessions-button">
                                <spring:message code="profile.backToSessions" />
                            </a>
                        </div>
                    </header>

                    <div class="profile-container">
                        <div class="profile-header">
                            <div class="profile-avatar">
                                <c:choose>
                                    <c:when test="${empty user.firstName && empty user.lastName}">
                                        <c:out value="${fn:substring(user.mail, 0, 1)}" />
                                    </c:when>
                                    <c:when test="${empty user.firstName}">
                                        <c:out value="${fn:substring(user.lastName, 0, 1)}" />
                                    </c:when>
                                    <c:when test="${empty user.lastName}">
                                        <c:out value="${fn:substring(user.firstName, 0, 1)}" />
                                    </c:when>
                                    <c:otherwise>
                                        <c:out
                                            value="${fn:substring(user.firstName, 0, 1)}${fn:substring(user.lastName, 0, 1)}" />
                                    </c:otherwise>
                                </c:choose>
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
                            <div class="profile-field">
                                <c:url value="/${user.u_id}/details" var="postPath"/>
                                <form:form modelAttribute="UserDetailsForm" action="${postPath}" method="post">
                                <div class="profile-value">
                                    <c:url var="changePassword" value="/${user.u_id}/details"/>
                                    <h1>Change first name</h1>
                                    <label>
                                        <input type="text" name="firstName"/>
                                    </label>
                                    <h1>Change password</h1>
                                        <label>
                                            <input type="text" name="password"/>
                                        </label>
                                    <h1>Change password</h1>
                                    <label>
                                        <input type="text" name="repeatPassword"/>
                                    </label>
                                        <input type="submit" value="changePassword" class="btn-submit"/>
                                </div>
                                </form:form>
                            </div>
                        </div>
                    </div>
                </body>

                </html>