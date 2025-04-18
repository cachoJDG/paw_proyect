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

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/allEvents.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/events.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/buttons.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/groupComponent.css"/>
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
                                      isUserInSession="${isUserInSession}"/>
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
                                      isUserInSession="${isUserInSession}"/>
                </div>
            </div>

        </li>

        <!-- Tab Stats Content -->
        <li>
            <!-- Empty stats tab -->
        </li>
    </ul>
</div>

</body>

</html>

<script>
    const sessionId = "${sessionId}";
</script>
<script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>