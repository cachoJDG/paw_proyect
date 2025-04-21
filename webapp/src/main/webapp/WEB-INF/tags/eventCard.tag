<%@ attribute name="sessionId" %>
<%@ attribute name="canJoin" type="java.lang.Boolean" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="event-card">
    <div class="event-card-header">
        <h2>Event #<u>${event.ev_id}</u></h2>
        <div class="event-card-actions">
            <c:choose>

                <c:when test="${event.win_team != 0}">
                    <c:url var="detailsUrl"
                           value="/session/${sessionId}/events/${event.ev_id}/details"/>
                    <a href="${detailsUrl}" class="join-btn">
                        <spring:message code="event.see.details"/>
                    </a>
                </c:when>

                <c:when test="${event.win_team == 0 and event.scheduled_at lt currentTimeStr}">
                    <c:url var="uploadUrl"
                           value="/session/${sessionId}/events/${event.ev_id}"/>
                    <a href="${uploadUrl}" class="join-btn">
                        <spring:message code="event.upload.stats"/>
                    </a>
                </c:when>

                <c:otherwise>
                    <c:url var="joinUrl"
                           value="/session/${sessionId}/events/${event.ev_id}/assignTeams"/>
                    <form:form action="${joinUrl}" method="get" class="join-form">
                        <c:choose>
                            <c:when test="${canJoin == true}">
                                <button type="submit" class="join-btn join-match-btn">
                                    <spring:message code="event.join.match"/>
                                </button>
                            </c:when>
                            <c:otherwise>
                                <button type="submit" class="uk-button disabled-button" disabled>
                                    <spring:message code="event.join.match"/>
                                </button>
                            </c:otherwise>
                        </c:choose>
                    </form:form>
                </c:otherwise>

            </c:choose>

            <c:if test="${isCreator}">
                <div class="dropdown">
                    <details class="dropdown-details">
                        <summary class="dropdown-toggle">⋮</summary>
                        <div class="dropdown-menu">
                            <button class="dropdown-item">
                                <spring:message code="event.cancel"/>
                            </button>
                        </div>
                    </details>
                </div>
            </c:if>

        </div>
    </div>

    <div class="event-details">
        <p><strong>🕒</strong> <c:out value ="${event.scheduled_at}"/></p>
        <p><strong>📍</strong> <c:out value ="${event.location}"/></p>
        <p><strong>👥</strong> <c:out value = "${event.max_participants}"/></p>
        <c:if test="${event.win_team != 0}">

            <p class="on-background"><strong class="on-background"><spring:message code="event.winning.team" />: </strong><c:out value ="${event.win_team}"/></p>
        </c:if>
    </div>
</div>



