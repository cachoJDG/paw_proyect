<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags/statsSport" %>

<html>

<head>
    <title>
        <spring:message code="events.title"/>
    </title>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>

    <link rel="stylesheet" href="<c:url value='/css/Events/allEvents.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Events/events.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Events/groupComponent.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/global.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>"/>

    <!-- UIkit CSS -->
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="background-color">
<l:header user="${loggedUser}"/>


<div class="container events-page">
    <div class="back-button-container">
        <a href="${pageContext.request.contextPath}/session/"
           class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
        <h1 class="session-title uk-margin-auto">
            <c:out value="${s_name}"/>
        </h1>
    </div>
    <ul uk-tab>
        <li class="uk-active"><a href="#"><spring:message code="session.details.match"/></a></li>
        <li><a href="#"><spring:message code="session.details.details"/></a></li>
        <li><a href="#"><spring:message code="session.details.stats"/></a></li>
    </ul>

    <!-- Tab Content Switcher -->
    <ul class="uk-switcher">

        <!-- Tab Matches Content -->



        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
                    <c:if test="${isCreator}">
                        <a href="<c:url value='/session/${sessionId}/events/create'/>"
                           class="uk-button uk-button-primary join-btn create-match-btn">
                            <spring:message code="event.create"/>
                        </a>
                    </c:if>
                    <c:if test="${not empty error}">
                        <div id="error-alert" class="uk-alert uk-alert-danger" uk-alert>
                            <p><spring:message code="${error}"/></p>
                        </div>
                    </c:if>

                    <div>
                        <div class="events-content">
                            <div class="events-grid">
                                <c:if test="${empty events}">
                                    <div class="uk-alert-primary uk-width-1-1 uk-margin-medium-top uk-margin-medium-bottom" uk-alert>
                                        <p class="uk-text-center">
                                            <span uk-icon="icon: info"></span>
                                            <spring:message code="events.noEvents"/>
                                        </p>
                                    </div>
                                </c:if>
                                <c:forEach var="event" items="${events}">
                                    <t:eventCard event="${event}" sessionId="${sessionId}" canJoin="${isUserInSession}" isAlreadyJoined="${events_joined_by_user.get(event.ev_id)}"
                                    isCreator="${isCreator}" sport="${s_sport}" duplicateEventForm="${duplicateEventForm}" />
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}" isSessionFull="${isSessionFull}" sport="${s_sport}" isCreator="${isCreator}"/>
                </div>
            </div>


        </li>

        <!-- Tab Details Content -->

        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
<%--                    --%>

                    <div>
                        <div class="details-tab-group-info">
                            <c:out value="${s_description}"/> <br/>
                            <c:set var="safeLocation"><c:out value="${s_location}"/></c:set>
                            <c:set var="safeDateCreated"><c:out value="${s_date_created}"/></c:set>
                            <spring:message code="session.details.location" arguments="${safeLocation}"/><br/>
                            <spring:message code="session.details.date" arguments="${safeDateCreated}"/><br/>
                            <span class="uk-badge players-badge primary-color"><c:out value ="${s_players}/${s_maxPlayers}"/> <span uk-icon="icon: users; ratio: 1"></span></span>
                        </div>

                        <h1><spring:message code="session.details.members"/></h1>

                        <div>
                            <c:forEach var="user" items="${playersList}">
                                <div class="uk-margin-bottom uk-flex-row uk-flex-between">
<%--                                    <t:userCard user="${user}" sessionId="${sessionId}"/>--%>
                                    <img src="<c:url value='/images/users/${user.u_id}'/>"
                                         alt="Fallback image"
                                         style="width: 55px; height: 55px; border-radius: 50%; object-fit: cover; margin-right: 10px"
                                         onerror="this.src='${pageContext.request.contextPath}/images/logo.png'"/>
                                    <c:out value="${user.mail}"/>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}" isSessionFull="${isSessionFull}" sport="${s_sport}" isCreator="${isCreator}"/>
                </div>
            </div>
        </li>

        <!-- Tab Stats Content -->

        <li>
            <div class="uk-overflow-auto">
                <h2 class="stats-title"><spring:message code="session.stats.title"/></h2>
                <c:choose>
                    <c:when test="${s_sport == 'FOOTBALL'}">
                        <s:futbolStatsTable statsList="${s_userWithStats}"/>
                    </c:when>
                    <c:otherwise>
                        <s:tennisStatsTable statsList="${s_userWithStats}"/>
                    </c:otherwise>
                </c:choose>
            </div>
        </li>
    </ul>
</div>

</body>

</html>

<script>
    // Función para cerrar automáticamente la alerta después de unos segundos
    document.addEventListener('DOMContentLoaded', function() {
        const alertElement = document.getElementById('error-alert');
        if (alertElement) {
            setTimeout(function() {
                UIkit.alert(alertElement).close();
            }, 2000); // La alerta se cerrará después de 3 segundos (3000ms)
        }
    });
</script>
<script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>