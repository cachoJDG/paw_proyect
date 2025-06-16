<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="event" type="ar.edu.itba.paw.models.event.Events" %>
<%@ attribute name="type" type="java.lang.String" %>


<div class="event-card-header">
    <h5 class="event-card-title">
        ${event.scheduledDateFormatted}
        <small>${event.scheduledTimeFormatted}</small>
    </h5>
    <div>
        <c:if test="${event.session.sport eq 'FOOTBALL'}">
            <span class="badge badge-secondary"><spring:message code="profile.football"/></span>
        </c:if>
        <c:if test="${event.session.sport eq 'TENNIS'}">
            <span class="badge badge-secondary"><spring:message code="profile.tennis"/></span>
        </c:if>
    </div>
</div>
<div class="event-card-body">
    <div class="event-card-info">
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="event.time"/></div>
            <div class="event-info-value">
                ${event.scheduledTimeFormatted}
            </div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="session.filters.location"/></div>
            <div class="event-info-value"><c:out value="${event.location}"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="session.details.participants"/></div>
            <div class="event-info-value"><c:out value="${event.participantsCount}/${event.maxParticipants}"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="event.winning.team"/></div>
            <c:choose>
                <c:when test="${event.winTeam eq 0}">
                    <c:choose>
                        <c:when test="${type eq 'already_uploaded'}">
                            <div class="event-info-value"><spring:message code="event.form.stats.team.option.0"/></div>
                        </c:when>
                        <c:otherwise>
                            <div class="event-info-value"><spring:message code="event.no.winner"/></div>
                        </c:otherwise>
                    </c:choose>
                </c:when>
                <c:otherwise>
                    <c:if test="${event.winTeam eq 1}">
                        <div class="event-info-value"><spring:message code="label.team1"/></div>
                    </c:if>
                    <c:if test="${event.winTeam eq 2}">
                        <div class="event-info-value"><spring:message code="label.team2"/></div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>