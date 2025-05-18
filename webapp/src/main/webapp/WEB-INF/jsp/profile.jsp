<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
        <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
            <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                    <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
                        <html>

                        <head>
                            <meta charset="UTF-8">
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <title>
                                <spring:message code="profile.title" />
                            </title>
                            <jsp:include page="/WEB-INF/fragments/head.jsp" />
                            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Profile/profile.css" />
                            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
                            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
                            <link rel="stylesheet"
                                href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                            <link rel="stylesheet"
                                href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">
                        </head>

                        <body <c:if test="${openPasswordModal != null && openPasswordModal}">
                            data-open-password-modal="true"</c:if>>

                            <header class="site-header primary-color">
                                <div class="header-content">
                                    <h1 class="site-title on-primary-color">
                                        <a href="<c:url value='/'/>" class="uk-link-heading">
                                            <spring:message code="index.title" />
                                        </a>
                                    </h1>

                                    <div class="uk-flex uk-flex-middle">
                                        <h3 class="uk-margin-remove on-primary-color">
                                            <spring:message code="profile.profile" />
                                        </h3>
                                    </div>

                                    <div style="width: 100px;"></div>
                                </div>
                            </header>


                            <div class="uk-container uk-margin-medium-top">
                                <div
                                    class="uk-flex uk-flex-column uk-flex-middle uk-flex-row@m uk-flex-start@m uk-margin-medium-bottom">
                                    <div class="profile-avatar-container">
                                        <div class="profile-image-container">
                                            <div id="profile-avatar" class="profile-avatar">
                                                <c:choose>
                                                    <c:when test="${user.imageId > 0}">
                                                        <img src="${pageContext.request.contextPath}/images/users/${user.uId}"
                                                            alt="Profile Image" class="profile-image" />
                                                        <div class="profile-initial" style="display: none;"></div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <div class="profile-initial">
                                                            <c:choose>
                                                                <c:when
                                                                    test="${empty user.firstName && empty user.lastName}">
                                                                    <c:out value="${fn:substring(user.mail,0,1)}" />
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <c:out
                                                                        value="${fn:substring(user.firstName,0,1)}${fn:substring(user.lastName,0,1)}" />
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                            <div class="image-upload-overlay"
                                                onclick="document.getElementById('profileImageUpload').click();">
                                                <i class="fas fa-pencil-alt"></i>
                                            </div>
                                        </div>
                                        <form method="POST"
                                            action="${pageContext.request.contextPath}/images/users/${user.uId}"
                                            enctype="multipart/form-data" class="image-upload-form">
                                            <input type="file" name="image" id="profileImageUpload"
                                                onchange="this.form.submit();" accept="image/*" />
                                            <input type="submit" value="Submit" />
                                        </form>
                                    </div>

                                    <div
                                        class="uk-flex uk-flex-column uk-flex-middle uk-flex-start@m uk-margin-medium-left@m">
                                        <h2 class="uk-margin-remove-bottom" id="user-name">
                                            <c:out value="${user.firstName} ${ user.lastName}" />
                                        </h2>
                                        <p class="uk-text-muted" id="user-email">
                                            <c:out value="${user.mail}" />
                                        </p>
                                    </div>

                                    <div class="uk-margin-auto-left uk-margin-top uk-margin-remove-top@m">
                                        <button class="uk-button primary-color on-primary-color primary-color-hover"
                                            uk-toggle="target: #modal-password">
                                            <i class="fas fa-lock uk-margin-small-right"></i>
                                            <spring:message code="profile.password.change" />
                                        </button>
                                    </div>
                                </div>

                                <c:url value="/profile/${user.uId}/password" var="passwordPath" />
                                <c:url value="/profile/${user.uId}/details" var="detailsPath" />

                                <c:set var="activeMainTab"
                                    value="${empty param.activeMainTab ? 'profile' : param.activeMainTab}" />
                                <ul uk-tab class="uk-flex-center"
                                    uk-switcher="animation: uk-animation-fade; connect: .switcher-container">
                                    <li class="${activeMainTab=='profile'?'uk-active':''}"><a>
                                            <spring:message code="profile.profile" />
                                        </a></li>
                                    <li class="${activeMainTab=='stats'  ?'uk-active':''}"><a>
                                            <spring:message code="profile.stats" />
                                        </a></li>
                                    <li class="${activeMainTab=='events' ?'uk-active':''}"><a>
                                            <spring:message code="profile.events" />
                                        </a></li>
                                </ul>

                                <div class="switcher-container uk-switcher">
                                    <div>
                                        <div class="uk-card uk-card-default uk-card-body">
                                            <h3 class="uk-card-title">
                                                <spring:message code="profile.editProfile" />
                                            </h3>
                                            <p class="uk-text-muted">
                                                <spring:message code="profile.subtitle" />
                                            </p>

                                            <form:form action="${detailsPath}" modelAttribute="userDetailsForm"
                                                method="post" cssClass="uk-form-stacked">
                                                <div class="uk-margin">
                                                    <div class="uk-grid-small" uk-grid>
                                                        <div class="uk-width-1-2@s">
                                                            <form:label path="firstName" class="uk-form-label">
                                                                <spring:message code="label.firstName" />
                                                            </form:label>
                                                            <spring:message var="firsN" code="placeholder.firstName" />
                                                            <form:input path="firstName" cssClass="uk-input"
                                                                placeholder="${firsN}" />
                                                        </div>
                                                        <div class="profile-value">
                                                        </div>
                                                        <div class="uk-form-controls">
                                                            <form:errors path="firstName" cssClass="error-message"
                                                                element="div" />
                                                        </div>

                                                        <div class="uk-width-1-2@s">
                                                            <form:label path="lastName" class="uk-form-label">
                                                                <spring:message code="label.lastName" />
                                                            </form:label>
                                                            <div class="profile-value">
                                                                <spring:message var="lastN"
                                                                    code="placeholder.lastName" />
                                                                <form:input path="lastName" cssClass="uk-input"
                                                                    placeholder="${lastN}" />
                                                            </div>
                                                            <div class="uk-form-controls">
                                                                <form:errors path="lastName" cssClass="error-message"
                                                                    element="div" />
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>

                                                <div class="uk-margin">
                                                    <form:label path="language">
                                                        <spring:message code="label.language" />
                                                    </form:label>
                                                    <div class="profile-value">
                                                        <form:select path="language" cssClass="uk-form-label">
                                                            <spring:message var="esPh" code="language.option.es" />
                                                            <spring:message var="enPh" code="language.option.en" />
                                                            <form:option value="es" label="${esPh}" />
                                                            <form:option value="en" label="${enPh}" />
                                                        </form:select>
                                                    </div>
                                                    <div class="uk-form-controls">
                                                        <form:errors path="language" cssClass="error-message"
                                                            element="div" />
                                                    </div>
                                                </div>

                                                <div class="uk-margin">
                                                    <input type="submit"
                                                        value="<spring:message code='profile.saveChanges'/>"
                                                        class="btn-submit" />
                                                </div>
                                            </form:form>
                                        </div>
                                    </div>

                                    <div>
                                        <div class="uk-card uk-card-default uk-card-body">
                                            <h3 class="uk-card-title">
                                                <spring:message code="profile.your" />
                                                <spring:message code="profile.stats" />
                                            </h3>
                                            <p class="uk-text-muted"></p>

                                            <div class="uk-grid-small uk-child-width-1-2@s uk-margin-medium-top"
                                                uk-grid>
                                                <div>
                                                    <h4 class="uk-text-muted uk-margin-small-bottom">
                                                        <spring:message code="profile.groups" />
                                                    </h4>
                                                    <p class="uk-text-large uk-text-bold">
                                                        <c:out value="${TotalSessions}" />
                                                    </p>
                                                </div>
                                                <div>
                                                    <h4 class="uk-text-muted uk-margin-small-bottom">
                                                        <spring:message code="profile.eventsAttended" />
                                                    </h4>
                                                    <p class="uk-text-large uk-text-bold">
                                                        <c:out value="${TotalEvents}" />
                                                    </p>
                                                </div>
                                            </div>
                                            <c:choose>
                                                <c:when test="${empty FootballEvents && empty TennisEvents}">
                                                    <div class="uk-text-center uk-margin-large-top">
                                                        <p class="uk-text-muted">
                                                            <spring:message code="event.no.stats" />
                                                        </p>
                                                    </div>
                                                </c:when>
                                                <c:otherwise>
                                                    <div class="uk-margin-large-top">
                                                        <h3 class="uk-heading-line"><span>
                                                                <spring:message code="profile.sportsStatistics" />
                                                            </span></h3>
                                                        <c:if test="${!empty FootballEvents}">
                                                            <div class="uk-margin-medium-top">
                                                                <div class="sport-header">
                                                                    <h4>
                                                                        <spring:message code="profile.football" />
                                                                    </h4>
                                                                </div>

                                                                <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-4@s uk-margin-medium-top"
                                                                    uk-grid>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message code="events.title" />
                                                                            </h5>
                                                                            <p class="stat-value" id="football-matches">
                                                                                <c:out
                                                                                    value="${FootballEvents.totalMatches}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message code="label.goals" />
                                                                            </h5>
                                                                            <p class="stat-value" id="football-goals">
                                                                                <c:out
                                                                                    value="${FootballEvents.goals}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="event.stats.assists" />
                                                                            </h5>
                                                                            <p class="stat-value" id="football-assists">
                                                                                <c:out
                                                                                    value="${FootballEvents.assists}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="profile.eventswonlost" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="football-events-winloss">
                                                                                <c:out value="${FootballEvents.wins}" />
                                                                                /
                                                                                <c:out
                                                                                    value="${FootballEvents.losses}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.winrate" />
                                                                            </h5>
                                                                            <p class="stat-value" id="football-winrate">
                                                                                <c:out
                                                                                    value="${FootballEvents.winRate}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.yellow_card" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="football-yellow-cards">
                                                                                <c:out
                                                                                    value="${FootballEvents.yellowCards}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.red_cards" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="football-red-cards">
                                                                                <c:out
                                                                                    value="${FootballEvents.redCards}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                </div>

                                                                <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-3@s uk-margin-medium-top"
                                                                    uk-grid>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="event.form.stats.minutesPlayed" />
                                                                            </h5>
                                                                            <p class="stat-value" id="football-minutes">
                                                                                <c:out
                                                                                    value="${FootballEvents.minutesPlayed}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${!empty TennisEvents}">
                                                            <div class="uk-margin-large-top">
                                                                <div class="sport-header">
                                                                    <h4>
                                                                        <spring:message code="profile.tennis" />
                                                                    </h4>
                                                                </div>

                                                                <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-4@s uk-margin-medium-top"
                                                                    uk-grid>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message code="events.title" />
                                                                            </h5>
                                                                            <p class="stat-value" id="tennis-matches">
                                                                                <c:out
                                                                                    value="${TennisEvents.totalMatches}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="profile.gameswonlost" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="tennis-games-winloss">
                                                                                <c:out
                                                                                    value="${TennisEvents.gamesWon}" />/
                                                                                <c:out
                                                                                    value="${TennisEvents.gamesLost}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.aces" />
                                                                            </h5>
                                                                            <p class="stat-value" id="tennis-aces">
                                                                                <c:out value="${TennisEvents.aces}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="profile.eventswonlost" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="tennis-events-winloss">
                                                                                <c:out value="${TennisEvents.wins}" />/
                                                                                <c:out value="${TennisEvents.losses}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.winrate" />
                                                                            </h5>
                                                                            <p class="stat-value" id="tennis-winrate">
                                                                                <c:out
                                                                                    value="${TennisEvents.winRate}" />%
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                                <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-3@s uk-margin-medium-top"
                                                                    uk-grid>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="profile.setswonlost" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="tennis-sets-winloss">
                                                                                <c:out
                                                                                    value="${TennisEvents.setsWon}" />/
                                                                                <c:out
                                                                                    value="${TennisEvents.setsLost}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                    <div>
                                                                        <div class="stat-card">
                                                                            <h5 class="stat-title">
                                                                                <spring:message
                                                                                    code="session.stats.doubleFaults" />
                                                                            </h5>
                                                                            <p class="stat-value"
                                                                                id="tennis-double-faults">
                                                                                <c:out
                                                                                    value="${TennisEvents.doubleFaults}" />
                                                                            </p>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </div>
                                                        </c:if>
                                                    </div>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>

                                    <div>
                                        <div class="uk-card uk-card-default uk-card-body">
                                            <h3 class="uk-card-title">
                                                <spring:message code="profile.your" />
                                                <spring:message code="profile.events" />
                                            </h3>
                                            <p class="uk-text-muted">
                                                <spring:message code="profile.upcomingandpast" />
                                            </p>

                                            <c:set var="activeSubTab"
                                                value="${empty param.activeSubTab ? 'upcoming' : param.activeSubTab}" />

                                            <ul uk-tab class="uk-margin-medium-bottom">
                                                <li class="${activeSubTab == 'upcoming' ? 'uk-active' : ''}">
                                                    <a>
                                                        <spring:message code="profile.upcoming" />
                                                    </a>
                                                </li>
                                                <li class="${activeSubTab == 'past'     ? 'uk-active' : ''}">
                                                    <a>
                                                        <spring:message code="profile.past" />
                                                    </a>
                                                </li>
                                                <li class="${activeSubTab == 'uploaded' ? 'uk-active' : ''}">
                                                    <a>
                                                        <spring:message code="profile.uploaded" />
                                                    </a>
                                                </li>
                                            </ul>

                                            <ul class="uk-switcher">
                                                <li>
                                                    <div id="upcoming-events" class="uk-margin-medium-top">
                                                        <c:if test="${empty upcomingEvents}">
                                                            <div class="uk-alert-primary" uk-alert>
                                                                <p class="uk-text-center">
                                                                    <span uk-icon="icon: info"></span>
                                                                    <spring:message code="profile.noUpcoming" />
                                                                </p>
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${not empty upcomingEvents}">
                                                            <div class="uk-flex uk-flex-center uk-margin-large-top">
                                                                <ul class="uk-pagination">
                                                                    <li
                                                                        class="${currentPageUpcoming <= 1 ? 'uk-disabled':''}">
                                                                        <c:url var="prevU" value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming-1}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab"
                                                                                value="upcoming" />
                                                                        </c:url>
                                                                        <a href="${prevU}" uk-pagination-previous></a>
                                                                    </li>
                                                                    <li
                                                                        class="${upcomingEvents.size() lt pageSize ? 'uk-disabled':''}">
                                                                        <c:url var="nextU" value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming+1}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab"
                                                                                value="upcoming" />
                                                                        </c:url>
                                                                        <a href="${nextU}" uk-pagination-next></a>
                                                                    </li>
                                                                </ul>
                                                            </div>
                                                        </c:if>
                                                        <c:forEach items="${upcomingEvents}" var="event">
                                                            <t:profileEvents event="${event}" type="upcoming" />
                                                        </c:forEach>
                                                    </div>
                                                </li>

                                                <li>
                                                    <div id="past-events" class="uk-margin-medium-top">
                                                        <c:if test="${empty pastEvents && empty uploadedEvents}">
                                                            <div class="uk-alert-primary" uk-alert>
                                                                <p class="uk-text-center">
                                                                    <span uk-icon="icon: info"></span>
                                                                    <spring:message code="profile.noPast" />
                                                                </p>
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${not empty pastEvents}">
                                                            <div class="uk-flex uk-flex-center uk-margin-large-top">
                                                                <ul class="uk-pagination">
                                                                    <li
                                                                        class="${currentPagePast <= 1 ? 'uk-disabled':''}">
                                                                        <c:url var="prevP" value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast-1}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab" value="past" />
                                                                        </c:url>
                                                                        <a href="${prevP}" uk-pagination-previous></a>
                                                                    </li>
                                                                    <li
                                                                        class="${pastEvents.size() lt pageSize ? 'uk-disabled':''}">
                                                                        <c:url var="nextP" value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast+1}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab" value="past" />
                                                                        </c:url>
                                                                        <a href="${nextP}" uk-pagination-next></a>
                                                                    </li>
                                                                </ul>
                                                            </div>
                                                        </c:if>
                                                        <c:forEach items="${pastEvents}" var="event">
                                                            <t:profileEvents event="${event}" type="past" />
                                                        </c:forEach>
                                                    </div>
                                                </li>

                                                <li>
                                                    <div id="uploaded-events" class="uk-margin-medium-top">
                                                        <c:if test="${empty uploadedEvents}">
                                                            <div class="uk-alert-primary" uk-alert>
                                                                <p class="uk-text-center">
                                                                    <span uk-icon="icon: info"></span>
                                                                    <spring:message code="profile.noUploaded" />
                                                                </p>
                                                            </div>
                                                        </c:if>
                                                        <c:if test="${not empty uploadedEvents}">
                                                            <div class="uk-flex uk-flex-center uk-margin-large-top">
                                                                <ul class="uk-pagination">
                                                                    <li
                                                                        class="${currentPageUploaded <= 1 ? 'uk-disabled':''}">
                                                                        <c:url var="prevUpl"
                                                                            value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast}" />
                                                                            <c:param name="pageUploaded"
                                                                                value="${currentPageUploaded - 1}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab"
                                                                                value="uploaded" />
                                                                        </c:url>
                                                                        <a href="${prevUpl}" uk-pagination-previous></a>
                                                                    </li>
                                                                    <li
                                                                        class="${uploadedEvents.size() lt pageSize ? 'uk-disabled':''}">
                                                                        <c:url var="nextUpl"
                                                                            value="/profile/${user.uId}">
                                                                            <c:param name="pageUpcoming"
                                                                                value="${currentPageUpcoming}" />
                                                                            <c:param name="pagePast"
                                                                                value="${currentPagePast}" />
                                                                            <c:param name="pageUploaded"
                                                                                value="${currentPageUploaded + 1}" />
                                                                            <c:param name="pageSize"
                                                                                value="${pageSize}" />
                                                                            <c:param name="activeMainTab"
                                                                                value="events" />
                                                                            <c:param name="activeSubTab"
                                                                                value="uploaded" />
                                                                        </c:url>
                                                                        <a href="${nextUpl}" uk-pagination-next></a>
                                                                    </li>
                                                                </ul>
                                                            </div>
                                                            <c:forEach var="event" items="${uploadedEvents}">
                                                                <t:profileEvents event="${event}"
                                                                    type="already_uploaded" />
                                                            </c:forEach>
                                                        </c:if>
                                                    </div>
                                                </li>
                                            </ul>
                                        </div>
                                    </div>
                                </div>
                            </div>

                            <div id="modal-password" uk-modal>
                                <div class="uk-modal-dialog uk-modal-body">
                                    <button class="uk-modal-close-default" type="button" uk-close></button>
                                    <h2 class="uk-modal-title">
                                        <spring:message code="profile.password.change" />
                                    </h2>
                                    <form:form action="${passwordPath}" modelAttribute="passForm" method="post">
                                        <form:errors cssClass="global-error uk-alert-danger" element="p" />
                                        <div class="uk-margin">
                                            <form:label path="password" cssClass="password-label">
                                                <spring:message code="profile.password.new" />
                                            </form:label>
                                            <div class="uk-inline uk-width-1-1">
                                                <spring:message var="newPassword" code="placeholder.newPassword" />
                                                <form:password path="password" id="password" cssClass="uk-input"
                                                    placeholder="${newPassword}" />
                                                <a class="uk-form-icon uk-form-icon-flip" href="#" uk-icon="icon: eye"
                                                    onclick="togglePassword(this, 'password', 'repeatPassword'); return false;"></a>
                                            </div>
                                            <form:errors path="password" cssClass="uk-text-danger" element="p" />
                                        </div>
                                        <div class="uk-margin">
                                            <form:label path="repeatPassword" cssClass="password-label">
                                                <spring:message code="profile.password.repeat" />
                                            </form:label>
                                            <div class="uk-inline uk-width-1-1">
                                                <spring:message var="repeatP" code="placeholder.repeatPassword" />
                                                <form:password path="repeatPassword" id="repeatPassword"
                                                    cssClass="uk-input" placeholder="${repeatP}" />
                                            </div>
                                            <form:errors path="repeatPassword" cssClass="uk-text-danger" element="p" />
                                        </div>
                                        <div class="uk-text-right">
                                            <button type="submit"
                                                class="uk-button primary-color on-primary-color primary-color-hover">
                                                <spring:message code="profile.password.save" />
                                            </button>
                                        </div>
                                    </form:form>
                                </div>
                            </div>
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                            <script src="${pageContext.request.contextPath}/js/profile.js"></script>
                            <script src="${pageContext.request.contextPath}/js/register&login/register.js"></script>
                        </body>

                        </html>