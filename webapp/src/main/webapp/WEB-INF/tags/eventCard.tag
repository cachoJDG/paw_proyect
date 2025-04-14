<%@ attribute name="sessionId" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="event-card">
    <div class="event-card-header">
        <h2>Event number <u>${event.ev_id}</u></h2>
        <c:url value='/session/${sessionId}/events/${event.ev_id}' var="joinPath"/>
        <form:form action="${joinPath}" method="post" class="join-form">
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
    <div class="event-details">
        <p><strong>🕒</strong> ${event.scheduled_at}</p>
        <p><strong>📍</strong> ${event.location}</p>
        <p><strong>👥</strong> ${event.max_participants}</p>
        <c:if test="${event.win_team != 0}">
            <p><strong><spring:message code="event.winning.team" />: </strong>${event.win_team}</p>
        </c:if>
    </div>
</div> 