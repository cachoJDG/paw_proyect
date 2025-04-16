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
    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="background-color">
<l:header user="${loggedUser}" />

<div class="container events-page">
    <div class="back-button-container">
        <a href="${pageContext.request.contextPath}/session/" class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
        <h1 class="uk-heading-medium uk-text-center text-primary-color">
            <spring:message code="events.title" />
        </h1>
    </div>
    <div class="events-content">
        <div class="events-grid">
            <c:forEach var="event" items="${events}">
                <t:eventCard event="${event}" sessionId="${sessionId}"/>
            </c:forEach>
        </div>

                                <div class="group-sidebar">
                                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                        isUserInSession="${isUserInSession}" s_location="${s_location}"
                                                      s_maxPlayers="${s_maxPlayers}" s_dateCreated="${s_date_created}" maxInSession="${maxPlayersInSession}"/>
                                </div>
                            </div>
                        </div>

<!-- Botón circular para crear evento (solo visible para el creador de la sesión) -->
<c:if test="${isCreator}">
  <a href="<c:url value='/session/${sessionId}/events/create'/>" class="floating-button">
      <span uk-icon="icon: plus; ratio: 1.5"></span>
  </a>
</c:if>
<script>
    const sessionId = "${sessionId}";
</script>
<script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>

</body>

</html>