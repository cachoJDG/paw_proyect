<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

<html>

<head>
    <title>
        <spring:message code="events.title"/>
    </title>

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/allEvents.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/events.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/buttons.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/groupComponent.css"/>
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
    </div>
    <ul uk-tab>
        <li class="uk-active"><a href="#">Matches</a></li>
        <li><a href="#">Details</a></li>
        <li><a href="#">Stats</a></li>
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

                    <div>
                        <div class="events-content">
                            <div class="events-grid">
                                <c:forEach var="event" items="${events}">
                                    <t:eventCard event="${event}" sessionId="${sessionId}"/>
                                </c:forEach>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}" isSessionFull="${isSessionFull}"/>
                </div>
            </div>


        </li>

        <!-- Tab Details Content -->
        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
                    <c:if test="${isCreator}">
                        <a href="<c:url value='/session/${sessionId}/events/create'/>"
                           class="uk-button uk-button-primary join-btn create-match-btn">
                            <spring:message code="event.create"/>
                        </a>
                    </c:if>

                    <div>
                        <div>
                            <c:out value="${s_description}"/> <br/>
                            <spring:message code="session.details.location" arguments="${s_location}"/><br/>
                            <spring:message code="session.details.date" arguments="${s_date_created}"/><br/>
                            <spring:message code="session.details.players_joined" arguments="${s_players}, ${s_maxPlayers}"/><br/>
                        </div>
                        <h1><spring:message code="session.details.members"/></h1>
                        <div>
                            <c:forEach var="user" items="${playersList}">
                                <div class="uk-margin-bottom uk-flex-row uk-flex-between">
<%--                                    <t:userCard user="${user}" sessionId="${sessionId}"/>--%>
                                    <img src="<spring:url value='${pageContext.request.contextPath}/images/users/${user.u_id}'/>"
                                         alt="Fallback image"
                                         width="100" height="100"
                                         onerror="this.onerror=null; this.src='<spring:url value='${pageContext.request.contextPath}/images/logo.png' />';"/>
                                    <c:out value="${user.mail}"/>
                                </div>
                            </c:forEach>
                        </div>
                    </div>
                </div>
                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}" isSessionFull="${isSessionFull}"/>
                </div>
            </div>

        </li>


        <!-- TODO PROPER FORMAT AND DISPLAY -->

        <!-- Tab Stats Content -->
        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div>
                    <div>
                        <div>
                            <div class="container">
                                <h2 class="stats-title">Stats for Session ID: ${sessionId}</h2>

                                <c:choose>
                                    <c:when test="${not empty t_stats}">

                                    </c:when>
                                    <c:when test="${not empty s_stats}">
                                        <div class="stats-table-wrapper">
                                            <table class="stats-table">
                                                <thead>
                                                <tr>
                                                    <th>Player</th>
                                                    <th>Goals</th>
                                                    <th>Assists</th>
                                                    <th>Yellow Cards</th>
                                                    <th>Red Cards</th>
                                                    <th>Wins</th>
                                                    <th>Defeats</th>
                                                    <th>WinRate (%)</th>
                                                    <th>Participations</th>
                                                </tr>
                                                </thead>
                                                <tbody>
                                                <c:forEach var="stat" items="${s_stats}">
                                                    <tr>
                                                        <td>${stat.u_id}</td>
                                                        <td>${stat.goals}</td>
                                                        <td>${stat.assists}</td>
                                                        <td>${stat.yellow_cards}</td>
                                                        <td>${stat.red_cards}</td>
                                                        <td>${stat.wins}</td>
                                                        <td>${stat.defeats}</td>
                                                        <td>${stat.winrate}</td>
                                                        <td>${stat.participations}</td>
                                                    </tr>
                                                </c:forEach>
                                                </tbody>
                                            </table>
                                        </div>
                                    </c:when>
                                    <c:otherwise>
                                        <p>No stats found for this session.</p>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </div>
                <!-- Fixed group component -->
                <div class="group-component-container">
                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                      isUserInSession="${isUserInSession}" isSessionFull="${isSessionFull}"/>
                </div>
            </div>
        </li>
    </ul>
</div>

</body>

</html>

<script>
    const sessionId = "${sessionId}";
</script>
<script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>