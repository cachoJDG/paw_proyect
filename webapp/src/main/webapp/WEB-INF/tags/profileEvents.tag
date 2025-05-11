<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ attribute name="event" type="ar.edu.itba.paw.models.event.Events" %>
<%@ attribute name="type" type="java.lang.String" %>

<div class="event-card-header">
    <h5 class="event-card-title"><fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
        <fmt:formatDate value="${parsedDate}" type="date" dateStyle="long"/></h5>
</div>
<div class="event-card-body">
    <div class="event-card-info">
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="event.time"/></div>
            <div class="event-info-value"> <fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
                <fmt:formatDate value="${parsedDate}" type="time" dateStyle="long"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="session.filters.location"/></div>
            <div class="event-info-value"><c:out value="${event.location}"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="session.details.participants"/></div>
            <div class="event-info-value"><c:out value="${event.participants}/${event.max_participants}"/></div>
        </div>
        <div class="event-info-item">
            <div class="event-info-label"><spring:message code="event.winning.team"/></div>
            <c:choose>
                <c:when test="${event.win_team eq 0}">
                    <div class="event-info-value"><spring:message code="event.no.winner"/></div>
                </c:when>
                <c:otherwise>
                    <c:if test="${event.win_team eq 1}">
                    <div class="event-info-value"><spring:message code="label.team1"/></div>
                    </c:if>
                    <c:if test="${event.win_team eq 2}">
                        <div class="event-info-value"><spring:message code="label.team2"/></div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</div>
<div class="event-card-footer">
    <div class="event-status">
        <span class="status-indicator status-${type}"></span>
        <span>
            <c:if test="${type eq 'upcoming'}">
                <spring:message code="profile.up"/>
            </c:if>
            <c:if test="${type eq 'past'}">
                <spring:message code="profile.completed"/>
            </c:if>
        </span>
    </div>
    <c:choose>
        <c:when test="${type eq 'already_uploaded'}">
        <a href="${pageContext.request.contextPath}/session/${event.s_id}/events/${event.ev_id}/details"
           class="event-action"><span class="event-winner"><spring:message code="event.see.details"/></span>
        </a>
        </c:when>
        <c:otherwise>
            <a href="${pageContext.request.contextPath}/session/${event.s_id}/events/${event.ev_id}/viewTeams" class="event-action" data-event-id="${event.ev_id}"><spring:message code="event.view.teams"/> <i class="fas fa-chevron-right"></i></a>

        </c:otherwise>
    </c:choose>
</div>