<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                    <%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
                        <%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

                            <html>

                            <head>
                                <title>
                                    <spring:message code="event.teams.title" />
                                </title>
                                <jsp:include page="/WEB-INF/fragments/head.jsp" />
                                <link rel="stylesheet" href="<c:url value='/css/Events/allEvents.css'/>" />
                                <link rel="stylesheet" href="<c:url value='/css/Events/events.css'/>" />
                                <link rel="stylesheet" href="<c:url value='/css/Utils/global.css'/>" />
                                <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>" />
                                <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>" />
                                <link rel="stylesheet"
                                    href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                                <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                                <script
                                    src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                            </head>

                            <body class="background-color">
                                <l:header user="${loggedUser}" />

                                <div class="container">
                                    <div class="back-button-container">
                                        <a href="#" class="back-button" onclick="window.history.back(); return false;">
                                            <span uk-icon="icon: arrow-left"></span>
                                        </a>
                                        <h1 class="uk-margin-auto">
                                            <spring:message code="event.teams.title" />
                                        </h1>
                                    </div>

                                    <div
                                        class="uk-card uk-card-default uk-border-rounded uk-box-shadow-small uk-margin-medium">
                                        <div class="uk-card-header uk-background-muted">
                                            <div class="uk-flex uk-flex-middle uk-flex-between">
                                                <h3 class="uk-card-title uk-margin-remove text-primary-color">
                                                    <span uk-icon="calendar" class="uk-margin-small-right"></span>
                                                    <fmt:parseDate value="${event.scheduledAt}"
                                                        pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both" />
                                                    <fmt:formatDate value="${parsedDate}" type="both" dateStyle="long"
                                                        timeStyle="short" />
                                                </h3>
                                                <span class="uk-badge accent-bg-color on-primary-color">
                                                    <c:out value="${event.participants}" />/
                                                    <c:out value="${event.maxParticipants}" />
                                                </span>
                                            </div>
                                        </div>
                                        <div class="uk-card-body">
                                            <p><strong>📍</strong>
                                                <c:out value="${event.location}" />
                                            </p>
                                        </div>
                                    </div>

                                    <c:choose>
                                        <c:when test="${empty team1 && empty team2}">
                                            <div class="uk-alert-primary" uk-alert>
                                                <p class="uk-text-center">
                                                    <span uk-icon="icon: warning"></span>
                                                    <spring:message code="event.teams.no.teams" />
                                                </p>
                                            </div>
                                        </c:when>
                                        <c:otherwise>
                                            <div class="uk-child-width-1-2@m uk-grid-match" uk-grid>
                                                <c:if test="${not empty team1}">
                                                    <div>
                                                        <div
                                                            class="uk-card uk-card-default uk-card-body uk-border-rounded uk-box-shadow-small">
                                                            <h3 class="uk-card-title text-primary-color">
                                                                <span uk-icon="users"
                                                                    class="uk-margin-small-right"></span>
                                                                <spring:message code="label.team1" />
                                                                <span
                                                                    class="uk-badge accent-bg-color on-primary-color uk-margin-small-left">
                                                                    <c:out value="${team1.size()}" />
                                                                </span>
                                                            </h3>
                                                            <ul class="uk-list uk-list-divider">
                                                                <c:forEach var="player" items="${team1}">
                                                                    <li class="uk-flex uk-flex-middle">
                                                                        <img src="<c:url value='/images/users/${player.uId}'/>"
                                                                            alt="Usuario"
                                                                            class="uk-border-circle uk-margin-small-right"
                                                                            width="40" height="40"
                                                                            onerror="this.src='${pageContext.request.contextPath}/images/logo.png'" />
                                                                        <div>
                                                                            <p class="uk-margin-remove">
                                                                                <c:out value="${player.mail}" />
                                                                            </p>
                                                                        </div>
                                                                    </li>
                                                                </c:forEach>
                                                            </ul>
                                                        </div>
                                                    </div>
                                                </c:if>

                                                <c:if test="${not empty team2}">
                                                    <div>
                                                        <div
                                                            class="uk-card uk-card-default uk-card-body uk-border-rounded uk-box-shadow-small">
                                                            <h3 class="uk-card-title text-primary-color">
                                                                <span uk-icon="users"
                                                                    class="uk-margin-small-right"></span>
                                                                <spring:message code="label.team2" />
                                                                <span
                                                                    class="uk-badge accent-bg-color on-primary-color uk-margin-small-left">
                                                                    <c:out value="${team2.size()}" />
                                                                </span>
                                                            </h3>
                                                            <ul class="uk-list uk-list-divider">
                                                                <c:forEach var="player" items="${team2}">
                                                                    <li class="uk-flex uk-flex-middle">
                                                                        <img src="<c:url value='/images/users/${player.uId}'/>"
                                                                            alt="Usuario"
                                                                            class="uk-border-circle uk-margin-small-right"
                                                                            width="40" height="40"
                                                                            onerror="this.src='${pageContext.request.contextPath}/images/logo.png'" />
                                                                        <div>
                                                                            <p class="uk-margin-remove">
                                                                                <c:out value="${player.mail}" />
                                                                            </p>
                                                                        </div>
                                                                    </li>
                                                                </c:forEach>
                                                            </ul>
                                                        </div>
                                                    </div>
                                                </c:if>
                                            </div>
                                        </c:otherwise>
                                    </c:choose>
                                </div>

                            </body>

                            </html>