<%@ attribute name="sessionId" %>
<%@ attribute name="canJoin" type="java.lang.Boolean" %>
<%@ attribute name="isCreator" type="java.lang.Boolean" %>
<%@ attribute name="sport" type="ar.edu.itba.paw.models.Sports" %>
<%@ attribute name="isAlreadyJoined" type="java.lang.Boolean" %>
<%@attribute name="eventCreateForm" type="ar.edu.itba.paw.webapp.form.EventsCreateForm" %>

<%@ taglib prefix="components" tagdir="/WEB-INF/tags/Utils" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.Events" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<div class="event-card">
    <div>
        <c:if test="${isCreator}">
            <!-- Three-dot menu in top right corner -->
            <a href="">
                <span uk-icon="icon: more-vertical; ratio: 0.8"></span></a>

            <div uk-dropdown="mode: click;
                        offset: 0;
                        boundary: !.event-card;
                        pos: top-right;
                        animation: uk-animation-slide-bottom-small">
                <ul class="uk-nav uk-dropdown-nav">
                    <li>
                        <a href="<c:url value='/session/${sessionId}/events/${event.ev_id}/edit'/>">
                            <span uk-icon="icon: pencil; ratio: 0.8"></span>
                            <spring:message code="event.edit"/>
                        </a>
                    </li>
                    <li class="uk-nav-divider"></li>
                    <li>
                        <a href="#cancel-modal-${event.ev_id}" uk-toggle>
                            <span uk-icon="icon: trash; ratio: 0.8"></span>
                            <spring:message code="event.cancel"/>
                        </a>
                    </li>
                    <li class="uk-nav-divider"></li>
                    <li>
                        <a href="<c:url value='/session/${sessionId}/events/${event.ev_id}/details'/>">
                            <span uk-icon="icon: copy; ratio: 0.8"></span>
                            <spring:message code="event.duplicate"/>
                        </a>
                    </li>
                </ul>
            </div>

        </c:if>
    </div>
    <div class="event-card-header">
        <h2>
            <fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
            <fmt:formatDate value="${parsedDate}" type="date" dateStyle="long"/></h2>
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
                    <c:choose>
                        <c:when test="${isCreator}">
                            <c:url var="uploadUrl"
                                   value="/session/${sessionId}/events/${event.ev_id}/submitStats"/>
                            <a href="${uploadUrl}" class="join-btn">
                                <spring:message code="event.upload.stats"/>
                            </a>
                        </c:when>
                        <c:otherwise>
                        <button type="submit" class="uk-button disabled-button" disabled>
                            <spring:message code="event.no.stats"/>
                        </button>
                        </c:otherwise>
                    </c:choose>


                </c:when>

                <c:otherwise>

                        <c:choose>
                            <c:when test="${isCreator}">
                                <a href="<c:url value="/session/${sessionId}/events/${event.ev_id}/assignTeams"/>" class="join-btn join-match-btn">
                                    <spring:message code="event.assign.teams"/>
                                </a>
                            </c:when>
                            <c:otherwise>
                                <c:choose>
                                    <c:when test="${isAlreadyJoined}">
                                        <button type="submit" class="uk-button already-joined-btn" disabled>
                                            <spring:message code="event.already.joined"/>
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <c:choose>
                                            <c:when test="${canJoin}">
                                                <c:choose>
                                                    <c:when test="${event.participants < event.max_participants}">
                                                        <c:url var="joinUrl"
                                                               value="/session/${sessionId}/events/${event.ev_id}/join"/>
                                                        <form:form action="${joinUrl}" method="post" class="join-form">
                                                            <label>
                                                                <input type="hidden" name="sport" value="${sport}"/>
                                                            </label>
                                                            <button type="submit" class="join-btn join-match-btn">
                                                                <spring:message code="event.join.match"/>
                                                            </button>
                                                        </form:form>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <button type="submit" class="uk-button disabled-button"
                                                                disabled>
                                                            <spring:message code="event.join.match.isFull"/>
                                                        </button>
                                                    </c:otherwise>
                                                </c:choose>
                                            </c:when>
                                            <c:otherwise>
                                                <button type="submit" class="uk-button disabled-button" disabled>
                                                    <spring:message code="event.join.match"/>
                                                </button>
                                            </c:otherwise>
                                        </c:choose>
                                    </c:otherwise>
                                </c:choose>
                            </c:otherwise>
                        </c:choose>
<%--                    </form:form>--%>
                </c:otherwise>

            </c:choose>


        </div>
    </div>

    <div class="event-details">
        <p><strong>🕒</strong>
            <fmt:parseDate value="${event.scheduled_at}" pattern="yyyy-MM-dd HH:mm:ss" var="parsedDate" type="both"/>
            <fmt:formatDate value="${parsedDate}" type="time" timeStyle="short"/>
        </p>
        <p><strong>📍</strong> <c:out value="${event.location}"/></p>
        <p><strong>👥</strong> <c:out value="${event.participants}"/>/<c:out value="${event.max_participants}"/></p>
        <c:if test="${event.win_team != 0}">
            <p class="on-background"><strong class="on-background"><spring:message
                    code="event.winning.team"/>: </strong><c:out value="${event.win_team}"/></p>
        </c:if>
    </div>

    <%-- Uso del tag de modal reutilizable --%>
    <components:confirmationModal
            id="cancel-modal-${event.ev_id}"
            titleKey="event.cancel.confirm.title"
            messageKey="event.cancel.confirm.message"
            confirmKey="event.cancel.confirm.accept"
            cancelKey="event.cancel.confirm.cancel"
            confirmUrl="/session/${sessionId}/events/${event.ev_id}/cancel"/>

</div>



