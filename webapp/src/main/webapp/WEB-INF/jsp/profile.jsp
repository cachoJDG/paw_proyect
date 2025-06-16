<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags/Sessions" %>
<%@ taglib prefix="sprinng" uri="http://java.sun.com/jsp/jstl/fmt" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>
        <spring:message code="profile.title" />
    </title>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Profile/profile.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/sessionCard.css" />
    <link
            href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap"
            rel="stylesheet">
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
    <link rel="stylesheet"
          href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

</head>
<body <c:if test="${openPasswordModal != null && openPasswordModal}">data-open-password-modal="true"</c:if>>

<header class="site-header primary-color">
    <div class="header-content">
        <h1 class="site-title on-primary-color">
            <a href="<c:url value='/'/>" class="uk-link-heading">
                <spring:message code="index.title"/>
            </a>
        </h1>

        <div class="uk-flex uk-flex-middle">
            <h3 class="uk-margin-remove on-primary-color">
                <spring:message code="profile.profile"/>
            </h3>
        </div>

        <div style="width: 100px;"></div>
    </div>
</header>
<c:if test="${!isProfileOwner}">
<a href="javascript:history.back()" class="back-button uk-margin-small-left uk-margin-small-top" uk-icon="icon: arrow-left"></a>
</c:if>
<div class="uk-container uk-margin-medium-top">
    <div class="uk-flex uk-flex-column uk-flex-middle uk-flex-row@m uk-flex-start@m uk-margin-medium-bottom">
        <div class="profile-avatar-container">
            <div class="profile-image-container">
                <div id="profile-avatar" class="profile-avatar">
                    <c:choose>
                        <c:when test="${user.profileImg != null}">
                            <img src="${pageContext.request.contextPath}/images/users/${user.uId}"
                                 alt="Profile Image" class="profile-image" />
                            <div class="profile-initial" style="display: none;"></div>
                        </c:when>
                        <c:otherwise>
                            <div class="profile-initial">
                                <c:choose>
                                    <c:when test="${empty user.firstName && empty user.lastName}">
                                        <c:out value="${fn:substring(user.mail,0,1)}"/>
                                    </c:when>
                                    <c:otherwise>
                                        <c:out value="${fn:substring(user.firstName,0,1)}${fn:substring(user.lastName,0,1)}"/>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </div>
                <c:if test="${isProfileOwner}">
                    <div class="image-upload-overlay" onclick="document.getElementById('profileImageUpload').click();">
                        <i uk-icon="pencil"></i>
                    </div>
                    <form method="POST"
                          action="${pageContext.request.contextPath}/images/users/${user.uId}"
                          enctype="multipart/form-data" class="image-upload-form">
                        <input type="file" name="image" id="profileImageUpload"
                               onchange="this.form.submit();" accept="image/*" />
                        <input type="submit" value="Submit" />
                    </form>
                </c:if>
            </div>

        </div>

        <div class="uk-flex uk-flex-column uk-flex-middle uk-flex-start@m uk-margin-medium-left@m">
            <h2 class="uk-margin-remove-bottom" id="user-name"><c:out value="${user.firstName} ${ user.lastName}"/></h2>
            <p class="uk-text-muted" id="user-email"><c:out value="${user.mail}"/></p>
        </div>

        <c:if test="${isProfileOwner}">
        <div class="uk-margin-auto-left uk-margin-top uk-margin-remove-top@m">
            <button class="uk-button primary-color on-primary-color primary-color-hover" uk-toggle="target: #modal-password">
                <i class="fas fa-lock uk-margin-small-right"></i>
                <spring:message code="profile.password.change" />
            </button>
        </div>
        </c:if>
    </div>


    <c:url value="/profile/${user.uId}/password" var="passwordPath" />
    <c:url value="/profile/${user.uId}/details" var="detailsPath" />

    <c:set var="activeMainTab" value="${empty param.activeMainTab ? 'profile' : param.activeMainTab}"/>
    <ul uk-tab class="uk-flex-center" uk-switcher="animation: uk-animation-fade; connect: .switcher-container">
        <li class="${activeMainTab=='profile'?'uk-active':''}"><a><spring:message code="profile.profile"/></a></li>
        <li class="${activeMainTab=='stats'  ?'uk-active':''}"><a><spring:message code="profile.stats"/></a></li>
        <li class="${activeMainTab=='events' ?'uk-active':''}"><a><spring:message code="profile.events"/></a></li>
        <li class="${activeMainTab=='friends'?'uk-active':''}"> <c:if test="${isProfileOwner}"> <a><spring:message code="profile.friends"/></a></c:if></li>
        <li class="${activeMainTab=='ownersGroup'?'uk-active':''}"> <c:if test="${!isProfileOwner}"><a><spring:message code="profile.ownersGroup"/></a></c:if></li>
    </ul>

    <div class="switcher-container uk-switcher">
        <div>
            <div>

                <div class="uk-card uk-card-default uk-card-body">

                    <div class="uk-flex uk-flex-middle uk-margin-small-bottom">
                        <h3 class="uk-card-title uk-margin-remove-bottom" style="margin-right: 12px;">
                            <spring:message code="profile.editProfile" />
                        </h3>
                        <c:if test="${isProfileOwner}">
                        <button id="editProfileBtn"
                                class="uk-button uk-button-default uk-button-small" type="button">
                            <span uk-icon="pencil"></span>
                        </button>
                        </c:if>
                    </div>

                    <form:form action="${detailsPath}" modelAttribute="userDetailsForm"
                               method="post" cssClass="uk-form-stacked" id="profileForm">
                        <div class="uk-margin">
                            <div class="uk-grid-small" uk-grid>
                                <div class="uk-width-1-2@s">
                                    <form:label path="firstName" class="uk-form-label">
                                        <spring:message code="label.firstName" />
                                    </form:label>
                                    <spring:message var="firsN" code="placeholder.firstName" />
                                    <form:input path="firstName"
                                                cssClass="uk-input profile-field" placeholder="${firsN}"
                                                readonly="true" />
                                </div>
                                <div class="uk-form-controls">
                                    <form:errors path="firstName" cssClass="error-message"
                                                 element="div" />
                                </div>

                                <div class="uk-width-1-2@s">
                                    <form:label path="lastName" class="uk-form-label">
                                        <spring:message code="label.lastName" />
                                    </form:label>
                                    <spring:message var="lastN" code="placeholder.lastName" />
                                    <form:input path="lastName"
                                                cssClass="uk-input profile-field" placeholder="${lastN}"
                                                readonly="true" />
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
                                <form:select path="language"
                                             cssClass="uk-form-label profile-field" readonly="true">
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
                        <div class="uk-margin" id="saveChangesContainer" style="display: none;">
                            <input type="submit"
                                   value="<spring:message code='profile.saveChanges'/>"
                                   class="btn-submit" />
                        </div>
                    </form:form>
                </div>
            </div>

        </div>

        <div>
            <div class="uk-card uk-card-default uk-card-body">
                <h3 class="uk-card-title"><spring:message code="profile.your"/> <spring:message code="profile.stats"/></h3>
                <p class="uk-text-muted"></p>

                <div class="uk-grid-small uk-child-width-1-2@s uk-margin-medium-top" uk-grid>
                    <div>
                        <h4 class="uk-text-muted uk-margin-small-bottom"><spring:message code="profile.groups"/></h4>
                        <p class="uk-text-large uk-text-bold"><c:out value="${TotalSessions}"/></p>
                    </div>
                    <div>
                        <h4 class="uk-text-muted uk-margin-small-bottom"><spring:message code="profile.eventsAttended"/></h4>
                        <p class="uk-text-large uk-text-bold"><c:out value="${TotalEvents}"/></p>
                    </div>
                </div>
                <c:choose>
                    <c:when test="${empty FootballEvents && empty TennisEvents}">
                        <div class="uk-text-center uk-margin-large-top">
                            <p class="uk-text-muted"><spring:message code="event.no.stats"/> </p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="uk-margin-large-top">
                            <h3 class="uk-heading-line"><span><spring:message code="profile.sportsStatistics"/></span></h3>
                            <c:if test="${!empty FootballEvents}">
                                <div class="uk-margin-medium-top">
                                    <div class="sport-header">
                                        <h4><spring:message code="session.all.football"/></h4>
                                    </div>

                                    <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-4@s uk-margin-medium-top" uk-grid>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="events.title"/></h5>
                                                <p class="stat-value" id="football-matches"><c:out value="${FootballEvents.totalMatches}"/> </p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="label.goals"/></h5>
                                                <p class="stat-value" id="football-goals"><c:out value="${FootballEvents.goals}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="event.stats.assists"/></h5>
                                                <p class="stat-value" id="football-assists"><c:out value="${FootballEvents.assists}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="profile.eventswonlost"/></h5>
                                                <p class="stat-value" id="football-events-winloss"><c:out value="${FootballEvents.wins}"/>/<c:out value="${FootballEvents.losses}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.winrate"/></h5>
                                                <p class="stat-value" id="football-winrate"><c:out value="${FootballEvents.winRate}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.yellow_card"/></h5>
                                                <p class="stat-value" id="football-yellow-cards"><c:out value="${FootballEvents.yellowCards}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.red_cards"/></h5>
                                                <p class="stat-value" id="football-red-cards"><c:out value="${FootballEvents.redCards}"/></p>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-3@s uk-margin-medium-top" uk-grid>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="event.form.stats.minutesPlayed"/></h5>
                                                <p class="stat-value" id="football-minutes"><c:out value="${FootballEvents.minutesPlayed}"/></p>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:if>
                            <c:if test="${!empty TennisEvents}">
                                <div class="uk-margin-large-top">
                                    <div class="sport-header">
                                        <h4>
                                            <spring:message code="session.all.tennis"/>
                                        </h4>
                                    </div>

                                    <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-4@s uk-margin-medium-top" uk-grid>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="events.title"/></h5>
                                                <p class="stat-value" id="tennis-matches"><c:out value="${TennisEvents.totalMatches}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="profile.gameswonlost"/></h5>
                                                <p class="stat-value" id="tennis-games-winloss"><c:out value="${TennisEvents.gamesWon}"/>/<c:out value="${TennisEvents.gamesLost}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.aces"/></h5>
                                                <p class="stat-value" id="tennis-aces"><c:out value="${TennisEvents.aces}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="profile.eventswonlost"/></h5>
                                                <p class="stat-value" id="tennis-events-winloss"><c:out value="${TennisEvents.wins}"/>/<c:out value="${TennisEvents.losses}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.winrate"/></h5>
                                                <p class="stat-value" id="tennis-winrate"><c:out value="${TennisEvents.winRate}"/>%</p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="profile.setswonlost"/></h5>
                                                <p class="stat-value" id="tennis-sets-winloss"><c:out value="${TennisEvents.setsWon}"/>/<c:out value="${TennisEvents.setsLost}"/></p>
                                            </div>
                                        </div>
                                        <div>
                                            <div class="stat-card">
                                                <h5 class="stat-title"><spring:message code="session.stats.doubleFaults"/></h5>
                                                <p class="stat-value" id="tennis-double-faults"><c:out value="${TennisEvents.doubleFaults}"/></p>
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
                    <spring:message code="profile.your"/>
                    <spring:message code="profile.events"/>
                </h3>
                <p class="uk-text-muted"><spring:message code="profile.upcomingandpast"/></p>

                <c:set var="activeSubTab" value="${empty param.activeSubTab ? 'upcoming' : param.activeSubTab}"/>

                <ul uk-tab class="uk-margin-medium-bottom">
                    <li class="${activeSubTab == 'upcoming' ? 'uk-active' : ''}">
                        <a><spring:message code="profile.upcoming"/></a>
                    </li>
                    <li class="${activeSubTab == 'past'     ? 'uk-active' : ''}">
                        <a><spring:message code="profile.past"/></a>
                    </li>
                    <li class="${activeSubTab == 'uploaded' ? 'uk-active' : ''}">
                        <a><spring:message code="profile.uploaded"/></a>
                    </li>
                </ul>

                <ul class="uk-switcher">
                    <li>
                        <div id="upcoming-events" class="uk-margin-medium-top">
                            <c:if test="${empty upcomingEvents}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="profile.noUpcoming"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty upcomingEvents}">
                                <div class="uk-flex uk-flex-center uk-margin-large-top">
                                    <ul class="uk-pagination">
                                        <li class="${currentPageUpcoming <= 1 ? 'uk-disabled':''}">
                                            <c:url var="prevU" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming-1}"/>
                                                <c:param name="pagePast"     value="${currentPagePast}"/>
                                                <c:param name="pageSize"     value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="upcoming"/>
                                            </c:url>
                                            <a href="${prevU}" uk-pagination-previous></a>
                                        </li>
                                        <li class="${upcomingEvents.size() lt pageSize ? 'uk-disabled':''}">
                                            <c:url var="nextU" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming+1}"/>
                                                <c:param name="pagePast"     value="${currentPagePast}"/>
                                                <c:param name="pageSize"     value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="upcoming"/>
                                            </c:url>
                                            <a href="${nextU}" uk-pagination-next></a>
                                        </li>
                                    </ul>
                                </div>
                            </c:if>
                            <c:forEach items="${upcomingEvents}" var="event">
                                <t:profileEvents event="${event}" type="upcoming"/>
                            </c:forEach>
                        </div>
                    </li>

                    <li>
                        <div id="past-events" class="uk-margin-medium-top">
                            <c:if test="${empty pastEvents && empty uploadedEvents}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="profile.noPast"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty pastEvents}">
                                <div class="uk-flex uk-flex-center uk-margin-large-top">
                                    <ul class="uk-pagination">
                                        <li class="${currentPagePast <= 1 ? 'uk-disabled':''}">
                                            <c:url var="prevP" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast"     value="${currentPagePast-1}"/>
                                                <c:param name="pageSize"     value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="past"/>
                                            </c:url>
                                            <a href="${prevP}" uk-pagination-previous></a>
                                        </li>
                                        <li class="${pastEvents.size() lt pageSize ? 'uk-disabled':''}">
                                            <c:url var="nextP" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast"     value="${currentPagePast+1}"/>
                                                <c:param name="pageSize"     value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="past"/>
                                            </c:url>
                                            <a href="${nextP}" uk-pagination-next></a>
                                        </li>
                                    </ul>
                                </div>
                            </c:if>
                            <c:forEach items="${pastEvents}" var="event">
                                <t:profileEvents event="${event}" type="past"/>
                            </c:forEach>
                        </div>
                    </li>

                    <li>
                        <div id="uploaded-events" class="uk-margin-medium-top">
                            <c:if test="${empty uploadedEvents}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="profile.noUploaded"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty uploadedEvents}">
                                <div class="uk-flex uk-flex-center uk-margin-large-top">
                                    <ul class="uk-pagination">
                                        <li class="${currentPageUploaded <= 1 ? 'uk-disabled':''}">
                                            <c:url var="prevUpl" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming"  value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast"      value="${currentPagePast}"/>
                                                <c:param name="pageUploaded"  value="${currentPageUploaded - 1}"/>
                                                <c:param name="pageSize"      value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="uploaded"/>
                                            </c:url>
                                            <a href="${prevUpl}" uk-pagination-previous></a>
                                        </li>
                                        <li class="${uploadedEvents.size() lt pageSize ? 'uk-disabled':''}">
                                            <c:url var="nextUpl" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming"  value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast"      value="${currentPagePast}"/>
                                                <c:param name="pageUploaded"  value="${currentPageUploaded + 1}"/>
                                                <c:param name="pageSize"      value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="events"/>
                                                <c:param name="activeSubTab"  value="uploaded"/>
                                            </c:url>
                                            <a href="${nextUpl}" uk-pagination-next></a>
                                        </li>
                                    </ul>
                                </div>
                                <c:forEach var="event" items="${uploadedEvents}">
                                    <t:profileEvents event="${event}" type="already_uploaded"/>
                                </c:forEach>
                            </c:if>
                        </div>
                    </li>
                </ul>
            </div>
        </div>

        <c:if test="${isProfileOwner}">
        <!-- Tabs de Friends -->
        <div>
            <c:if test="${not empty friendsFeedback}">
                <div class="uk-alert uk-alert-${friendsFeedback == 'success' ? 'success' : friendsFeedback == 'NotFound' ? 'danger' : 'warning'}" uk-alert>
                    <a class="uk-alert-close" uk-close></a>
                    <p><spring:message code="friends.request.sent.${friendsFeedback}"/></p>
                </div>
            </c:if>
            <div class="uk-card uk-card-default uk-card-body">
                <h3 class="uk-card-title">
                    <spring:message code="profile.your"/>
                    <spring:message code="profile.friends"/>
                </h3>
                <p class="uk-text-muted"><spring:message code="profile.manageFriends"/></p>

                <!-- Formulario para enviar solicitudes -->
                <div class="uk-margin-medium-top">
                    <h4><spring:message code="friends.sendRequest"/></h4>
                    <form action="<c:url value='/profile/friends/send'/>" method="post" class="uk-grid-small" uk-grid>
                        <div class="uk-width-3-4@s">
                            <input type="email" name="friendUserMail" class="uk-input"
                                   placeholder="<spring:message code='placeholder.email'/>" required>
                        </div>
                        <div class="uk-width-1-4@s">
                            <button type="submit" class="uk-button uk-button-primary uk-width-1-1">
                                <spring:message code="friends.send"/>
                            </button>
                        </div>
                    </form>
                    <c:if test="${not empty error}">
                        <div class="uk-alert-danger" uk-alert>
                            <a class="uk-alert-close" uk-close></a>
                            <p>ERROR</p>
                        </div>
                    </c:if>
                </div>

                <c:set var="activeSubTabFriends" value="${empty param.activeSubTabFriends ? 'friends' : param.activeSubTabFriends}"/>

                <!-- Secciones para mostrar amigos, solicitudes, etc. -->
                <ul uk-tab class="uk-margin-medium-top">
                    <li class="${activeSubTabFriends=='friends'?'uk-active':''}">
                        <a><spring:message code="friends.friendsList"/></a>
                    </li>
                    <li class="${activeSubTabFriends=='pending'?'uk-active':''}">
                        <a><spring:message code="friends.pendingRequests"/></a>
                    </li>
                    <li class="${activeSubTabFriends=='sent'?'uk-active':''}">
                        <a><spring:message code="friends.sentRequests"/></a>
                    </li>
                </ul>

                <ul class="uk-switcher uk-margin">
                    <!-- Lista de amigos -->
                    <li>
                        <div id="friends-list" class="uk-margin-medium-top">
                            <c:if test="${empty friendList}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="friends.noFriends"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty friendList}">
                                <c:if test="${not empty friendList}">
                                    <div class="uk-flex uk-flex-center uk-margin-medium-bottom">
                                        <ul class="uk-pagination">
                                            <li class="${currentPageFriends <= 1 ? 'uk-disabled':''}">
                                                <c:url var="prevFriends" value="/profile/${user.uId}">
                                                    <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                    <c:param name="pagePast" value="${currentPagePast}"/>
                                                    <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                    <c:param name="pageFriends" value="${currentPageFriends-1}"/>
                                                    <c:param name="pageSize" value="${pageSize}"/>
                                                    <c:param name="activeMainTab" value="friends"/>
                                                </c:url>
                                                <a href="${prevFriends}"> <span class="uk-margin-xsmall-right" uk-pagination-previous></span> <spring:message code="pagination.prev"/></a>
                                            </li>
                                            <li class="${friendList.size() lt pageSize ? 'uk-disabled':''}">
                                                <c:url var="nextFriends" value="/profile/${user.uId}">
                                                    <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                    <c:param name="pagePast" value="${currentPagePast}"/>
                                                    <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                    <c:param name="pageFriends" value="${currentPageFriends+1}"/>
                                                    <c:param name="pageSize" value="${pageSize}"/>
                                                    <c:param name="activeMainTab" value="friends"/>
                                                </c:url>
                                                <a href="${nextFriends}" uk-pagination-next><spring:message code="pagination.next"/> <span class="uk-margin-xsmall-left"></span></a>
                                            </li>
                                        </ul>
                                    </div>
                                </c:if>
                                <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-3@m uk-child-width-1-4@l" uk-grid>
                                    <c:forEach var="friend" items="${friendList}">
                                        <div>
                                            <div class="uk-card uk-card-default uk-card-hover">
                                                <div class="uk-card-header uk-padding-small">
                                                    <div class="uk-flex uk-flex-middle">
                                                        <div class="uk-margin-right">
                                                            <c:choose>
                                                                <c:when test="${friend.profileImg != null}">
                                                                    <img src="${pageContext.request.contextPath}/images/users/${friend.uId}"
                                                                         class="uk-border-circle" width="60" height="60" alt="Avatar">
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <div class="uk-border-circle uk-background-secondary uk-light uk-flex uk-flex-center uk-flex-middle"
                                                                         style="width: 60px; height: 60px; font-size: 1.2rem;">
                                                                        <c:choose>
                                                                            <c:when test="${empty friend.firstName && empty friend.lastName}">
                                                                                <c:out value="${fn:substring(friend.mail,0,1)}"/>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <c:out value="${fn:substring(friend.firstName,0,1)}${fn:substring(friend.lastName,0,1)}"/>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </div>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                        <div>
                                                            <h4 class="uk-card-title uk-margin-remove-bottom">
                                                                <c:out value="${friend.firstName} ${friend.lastName}" />
                                                            </h4>
                                                            <p class="uk-text-meta uk-margin-remove">
                                                                <c:out value="${friend.mail}" />
                                                            </p>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="uk-card-footer uk-padding-small uk-text-center">
                                                    <div class="uk-inline">
                                                        <button class="uk-button uk-button-default uk-button-small" type="button">
                                                            <spring:message code="friends.options" /> <span uk-icon="icon: triangle-down"></span>
                                                        </button>
                                                        <div uk-dropdown="mode: click; pos: bottom-right">
                                                            <ul class="uk-nav uk-dropdown-nav">
                                                                <li>
                                                                    <a href="${pageContext.request.contextPath}/profile/${friend.uId}">
                                                                        <span uk-icon="icon: user" class="uk-margin-small-right"></span>
                                                                        <spring:message code="friends.viewProfile" />
                                                                    </a>
                                                                </li>
                                                                <li class="uk-nav-divider"></li>
                                                                <li>
                                                                    <a href="#confirm-remove-${friend.uId}" uk-toggle class="uk-text-danger">
                                                                        <span uk-icon="icon: trash" class="uk-margin-small-right"></span>
                                                                        <spring:message code="friends.remove" />
                                                                    </a>
                                                                </li>
                                                            </ul>
                                                        </div>
                                                    </div>

                                                    <!-- Modal de confirmación para eliminar amigo -->
                                                    <div id="confirm-remove-${friend.uId}" uk-modal>
                                                        <div class="uk-modal-dialog uk-modal-body uk-text-center">
                                                            <h4><spring:message code="friends.confirmRemove" /></h4>
                                                            <p><spring:message code="friends.confirmRemoveDesc" /></p>
                                                            <p class="uk-text-center">
                                                                <button class="uk-button uk-button-default uk-modal-close" type="button">
                                                                    <spring:message code="friends.cancel" />
                                                                </button>
                                                            <form action="<c:url value='/profile/friends/remove'/>" method="post" style="display: inline-block;">
                                                                <input type="hidden" name="friendUserId" value="${friend.uId}">
                                                                <button type="submit" class="uk-button uk-button-danger">
                                                                    <spring:message code="friends.remove" />
                                                                </button>
                                                            </form>
                                                            </p>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:if>
                        </div>
                    </li>

                    <!-- Solicitudes pendientes -->
                    <li>
                        <div id="pending-requests" class="uk-margin-medium-top">
                            <c:if test="${empty pendingFriendRequests}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="friends.noPendingRequests"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty pendingFriendRequests}">
                                <!-- Controles de paginación -->
                                <div class="uk-flex uk-flex-center uk-margin-medium-bottom">
                                    <ul class="uk-pagination">
                                        <li class="${currentPagePendingFriends <= 1 ? 'uk-disabled':''}">
                                            <c:url var="prevPendingFriends" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast" value="${currentPagePast}"/>
                                                <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                <c:param name="pageFriends" value="${currentPageFriends}"/>
                                                <c:param name="pagePendingFriends" value="${currentPagePendingFriends-1}"/>
                                                <c:param name="pageSize" value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="friends"/>
                                                <c:param name="activeSubTabFriends" value="pending"/>
                                            </c:url>
                                            <a href="${prevPendingFriends}"> <span class="uk-margin-xsmall-right" uk-pagination-previous></span> <spring:message code="pagination.prev"/></a>
                                        </li>
                                        <li class="${pendingFriendRequests.size() lt pageSize ? 'uk-disabled':''}">
                                            <c:url var="nextPendingFriends" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast" value="${currentPagePast}"/>
                                                <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                <c:param name="pageFriends" value="${currentPageFriends}"/>
                                                <c:param name="pagePendingFriends" value="${currentPagePendingFriends+1}"/>
                                                <c:param name="pageSize" value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="friends"/>
                                                <c:param name="activeSubTabFriends" value="pending"/>
                                            </c:url>
                                            <a href="${nextPendingFriends}" uk-pagination-next><spring:message code="pagination.next"/> <span class="uk-margin-xsmall-left"></span></a>
                                        </li>
                                    </ul>
                                </div>
                                <div class="uk-grid-medium uk-child-width-1-1 uk-child-width-1-2@m uk-child-width-1-3@l" uk-grid>
                                    <c:forEach var="request" items="${pendingFriendRequests}">
                                        <div>
                                            <div class="uk-card uk-card-default uk-card-hover">
                                                <div class="uk-card-body">
                                                    <div class="uk-flex uk-flex-middle">
                                                        <div class="uk-margin-right">
                                                            <c:choose>
                                                                <c:when test="${request.sender.profileImg != null}">
                                                                    <img src="${pageContext.request.contextPath}/images/users/${request.sender.uId}"
                                                                         class="uk-border-circle" width="60" height="60" alt="Avatar">
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <div class="uk-border-circle uk-background-primary uk-light uk-flex uk-flex-center uk-flex-middle"
                                                                         style="width: 60px; height: 60px; font-size: 1.2rem;">
                                                                        <c:choose>
                                                                            <c:when test="${empty request.sender.firstName && empty request.sender.lastName}">
                                                                                <c:out value="${fn:substring(request.sender.mail,0,1)}"/>
                                                                            </c:when>
                                                                            <c:otherwise>
                                                                                <c:out value="${fn:substring(request.sender.firstName,0,1)}${fn:substring(request.sender.lastName,0,1)}"/>
                                                                            </c:otherwise>
                                                                        </c:choose>
                                                                    </div>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </div>
                                                        <div>
                                                            <h4 class="uk-margin-remove">
                                                                <c:out value="${request.sender.firstName} ${request.sender.lastName}" />
                                                            </h4>
                                                            <p class="uk-text-meta uk-margin-remove-top">
                                                                <c:out value="${request.sender.mail}" />
                                                            </p>
                                                        </div>
                                                    </div>
                                                </div>
                                                <div class="uk-card-footer uk-text-center">
                                                    <div class="uk-button-group uk-width-1-1">
                                                        <form action="<c:url value='/profile/friends/accept'/>" method="post" class="uk-width-1-2">
                                                            <input type="hidden" name="friendUserId" value="${request.sender.uId}">
                                                            <button type="submit" class="uk-button uk-button-primary uk-width-1-1">
                                                                <span uk-icon="check"></span>
                                                                <spring:message code="friends.accept"/>
                                                            </button>
                                                        </form>
                                                        <form action="<c:url value='/profile/friends/reject'/>" method="post" class="uk-width-1-2">
                                                            <input type="hidden" name="friendUserId" value="${request.sender.uId}">
                                                            <button type="submit" class="uk-button uk-button-danger uk-width-1-1">
                                                                <span uk-icon="close"></span>
                                                                <spring:message code="friends.reject"/>
                                                            </button>
                                                        </form>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:if>
                        </div>
                    </li>

                    <!-- Solicitudes enviadas -->
                    <li>
                        <div id="sent-requests" class="uk-margin-medium-top">
                            <c:if test="${empty sentRequests}">
                                <div class="uk-alert-primary" uk-alert>
                                    <p class="uk-text-center">
                                        <span uk-icon="icon: info"></span>
                                        <spring:message code="friends.noSentRequests"/>
                                    </p>
                                </div>
                            </c:if>
                            <c:if test="${not empty sentRequests}">
                                <div class="uk-flex uk-flex-center uk-margin-medium-bottom">
                                    <ul class="uk-pagination">
                                        <li class="${currentPageSentFriends <= 1 ? 'uk-disabled':''}">
                                            <c:url var="prevSentFriends" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast" value="${currentPagePast}"/>
                                                <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                <c:param name="pageFriends" value="${currentPageFriends}"/>
                                                <c:param name="pagePendingFriends" value="${currentPagePendingFriends}"/>
                                                <c:param name="pageSentFriends" value="${currentPageSentFriends-1}"/>
                                                <c:param name="pageSize" value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="friends"/>
                                                <c:param name="activeSubTabFriends" value="sent"/>
                                            </c:url>
                                            <a href="${prevSentFriends}"> <span class="uk-margin-xsmall-right" uk-pagination-previous></span> <spring:message code="pagination.prev"/></a>
                                        </li>
                                        <li class="${sentRequests.size() lt pageSize ? 'uk-disabled':''}">
                                            <c:url var="nextSentFriends" value="/profile/${user.uId}">
                                                <c:param name="pageUpcoming" value="${currentPageUpcoming}"/>
                                                <c:param name="pagePast" value="${currentPagePast}"/>
                                                <c:param name="pageUploaded" value="${currentPageUploaded}"/>
                                                <c:param name="pageFriends" value="${currentPageFriends}"/>
                                                <c:param name="pagePendingFriends" value="${currentPagePendingFriends}"/>
                                                <c:param name="pageSentFriends" value="${currentPageSentFriends+1}"/>
                                                <c:param name="pageSize" value="${pageSize}"/>
                                                <c:param name="activeMainTab" value="friends"/>
                                                <c:param name="activeSubTabFriends" value="sent"/>
                                            </c:url>
                                            <a href="${nextSentFriends}" uk-pagination-next> <spring:message code="pagination.next"/> <span class="uk-margin-xsmall-left"></span></a>
                                        </li>
                                    </ul>
                                </div>
                                <div class="uk-grid-small uk-child-width-1-1 uk-child-width-1-2@m uk-child-width-1-3@l" uk-grid>
                                    <c:forEach var="request" items="${sentRequests}">
                                        <div>
                                            <div class="uk-card uk-card-default uk-card-hover uk-card-small">
                                                <div class="uk-card-body uk-flex uk-flex-middle">
                                                    <div class="uk-margin-right">
                                                        <c:choose>
                                                            <c:when test="${request.receiver.profileImg != null}">
                                                                <img src="${pageContext.request.contextPath}/images/users/${request.receiver.uId}"
                                                                     class="uk-border-circle" width="50" height="50" alt="Avatar">
                                                            </c:when>
                                                            <c:otherwise>
                                                                <div class="uk-border-circle uk-background-muted uk-flex uk-flex-center uk-flex-middle"
                                                                     style="width: 50px; height: 50px; font-size: 1rem;">
                                                                    <c:choose>
                                                                        <c:when test="${empty request.receiver.firstName && empty request.receiver.lastName}">
                                                                            <c:out value="${fn:substring(request.receiver.mail,0,1)}"/>
                                                                        </c:when>
                                                                        <c:otherwise>
                                                                            <c:out value="${fn:substring(request.receiver.firstName,0,1)}${fn:substring(request.receiver.lastName,0,1)}"/>
                                                                        </c:otherwise>
                                                                    </c:choose>
                                                                </div>
                                                            </c:otherwise>
                                                        </c:choose>
                                                    </div>
                                                    <div class="uk-flex-1">
                                                        <h4 class="uk-card-title uk-margin-remove-bottom">
                                                            <c:out value="${request.receiver.firstName} ${request.receiver.lastName}" />
                                                        </h4>
                                                        <p class="uk-text-meta uk-margin-remove">
                                                            <c:out value="${request.receiver.mail}" />
                                                        </p>
                                                    </div>
                                                    <div>
                                                        <form action="<c:url value='/profile/friends/cancel'/>" method="post">
                                                            <input type="hidden" name="friendUserId" value="${request.receiver.uId}">
                                                            <button type="submit" class="uk-icon-button uk-button-danger" uk-icon="close"></button>
                                                        </form>
                                                    </div>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:if>
                        </div>
                    </li>

                </ul>
            </div>
        </div>
        </c:if>
        <c:if test="${not isProfileOwner}">
        <!-- Tab de Grupos del Usuario -->
        <div>
            <div class="uk-card uk-card-default uk-card-body">
                <h3 class="uk-card-title">
                    <spring:message code="profile.ownersGroup"/>
                </h3>
                <p class="uk-text-muted">
                    <spring:message code="profile.user.groups"/>
                </p>

                <div class="uk-margin-medium-top">
                    <c:if test="${empty ownerGroups}">
                        <div class="uk-alert-primary" uk-alert>
                            <p class="uk-text-center">
                                <span uk-icon="icon: info"></span>
                                <spring:message code="profile.noGroups"/>
                            </p>
                        </div>
                    </c:if>

                    <c:if test="${not empty ownerGroups}">
                        <div class="uk-grid-small uk-child-width-1-2 uk-child-width-1-3@m uk-child-width-1-4@l" uk-grid>
                            <c:forEach var="session" items="${ownerGroups}">
                                <div>
                                    <c:choose>
                                        <c:when test="${pendingSessionRequests.contains(session.sId)}">
                                            <s:sessionCardPending session="${session}"
                                                                  matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                  sessionFriends="${ownerSessionsWithMyFriends.get(session)}"/>
                                        </c:when>
                                        <c:when test="${userSessions.contains(session.sId)}">
                                            <s:sessionCardPublic session="${session}"
                                                                 userSessions="${userSessions}"
                                                                 matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                 sessionFriends="${ownerSessionsWithMyFriends.get(session)}"/>
                                        </c:when>
                                        <c:when test="${session.isPrivate}">
                                            <s:sessionCardPrivate session="${session}"
                                                                  userSessions="${userSessions}"
                                                                  matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                  sessionFriends="${ownerSessionsWithMyFriends.get(session)}"/>
                                        </c:when>
                                        <c:otherwise>
                                            <s:sessionCardPublic session="${session}"
                                                                 userSessions="${userSessions}"
                                                                 matchesLastMonth="${session.numberOfMatchesPlayedLastMonth}"
                                                                 sessionFriends="${ownerSessionsWithMyFriends.get(session)}"/>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                </div>
            </div>
        </div>
        </c:if>
    </div>
