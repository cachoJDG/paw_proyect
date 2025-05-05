<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ attribute name="event" type="ar.edu.itba.paw.models.Events" %>
<%@ attribute name="type" type="java.lang.String" %>

<div class="event-card-header">
    <h5 class="event-card-title">${event.scheduled_at}</h5>
</div>
<div class="event-card-body">
    <div class="event-card-info">
        <div class="event-info-item">
            <div class="event-info-label">Date & Time</div>
            <div class="event-info-value"> <fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
                <fmt:formatDate value="${parsedDate}" type="date" dateStyle="long"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label">Location</div>
            <div class="event-info-value">${event.location}</div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label">Participants</div>
            <div class="event-info-value">${event.participants}/${event.max_participants}</div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label">Winner</div>
            <div class="event-info-value">${event.win_team}</div>
        </div>
    </div>
</div>
<div class="event-card-footer">
    <div class="event-status">
        <span class="status-indicator status-${type}"></span>
        <span>${type eq 'upcoming' ? 'Upcoming' : 'Completed'}</span>
    </div>
    <c:choose>
        <c:when test="${type eq 'upcoming'}">
            <a href="#" class="event-action" data-event-id="${event.ev_id}">View Details <i class="fas fa-chevron-right"></i></a>
        </c:when>
        <c:otherwise>
            <span class="event-winner">SEE DETAILS</span>
        </c:otherwise>
    </c:choose>
</div>