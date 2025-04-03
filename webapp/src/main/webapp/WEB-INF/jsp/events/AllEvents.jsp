
<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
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
            <div class="event-card">
                <h2>HAY QUE PONERLE NOMBRE</h2>
                <div class="event-details">
                    <p><strong>📍 Location:</strong> ${event.location}</p>
                    <p><strong>👥 Max Players:</strong> ${event.max_participants}</p>
                    <p><strong>🕒 Match hour:</strong> ${event.scheduled_at}</p>
                </div>
                <!-- p class="creator">Created by: <span>{event.creator.mail}</span></p> -->
                <c:url value='/session/${sessionId}/events/join/${event.ev_id}' var="joinPath"/>
                <form:form action="${joinPath}" method="post">
                    <button type="submit" class="join-btn">Join match</button>
                </form:form>
            </div>
        </c:forEach>
</div>
</div>
</body>
</html>