</div>

<div id="modal-password" uk-modal>
    <div class="uk-modal-dialog uk-modal-body">
        <button class="uk-modal-close-default" type="button" uk-close></button>
        <h2 class="uk-modal-title">
            <spring:message code="profile.password.change" />
        </h2>
        <form:form action="${passwordPath}" modelAttribute="passForm" method="post">
            <c:if  test="${not empty passwordFeedback}">
                <div class="global-error uk-alert-danger">
                    <p><spring:message code="PasswordForm.oldPassword.wrongPassword"/></p>
                </div>
            </c:if>
            <form:errors cssClass="global-error uk-alert-danger" element="p" />
            <div class="uk-margin">
                <form:label path="oldPassword" cssClass="password-label">
                    <spring:message code="profile.password.old" />
                </form:label>
                <div class="uk-inline uk-width-1-1">
                    <spring:message var="oldP" code="placeholder.oldPassword" />
                    <form:password path="oldPassword" id="oldPassword" cssClass="uk-input" placeholder="${oldP}" />
                    <a class="uk-form-icon uk-form-icon-flip" href="#" uk-icon="icon: eye"
                       onclick="togglePassword(this,'oldPassword', 'password', 'repeatPassword'); return false;"></a>
                </div>
                <form:errors path="oldPassword" cssClass="uk-text-danger" element="p" />
            </div>
            <div class="uk-margin">
                <form:label path="password" cssClass="password-label">
                    <spring:message code="profile.password.new" />
                </form:label>
                <div class="uk-inline uk-width-1-1">
                    <spring:message var="newPassword" code="placeholder.newPassword" />
                    <form:password path="password" id="password" cssClass="uk-input" placeholder="${newPassword}" />
                </div>
                <form:errors path="password" cssClass="uk-text-danger" element="p" />
            </div>
            <div class="uk-margin">
                <form:label path="repeatPassword" cssClass="password-label">
                    <spring:message code="profile.password.repeat" />
                </form:label>
                <div class="uk-inline uk-width-1-1">
                    <spring:message var="repeatP" code="placeholder.repeatPassword" />
                    <form:password path="repeatPassword" id="repeatPassword" cssClass="uk-input" placeholder="${repeatP}" />
                </div>
                <form:errors path="repeatPassword" cssClass="uk-text-danger" element="p" />
            </div>
            <div class="uk-text-right">
                <button type="submit" class="uk-button primary-color on-primary-color primary-color-hover">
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