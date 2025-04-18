<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title><spring:message code="event.details.title" /> – ${eventDetails?.name}</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/event-details.css?v=1"/>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
</head>

<body class="event-body">

<!-- Back link -->
<div class="nav-bar">
    <c:url var="backUrl"
           value="/session/${sessionId}/events/"/>
    <a href="${backUrl}" class="back-link">&larr; <spring:message code="event.back"/></a>
</div>

<!-- Header -->
<header class="event-header">
    <h1 class="event-title">${eventDetails?.name}</h1>
    <p class="event-meta">
        <strong><spring:message code="event.date" />:</strong>
        <fmt:formatDate value="${eventDetails?.scheduledAt}"
                        pattern="dd/MM/yyyy HH:mm" />
        &nbsp;&nbsp;|&nbsp;&nbsp;
        <strong><spring:message code="event.location" />:</strong>
        <c:out value="${eventDetails?.location}" />
    </p>
</header>

<!-- Two‑column layout -->
<section class="teams-wrapper">
    <!-- Team 1 -->
    <article class="team-card team-a">
        <h2><spring:message code="event.team1" /></h2>
        <ul class="player-list">
            <c:forEach var="p" items="${team1}">
                <li><c:out value="${p.user.mail}" /></li>
            </c:forEach>
        </ul>
    </article>

    <!-- Team 2 -->
    <article class="team-card team-b">
        <h2><spring:message code="event.team2" /></h2>
        <ul class="player-list">
            <c:forEach var="p" items="${team2}">
                <li><c:out value="${p.user.mail}" /></li>
            </c:forEach>
        </ul>
    </article>
</section>

<!-- Unassigned (optional) -->
<c:if test="${not empty unasigned}">
    <section class="unassigned-card">
        <h3><spring:message code="event.unassigned" /></h3>
        <ul class="player-list">
            <c:forEach var="p" items="${unasigned}">
                <li><c:out value="${p.user.mail}" /></li>
            </c:forEach>
        </ul>
    </section>
</c:if>

</body>
</html>
