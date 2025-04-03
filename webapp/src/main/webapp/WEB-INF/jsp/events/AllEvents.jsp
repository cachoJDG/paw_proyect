<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<html>
<head>
    <title>Events</title>
    <link rel="stylesheet" href="<c:url value='/css/allEvents.css'/>" />
</head>
<body>
<header>
    <h1>Events for this session</h1>
</header>

<div class="container">
    <button class="create-event-btn" onclick="window.location.href='<c:url value='/session/${sessionId}/events/create' />'">+ Create New Event</button>
    <div class="events-grid">
        <c:forEach var="event" items="${events}">
            <t:eventCard event="${event}" sessionId="${sessionId}" />
        </c:forEach>
    </div>
</div>
</body>
</html>