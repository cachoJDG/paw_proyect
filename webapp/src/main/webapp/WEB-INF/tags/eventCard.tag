<%@ attribute name="sessionId" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<div class="event-card">
    <div class="event-card">
        <div class="event-card-header">
            <h2>Event number <u><c:out value="${event.ev_id}"/></u></h2>
            <div class="event-card-actions">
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

                <!-- Opciones del creador -->
                <c:if test="${isCreator}">
                    <div class="dropdown">
                        <details class="dropdown-details">
                            <summary class="dropdown-toggle">⋮</summary>
                            <div class="dropdown-menu">
                                <button class="dropdown-item">
                                    <spring:message code="event.cancel" />
                                </button>
                            </div>
                        </details>
                    </div>
                </c:if>
            </div>
        </div>

        <div class="event-details">
            <p><strong>🕒</strong> <c:out value="${event.scheduled_at}"/></p>
            <p><strong>📍</strong> <c:out value="${event.location}"/></p>
            <p><strong>👥</strong> <c:out value="${event.max_participants}"/></p>

            <p><strong><spring:message code="event.winning.team" />: </strong>
                <c:choose>
                    <c:when test="${event.win_team == 0}">
                        Match not finished
                    </c:when>
                    <c:otherwise>
                        <c:out value="${event.win_team}" />
                    </c:otherwise>
                </c:choose>
            </p>
        </div>
    </div>

</div> 