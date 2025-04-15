<%@ attribute name="sessionId" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>

<div class="event-card">
    <h2>Event number <u><c:out value="${event.ev_id}"/></u></h2>
    <div class="event-details">
        <p><strong>📍</strong> <c:out value="${event.location}"/></p>
        <p><strong>👥</strong> <c:out value="${event.max_participants}"/></p>
        <p><strong>🕒</strong> <c:out value="${event.scheduled_at}"/></p>
    </div>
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
    <c:url value='/session/${sessionId}/events/${event.ev_id}' var="joinPath"/>
    <form:form action="${joinPath}" method="post">
        <button type="submit" class="join-btn">
            <c:choose>
                <c:when test="${event.win_team == 0}">
                    Join match
                </c:when>
                <c:otherwise>
                    See Details
                </c:otherwise>
            </c:choose>
        </button>
    </form:form>
</div> 