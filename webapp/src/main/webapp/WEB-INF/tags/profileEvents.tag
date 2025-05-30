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
                    <div class="event-info-value"><spring:message code="event.no.winner"/></div>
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
<div class="event-card-body">
    <div class="event-card-info">

        <div class="event-info-item">
            <div class="event-info-label">
                <spring:message code="session.filters.location"/>
            </div>
            <div class="event-info-value">
                <c:out value="${event.location}"/>
            </div>
        </div>

<%-- Todo @juanba ver como imprimir esto no me da la cabeza--%>
<%--        <div class="event-info-item">--%>
<%--            <div class="event-info-label">--%>
<%--                <spring:message code="session.details.participants"/>--%>
<%--            </div>--%>
<%--            <div class="event-info-value">--%>
<%--                ${event.participantsCount}/${event.maxParticipants}--%>
<%--            </div>--%>
<%--        </div>--%>

        <div class="event-info-item">
            <div class="event-info-label">
                <spring:message code="event.winning.team"/>
            </div>
            <div class="event-info-value">
                <c:choose>
                    <c:when test="${event.winTeam == 0}">
                        <spring:message code="event.no.winner"/>
                    </c:when>
                    <c:when test="${event.winTeam == 1}">
                        <spring:message code="label.team1"/>
                    </c:when>
                    <c:when test="${event.winTeam == 2}">
                        <spring:message code="label.team2"/>
                    </c:when>
                </c:choose>
            </div>
        </div>

    </div>
</div>