<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
                <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                    <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                        <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                            <%@ taglib prefix="s" tagdir="/WEB-INF/tags/Sessions" %>
                                <html class="background-color">

                                <head>
                                    <title>
                                        <spring:message code="session.all.wTitle" />
                                    </title>
                                    <jsp:include page="/WEB-INF/fragments/head.jsp" />
                                    <meta charset="UTF-8">
                                    <link rel="stylesheet"
                                        href="${pageContext.request.contextPath}/css/Sessions/allSessions.css" />
                                    <link rel="stylesheet"
                                        href="${pageContext.request.contextPath}/css/Layout/header.css" />
                                    <link rel="stylesheet"
                                        href="${pageContext.request.contextPath}/css/Utils/global.css" />
                                    <link rel="stylesheet"
                                        href="${pageContext.request.contextPath}/css/Sessions/sessionCard.css" />
                                    <link rel="stylesheet"
                                        href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css" />

                                    <link rel="stylesheet"
                                        href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                                </head>


                                <body class="fade-in">
                                    <l:header user="${loggedUser}" />


                                    <div class="hero-section">
                                        <div class="hero-content">
                                            <h1 class="hero-title">
                                                <spring:message code="landing.welcome.title" />
                                            </h1>
                                            <p class="hero-subtitle">
                                                <spring:message code="landing.welcome.subtitle" />
                                            </p>

                                            <div class="hero-options">
                                                <div class="option-card">
                                                    <div class="option-content">
                                                        <h3>
                                                            <spring:message code="landing.create.title" />
                                                        </h3>
                                                        <p>
                                                            <spring:message code="landing.create.description" />
                                                        </p>
                                                        <button
                                                            class="uk-button create-button primary-color on-primary-color myhover"
                                                            onclick="openModal('create-session-modal')">
                                                            <spring:message code="landing.create.button" />
                                                        </button>
                                                    </div>
                                                </div>

                                                <div class="option-card">
                                                    <div class="option-content">
                                                        <h3>
                                                            <spring:message code="landing.join.title" />
                                                        </h3>
                                                        <p>
                                                            <spring:message code="landing.join.description" />
                                                        </p>
                                                        <a href="#available-sessions"
                                                            class="uk-button create-button text-primary-color background-color myhover">
                                                            <spring:message code="landing.join.button" />
                                                        </a>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                    <div id="available-sessions">
                                        <div class="container">

                                            <ul class="uk-tab uk-flex-center uk-margin-medium-bottom"
                                                uk-tab="connect: #session-tabs">
                                                <li class="uk-active"><a href="#">
                                                        <spring:message code="session.tabs.allGroups" />
                                                    </a></li>
                                                <c:if test="${loggedUser != null}">
                                                    <li><a href="#">
                                                            <spring:message code="session.tabs.myGroups" />
                                                        </a></li>
                                                    <li><a href="#">
                                                            <spring:message code="session.tabs.joinedGroups" />
                                                        </a></li>
                                                </c:if>
                                            </ul>
                                            <ul id="session-tabs" class="uk-switcher">
                                                <li>
                                                    <div class="filter-button-section">
                                                        <button id="toggle-filters-btn" class="uk-button" type="button">
                                                        </button>
                                                    </div>

                                                    <c:url var="filterAction" value="/session" />
                                                    <div class="filter-section uk-animation-slide-top"
                                                        id="filters-container" style="display: none;">
                                                        <div class="uk-container">
                                                            <form:form action="${filterAction}" method="GET"
                                                                modelAttribute="sessionFilterForm" cssClass="filter-form"
                                                                id="sessionFilterForm">
                                                                <div class="uk-grid-medium" uk-grid>
                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <form:label path="location"
                                                                            cssClass="uk-form-label">
                                                                            <spring:message
                                                                                code="session.filters.location" />
                                                                        </form:label>
                                                                        <div class="uk-form-controls">
                                                                            <form:select path="location"
                                                                                cssClass="uk-select">
                                                                                <spring:message var="locationHint"
                                                                                    code="session.filters.locationSelect" />
                                                                                <spring:message var="unassigned"
                                                                                    code="session.filters.unassigned" />
                                                                                <form:option value=""
                                                                                    label="${locationHint}" />
                                                                                <form:option value="-"
                                                                                    label="${unassigned}" />
                                                                                <c:forEach items="${locations}"
                                                                                    var="loc">
                                                                                    <form:option
                                                                                        value="${loc.displayName}"
                                                                                        label="${loc.displayName}" />
                                                                                </c:forEach>
                                                                            </form:select>
                                                                        </div>
                                                                    </div>

                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <form:label path="groupName"
                                                                            cssClass="uk-form-label">
                                                                            <spring:message
                                                                                code="session.filters.groupName" />
                                                                        </form:label>
                                                                        <div class="uk-form-controls">
                                                                            <spring:message var="groupNamePlaceholder"
                                                                                code="session.filters.groupNamePlaceholder" />
                                                                            <form:input path="groupName"
                                                                                cssClass="uk-input"
                                                                                placeholder="${groupNamePlaceholder}" />
                                                                        </div>
                                                                    </div>

                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <form:label path="startDate"
                                                                            cssClass="uk-form-label">
                                                                            <spring:message
                                                                                code="session.filters.startdate" />
                                                                        </form:label>
                                                                        <div class="uk-form-controls">
                                                                            <form:input path="startDate"
                                                                                cssClass="uk-input" type="date" />
                                                                        </div>
                                                                    </div>

                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <form:label path="endDate"
                                                                            cssClass="uk-form-label">
                                                                            <spring:message
                                                                                code="session.filters.enddate" />
                                                                        </form:label>
                                                                        <div class="uk-form-controls">
                                                                            <form:input path="endDate"
                                                                                cssClass="uk-input" type="date"
                                                                                onkeydown="return false;" />
                                                                        </div>
                                                                    </div>

                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <form:label path="sport"
                                                                            cssClass="uk-form-label">
                                                                            <spring:message
                                                                                code="session.filters.sport" />
                                                                        </form:label>
                                                                        <div class="uk-form-controls">
                                                                            <form:select path="sport"
                                                                                cssClass="uk-select">
                                                                                <spring:message var="sportHint"
                                                                                    code="session.filters.sportSelect" />
                                                                                <form:option value=""
                                                                                    label="${sportHint}" />
                                                                                <c:forEach items="${sports}"
                                                                                    var="sportType">
                                                                                    <form:option value="${sportType}"
                                                                                        label="${sportType.displayName}" />
                                                                                </c:forEach>
                                                                            </form:select>
                                                                        </div>
                                                                    </div>

                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <div class="uk-form-controls uk-flex uk-flex-middle"
                                                                            style="height: 100%;">
                                                                            <form:checkbox path="isPrivate"
                                                                                id="isPrivate" cssClass="uk-checkbox" />
                                                                            <form:label path="isPrivate"
                                                                                cssClass="uk-form-label uk-margin-small-left">
                                                                                <spring:message
                                                                                    code="session.filters.private" />
                                                                            </form:label>
                                                                        </div>
                                                                    </div>

                                                                    <c:if test="${loggedUser != null}">
                                                                    <div class="uk-width-1-2@s uk-width-1-4@m">
                                                                        <div class="uk-form-controls uk-flex uk-flex-middle" style="height: 100%;">
                                                                            <form:checkbox path="withFriends" id="withFriends" cssClass="uk-checkbox" />
                                                                            <form:label path="withFriends" cssClass="uk-form-label uk-margin-small-left">
                                                                                <spring:message code="session.filters.withFriends" />
                                                                            </form:label>
                                                                        </div>
                                                                    </div>
                                                                    </c:if>

                                                                    <div class="uk-width-1-1 uk-margin-small-top">
                                                                        <div
                                                                            class="filter-button-group uk-flex uk-flex-right">
                                                                            <c:url var="clearUrl" value="/session" />

                                                                            <a href="${clearUrl}"
                                                                                class="uk-button filter-button filter-button-secondary accent-color uk-width-auto">
                                                                                <span uk-icon="refresh"></span>
                                                                                <spring:message
                                                                                    code="session.filters.clear" />
                                                                            </a>
                                                                            <button
                                                                                class="uk-button on-primary-color filter-button filter-button-primary uk-width-auto"
                                                                                type="submit">
                                                                                <span uk-icon="search"></span>
                                                                                <spring:message
                                                                                    code="session.filters.apply" />
                                                                            </button>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                                <form:hidden path="page" />
                                                                <form:hidden path="pageSize" />
                                                            </form:form>
                                                        </div>
                                                    </div>

                                                    <c:if test="${empty sessions}">
                                                        <spring:message code="session.all.noSessions"
                                                            var="noSessionsMessage" />
                                                        <p class="no-sessions-message">
                                                            <span uk-icon="icon: search; ratio: 2"></span>
                                                            <c:out value="${noSessionsMessage}" />
                                                        </p>
                                                    </c:if>

                                                    <c:if test="${not empty sessions}">
                                                        <div class="sessions-grid">
                                                            <c:forEach var="session" items="${sessions}">
                                                                <div hidden id="session-allgroups"
                                                                    data-is-private="${session.isPrivate}"
                                                                    data-is-joined="${userSessions.contains(session.sId)}"
                                                                    data-is-sessionId="${session.sId}"
                                                                    data-is-pending="${pendingRequests.contains(session.sId)}">
                                                                </div>
                                                                <c:choose>
                                                                    <c:when
                                                                        test="${session.isPrivate && pendingRequests.contains(session.sId)}">
                                                                        <s:sessionCardPending session="${session}"
                                                                            matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                                              sessionFriends="${sessionsWithFriends.get(session)}"/>
                                                                    </c:when>
                                                                    <c:when
                                                                        test="${session.isPrivate && userSessions.contains(session.sId)}">
                                                                        <s:sessionCardPublic session="${session}"
                                                                            userSessions="${userSessions}"
                                                                            matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                            sessionFriends="${sessionsWithFriends.get(session)}"/>
                                                                    </c:when>
                                                                    <c:when test="${session.isPrivate}">
                                                                        <s:sessionCardPrivate session="${session}"
                                                                            userSessions="${userSessions}"
                                                                            matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                           sessionFriends="${sessionsWithFriends.get(session)}"/>
                                                                    </c:when>
                                                                    <c:otherwise>
                                                                        <s:sessionCardPublic session="${session}"
                                                                            userSessions="${userSessions}"
                                                                            matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                            sessionFriends="${sessionsWithFriends.get(session)}"/>
                                                                    </c:otherwise>
                                                                </c:choose>
                                                            </c:forEach>
                                                        </div>
                                                    </c:if>

                                                    <c:if test="${not empty sessions}">
                                                        <c:if test="${totalPages > 1}">
                                                            <div
                                                                class="pagination uk-margin-medium-top uk-flex uk-flex-center">
                                                                <ul class="uk-pagination">
                                                                    <c:url var="prevUrl" value="/session">
                                                                        <c:param name="location"
                                                                            value="${sessionFilterForm.location}" />
                                                                        <c:param name="groupName"
                                                                            value="${sessionFilterForm.groupName}" />
                                                                        <c:param name="startDate"
                                                                            value="${sessionFilterForm.startDate}" />
                                                                        <c:param name="endDate"
                                                                            value="${sessionFilterForm.endDate}" />
                                                                        <c:param name="isPrivate"
                                                                            value="${sessionFilterForm.isPrivate}" />
                                                                        <c:param name="myGroups"
                                                                            value="${sessionFilterForm.myGroups}" />
                                                                        <c:param name="joinedGroups"
                                                                            value="${sessionFilterForm.joinedGroups}" />
                                                                        <c:param name="sport"
                                                                            value="${sessionFilterForm.sport}" />
                                                                        <c:param name="page"
                                                                            value="${sessionFilterForm.pageOrDefault - 1}" />
                                                                        <c:param name="pageSize"
                                                                            value="${sessionFilterForm.pageSizeOrDefault}" />
                                                                    </c:url>
                                                                    <li
                                                                        class="${sessionFilterForm.pageOrDefault <= 1 ? 'uk-disabled' : ''}">
                                                                        <c:choose>
                                                                            <c:when
                                                                                test="${sessionFilterForm.pageOrDefault > 1}">
                                                                                <a href="${prevUrl}"><span
                                                                                        uk-pagination-previous></span></a>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <span><span
                                                                                        uk-pagination-previous></span></span>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </li>

                                                                    <c:set var="startPage"
                                                                        value="${sessionFilterForm.pageOrDefault > 3 ? sessionFilterForm.pageOrDefault - 2 : 1}" />
                                                                    <c:set var="endPage"
                                                                        value="${sessionFilterForm.pageOrDefault + 2 < totalPages ? sessionFilterForm.pageOrDefault + 2 : totalPages}" />

                                                                    <c:if test="${startPage > 1}">
                                                                        <c:url var="firstPageUrl" value="/session">
                                                                            <c:param name="location"
                                                                                value="${sessionFilterForm.location}" />
                                                                            <c:param name="groupName"
                                                                                value="${sessionFilterForm.groupName}" />
                                                                            <c:param name="startDate"
                                                                                value="${sessionFilterForm.startDate}" />
                                                                            <c:param name="endDate"
                                                                                value="${sessionFilterForm.endDate}" />
                                                                            <c:param name="isPrivate"
                                                                                value="${sessionFilterForm.isPrivate}" />
                                                                            <c:param name="myGroups"
                                                                                value="${sessionFilterForm.myGroups}" />
                                                                            <c:param name="sport"
                                                                                value="${sessionFilterForm.sport}" />
                                                                            <c:param name="joinedGroups"
                                                                                value="${sessionFilterForm.joinedGroups}" />
                                                                            <c:param name="page" value="1" />
                                                                            <c:param name="pageSize"
                                                                                value="${sessionFilterForm.pageSizeOrDefault}" />
                                                                        </c:url>
                                                                        <li><a href="${firstPageUrl}">1</a></li>
                                                                        <li class="uk-disabled"><span>…</span></li>
                                                                    </c:if>

                                                                    <c:forEach var="i" begin="${startPage}"
                                                                        end="${endPage}">
                                                                        <c:url var="pageUrl" value="/session">
                                                                            <c:param name="location"
                                                                                value="${sessionFilterForm.location}" />
                                                                            <c:param name="groupName"
                                                                                value="${sessionFilterForm.groupName}" />
                                                                            <c:param name="startDate"
                                                                                value="${sessionFilterForm.startDate}" />
                                                                            <c:param name="endDate"
                                                                                value="${sessionFilterForm.endDate}" />
                                                                            <c:param name="isPrivate"
                                                                                value="${sessionFilterForm.isPrivate}" />
                                                                            <c:param name="myGroups"
                                                                                value="${sessionFilterForm.myGroups}" />
                                                                            <c:param name="joinedGroups"
                                                                                value="${sessionFilterForm.joinedGroups}" />
                                                                            <c:param name="page" value="${i}" />
                                                                            <c:param name="pageSize"
                                                                                value="${sessionFilterForm.pageSizeOrDefault}" />
                                                                        </c:url>
                                                                        <li
                                                                            class="${i == sessionFilterForm.pageOrDefault ? 'uk-active' : ''}">
                                                                            <c:choose>
                                                                                <c:when
                                                                                    test="${i == sessionFilterForm.pageOrDefault}">
                                                                                    <span>${i}</span>
                                                                                </c:when>
                                                                                <c:otherwise>
                                                                                    <a href="${pageUrl}">${i}</a>
                                                                                </c:otherwise>
                                                                            </c:choose>
                                                                        </li>
                                                                    </c:forEach>

                                                                    <c:if test="${endPage < totalPages}">
                                                                        <li class="uk-disabled"><span>…</span></li>
                                                                        <c:url var="lastPageUrl" value="/session">
                                                                            <c:param name="location"
                                                                                value="${sessionFilterForm.location}" />
                                                                            <c:param name="groupName"
                                                                                value="${sessionFilterForm.groupName}" />
                                                                            <c:param name="startDate"
                                                                                value="${sessionFilterForm.startDate}" />
                                                                            <c:param name="endDate"
                                                                                value="${sessionFilterForm.endDate}" />
                                                                            <c:param name="isPrivate"
                                                                                value="${sessionFilterForm.isPrivate}" />
                                                                            <c:param name="myGroups"
                                                                                value="${sessionFilterForm.myGroups}" />
                                                                            <c:param name="joinedGroups"
                                                                                value="${sessionFilterForm.joinedGroups}" />
                                                                            <c:param name="sport"
                                                                                value="${sessionFilterForm.sport}" />
                                                                            <c:param name="page"
                                                                                value="${totalPages}" />
                                                                            <c:param name="pageSize"
                                                                                value="${sessionFilterForm.pageSizeOrDefault}" />
                                                                        </c:url>
                                                                        <li><a href="${lastPageUrl}">${totalPages}</a>
                                                                        </li>
                                                                    </c:if>

                                                                    <c:url var="nextUrl" value="/session">
                                                                        <c:param name="location"
                                                                            value="${sessionFilterForm.location}" />
                                                                        <c:param name="groupName"
                                                                            value="${sessionFilterForm.groupName}" />
                                                                        <c:param name="startDate"
                                                                            value="${sessionFilterForm.startDate}" />
                                                                        <c:param name="endDate"
                                                                            value="${sessionFilterForm.endDate}" />
                                                                        <c:param name="isPrivate"
                                                                            value="${sessionFilterForm.isPrivate}" />
                                                                        <c:param name="myGroups"
                                                                            value="${sessionFilterForm.myGroups}" />
                                                                        <c:param name="sport"
                                                                            value="${sessionFilterForm.sport}" />
                                                                        <c:param name="joinedGroups"
                                                                            value="${sessionFilterForm.joinedGroups}" />
                                                                        <c:param name="page"
                                                                            value="${sessionFilterForm.pageOrDefault + 1}" />
                                                                        <c:param name="pageSize"
                                                                            value="${sessionFilterForm.pageSizeOrDefault}" />
                                                                    </c:url>
                                                                    <li
                                                                        class="${sessionFilterForm.pageOrDefault >= totalPages ? 'uk-disabled' : ''}">
                                                                        <c:choose>
                                                                            <c:when
                                                                                test="${sessionFilterForm.pageOrDefault < totalPages}">
                                                                                <a href="${nextUrl}"><span
                                                                                        uk-pagination-next></span></a>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <span><span
                                                                                        uk-pagination-next></span></span>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </li>
                                                                </ul>
                                                            </div>
                                                        </c:if>
                                                    </c:if>
                                                </li>
                                                <li>
                                                    <c:if test="${empty myGroups}">
                                                        <p class="no-sessions-message">
                                                            <span uk-icon="icon: users; ratio: 2"></span>
                                                            <spring:message code="session.all.noMyGroups" />
                                                        </p>
                                                    </c:if>
                                                    <c:if test="${not empty myGroups}">
                                                        <div class="sessions-grid">
                                                            <c:forEach var="session" items="${myGroups}">
                                                                <div hidden id="session-allgroups"
                                                                    data-is-private="${session.isPrivate}"
                                                                    data-is-joined="${userSessions.contains(session.sId)}"
                                                                    data-is-sessionId="${session.sId}"
                                                                    data-is-pending="${pendingRequests.contains(session.sId)}">
                                                                </div>
                                                                <s:sessionCardPublic session="${session}"
                                                                    userSessions="${userSessions}"
                                                                    matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                    sessionFriends="${myGroupsWithFriends.get(session)}"/>
                                                            </c:forEach>
                                                        </div>
                                                        <c:url var="prevMyUrl" value="/session">
                                                            <c:param name="activeTab" value="myGroups" />
                                                            <c:param name="pageMy" value="${pageMy-1}" />
                                                            <c:param name="pageSize" value="${pageSize}" />
                                                        </c:url>
                                                        <c:url var="nextMyUrl" value="/session">
                                                            <c:param name="activeTab" value="myGroups" />
                                                            <c:param name="pageMy" value="${pageMy+1}" />
                                                            <c:param name="pageSize" value="${pageSize}" />
                                                        </c:url>
                                                        <div
                                                            class="pagination uk-margin-medium-top uk-flex uk-flex-center">
                                                            <ul class="uk-pagination">
                                                                <li class="${pageMy<=1?'uk-disabled':''}">
                                                                    <c:choose>
                                                                        <c:when test="${pageMy>1}">
                                                                            <a href="${prevMyUrl}"><span
                                                                                    uk-pagination-previous></span></a>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <span><span
                                                                                    uk-pagination-previous></span></span>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </li>
                                                                <li class="uk-active"><span>${pageMy}</span></li>
                                                                <li class="${hasNextMy?'':'uk-disabled'}">
                                                                    <c:choose>
                                                                        <c:when test="${hasNextMy}">
                                                                            <a href="${nextMyUrl}"><span
                                                                                    uk-pagination-next></span></a>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <span><span
                                                                                    uk-pagination-next></span></span>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </li>
                                                            </ul>
                                                        </div>
                                                    </c:if>
                                                </li>

                                                <li>
                                                    <c:if test="${empty myJoinedGroups}">
                                                        <p class="no-sessions-message">
                                                            <span uk-icon="icon: link; ratio: 2"></span>
                                                            <spring:message code="session.all.noJoinedGroups" />
                                                        </p>
                                                    </c:if>
                                                    <c:if test="${not empty myJoinedGroups}">
                                                        <div class="sessions-grid">
                                                            <c:forEach var="session" items="${myJoinedGroups}">
                                                                <div hidden id="session-allgroups"
                                                                    data-is-private="${session.isPrivate}"
                                                                    data-is-joined="${userSessions.contains(session.sId)}"
                                                                    data-is-sessionId="${session.sId}"
                                                                    data-is-pending="${pendingRequests.contains(session.sId)}">
                                                                </div>
                                                                <s:sessionCardPublic session="${session}"
                                                                    userSessions="${userSessions}"
                                                                    matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                    sessionFriends="${myJoinedGroupsWithFriends.get(session)}"/>
                                                            </c:forEach>
                                                        </div>
                                                        <c:url var="prevJoinedUrl" value="/session">
                                                            <c:param name="activeTab" value="joinedGroups" />
                                                            <c:param name="pageJoined" value="${pageJoined-1}" />
                                                            <c:param name="pageSize" value="${pageSize}" />
                                                        </c:url>
                                                        <c:url var="nextJoinedUrl" value="/session">
                                                            <c:param name="activeTab" value="joinedGroups" />
                                                            <c:param name="pageJoined" value="${pageJoined+1}" />
                                                            <c:param name="pageSize" value="${pageSize}" />
                                                        </c:url>
                                                        <div
                                                            class="pagination uk-margin-medium-top uk-flex uk-flex-center">
                                                            <ul class="uk-pagination">
                                                                <li class="${pageJoined<=1?'uk-disabled':''}">
                                                                    <c:choose>
                                                                        <c:when test="${pageJoined>1}">
                                                                            <a href="${prevJoinedUrl}"><span
                                                                                    uk-pagination-previous></span></a>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <span><span
                                                                                    uk-pagination-previous></span></span>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </li>
                                                                <li class="uk-active"><span>${pageJoined}</span></li>
                                                                <li class="${hasNextJoined?'':'uk-disabled'}">
                                                                    <c:choose>
                                                                        <c:when test="${hasNextJoined}">
                                                                            <a href="${nextJoinedUrl}"><span
                                                                                    uk-pagination-next></span></a>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <span><span
                                                                                    uk-pagination-next></span></span>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </li>
                                                            </ul>
                                                        </div>
                                                    </c:if>
                                                </li>
                                            </ul>
                                        </div>

                                        <c:if test="${openModal == true}">
                                            <div hidden id="modal-opener" data-open-modal="create-session-modal"></div>
                                        </c:if>
                                        <spring:message code="create.group" var="modalTitle" />
                                        <t:modal modalId="create-session-modal" title="${modalTitle}">
                                            <t:createSessionForm modelAttribute="sessionCreateForm" />
                                        </t:modal>

                                    </div>
                                    <script src="${pageContext.request.contextPath}/js/components/modal.js"></script>
                                    <script src="${pageContext.request.contextPath}/js/sessions/allSessions.js">
                                    </script>


                                </body>

                                </html>