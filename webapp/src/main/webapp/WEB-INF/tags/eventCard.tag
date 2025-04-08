<%@ attribute name="sessionId" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>

<div class="event-card">
    <h2>Event number <u>${event.ev_id}</u></h2>
    <div class="event-details">
        <p><strong>📍 Location:</strong> ${event.location}</p>
        <p><strong>👥 Max Players:</strong> ${event.max_participants}</p>
        <p><strong>
            <img src="<c:url value='/images/clock.png'/>" alt="Clock" style="width:16px;height:16px;">
            Match hour:</strong> ${event.scheduled_at}
        </p>
        <p><strong>Winning Team: </strong>
            <c:choose>
                <c:when test="${event.win_team == 0}">
                    Match not finished
                </c:when>
                <c:otherwise>
                    ${event.win_team}
                </c:otherwise>
            </c:choose>
        </p>
    </div>
    <c:url value='/session/${sessionId}/events/join/${event.ev_id}' var="joinPath"/>
    <form:form action="${joinPath}" method="post">
        <button type="submit" class="join-btn">
            <c:choose>
                <c:when test="${event.win_team == 0}">
                    Join match
                </c:when>
                <c:otherwise>
                    See Statistics
                </c:otherwise>
            </c:choose>
        </button>
    </form:form>
</div> 