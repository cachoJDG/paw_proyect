<%@ attribute name="sessionId" %>
<%@ attribute name="canJoin" type="java.lang.Boolean" %>
<%@ attribute name="isCreator" type="java.lang.Boolean" %>
<%@ attribute name="sport" type="ar.edu.itba.paw.models.Sports" %>
<%@ attribute name="isAlreadyJoined" type="java.lang.Boolean" %>
<%@ attribute name="duplicateEventForm" type="ar.edu.itba.paw.webapp.form.DuplicateEventForm" %>


<%@ taglib prefix="components" tagdir="/WEB-INF/tags/Utils" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ attribute name="event" required="true" type="ar.edu.itba.paw.models.event.Events" %>
<%@ attribute name="score" type="ar.edu.itba.paw.models.event.EventScore" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<link rel="stylesheet" href="<c:url value='/css/Events/allEvents.css' />" />

<div class="event-card">
    <div class="event-card-header">
        <h2>
            <fmt:parseDate value="${event.scheduledAt}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDate" type="both"/>
            <fmt:formatDate value="${parsedDate}" type="date" dateStyle="long"/></h2>
        <div class="event-card-actions">
            <c:choose>
                <c:when test="${event.alreadyUploaded == true}">
                    <c:url var="detailsUrl"
                           value="/session/${sessionId}/events/${event.evId}/details"/>
                    <a href="${detailsUrl}" class="join-btn">
                        <spring:message code="event.see.details"/>
                    </a>
                </c:when>

                <c:when test="${event.alreadyUploaded == false and event.finished == true}">
                    <c:choose>
                        <c:when test="${isCreator}">
                            <c:url var="uploadUrl"
                                   value="/session/${sessionId}/events/${event.evId}/submitStats"/>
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
                <c:when test="${event.invalid == true}">
                    <c:choose>
                        <c:when test="${isCreator}">
                            <a href="<c:url value="/session/${sessionId}/events/${event.evId}/assignTeams"/>"
                               class="join-btn join-match-btn">
                                <spring:message code="event.assign.teams"/>
                            </a>
                        </c:when>
                        <c:otherwise>
                            <c:choose>
                                <c:when test="${isAlreadyJoined}">
                                    <div class="uk-width-1-1">
                                        <button type="submit" class="uk-button already-joined-btn" disabled>
                                            <spring:message code="event.already.joined"/>
                                        </button>
                                        <a href="<c:url value="/session/${sessionId}/events/${event.evId}/viewTeams"/>"
                                           class="uk-button view-teams-btn text-primary-color">
                                            <spring:message code="event.view.teams"/>
                                        </a>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <c:choose>
                                        <c:when test="${canJoin}">
                                            <c:choose>
                                                <c:when test="${event.participantsCount < event.maxParticipants}">
                                                    <c:url var="joinUrl"
                                                           value="/session/${sessionId}/events/${event.evId}/join"/>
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
                </c:when>

                <c:otherwise>
                    <c:choose>
                        <c:when test="${isCreator}">
                            <div class="uk-flex uk-flex-middle">
                                <a href="<c:url value="/session/${sessionId}/events/${event.evId}/assignTeams"/>"
                                   class="join-btn join-match-btn uk-margin-small-right">
                                    <spring:message code="event.assign.teams"/>
                                </a>
                                <c:if test="${event.finished == false}">
                                    <a href="#finishEvent-modal-${event.evId}" uk-toggle class="finish-match-btn join-match-btn">
                                        <spring:message code="event.finish.confirm.accept"/>
                                    </a>
                                </c:if>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <c:choose>
                                <c:when test="${isAlreadyJoined}">
                                    <div class="uk-width-1-1">
                                        <button type="submit" class="uk-button already-joined-btn" disabled>
                                            <spring:message code="event.already.joined"/>
                                        </button>
                                        <a href="<c:url value="/session/${sessionId}/events/${event.evId}/viewTeams"/>"
                                           class="uk-button view-teams-btn text-primary-color">
                                            <spring:message code="event.view.teams"/>
                                        </a>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <c:choose>
                                        <c:when test="${canJoin}">
                                            <c:choose>
                                                <c:when test="${event.participantsCount < event.maxParticipants}">
                                                    <c:url var="joinUrl"
                                                           value="/session/${sessionId}/events/${event.evId}/join"/>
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
                </c:otherwise>
            </c:choose>
        </div>
    </div>

    <div class="event-details">
        <p><strong>🕒</strong>
            <fmt:parseDate value="${event.scheduledAt}" pattern="yyyy-MM-dd'T'HH:mm" var="parsedDate" type="both"/>
            <fmt:formatDate value="${parsedDate}" type="time" timeStyle="short"/>
        </p>
        <p><strong>📍</strong> <c:out value="${event.location}"/></p>
        <p><strong>👥</strong> <c:out value="${event.participantsCount}"/>/<c:out value="${event.maxParticipants}"/></p>
        <c:choose>
            <c:when test="${event.finished == true and event.alreadyUploaded == true}">
                <c:choose>
                    <c:when test="${event.winTeam == 1}">
                        <p class="on-background"><strong class="on-background"><spring:message
                                code="event.winning.team"/>: </strong><spring:message code="event.form.stats.team.option.1"/></p>
                    </c:when>
                    <c:when test="${event.winTeam == 2}">
                        <p class="on-background"><strong class="on-background"><spring:message
                                code="event.winning.team"/>: </strong><spring:message code="event.form.stats.team.option.2"/></p>
                    </c:when>
                    <c:when test="${event.winTeam == 0}">
                        <p class="on-background"><strong class="on-background"><spring:message
                                code="event.form.stats.team.option.0"/> </strong></p>
                    </c:when>
                </c:choose>
                <div class="event-score-block">
                    <strong><spring:message code="event.score"/></strong>
                    <c:choose>
                        <c:when test="${sport == 'FOOTBALL'}">
                            <p class="event-score">
                                <span class="">
                                  ${score.scoreTeam1} - ${score.scoreTeam2}
                                </span>
                            </p>
                        </c:when>
                        <c:when test="${sport == 'TENNIS'}">
                            <p class="event-score">
                                <span class="">
                                  <c:if test="${score.set1Team1 > 0 || score.set1Team2 > 0}">
                                      ${score.set1Team1}-${score.set1Team2}
                                  </c:if>
                                  <c:if test="${score.set2Team1 > 0 || score.set2Team2 > 0}">, ${score.set2Team1}-${score.set2Team2}</c:if>
                                  <c:if test="${score.set3Team1 > 0 || score.set3Team2 > 0}">, ${score.set3Team1}-${score.set3Team2}</c:if>
                                  <c:if test="${score.set4Team1 > 0 || score.set4Team2 > 0}">, ${score.set4Team1}-${score.set4Team2}</c:if>
                                  <c:if test="${score.set5Team1 > 0 || score.set5Team2 > 0}">, ${score.set5Team1}-${score.set5Team2}</c:if>
                                </span>
                            </p>
                        </c:when>
                    </c:choose>
                </div>
            </c:when>
            <c:when test="${event.invalid == true && isCreator}">
                <div uk-alert class="uk-alert-warning uk-margin" uk-alert>
                    <a class="uk-alert-close" uk-close></a>
                    <span uk-icon="icon: warning; ratio: 1.0" class="uk-margin-small-right"></span>
                    <strong><spring:message code="event.invalid"/></strong>
                    <p class="uk-margin-small-top">
                        <spring:message code="event.invalid.description"/>
                    </p>
                </div>
            </c:when>

            <c:otherwise>

            </c:otherwise>
        </c:choose>

    </div>

    <%-- CANCELAR PARTIDO --%>
    <components:confirmationModal
            id="cancel-modal-${event.evId}"
            titleKey="event.cancel.confirm.title"
            messageKey="event.cancel.confirm.message"
            confirmKey="event.cancel.confirm.accept"
            cancelKey="event.cancel.confirm.cancel"
            method="DELETE"
            confirmUrl="${pageContext.request.contextPath}/session/${sessionId}/events/${event.evId}/cancel"/>

    <%-- FINALIZAR PARTIDO --%>
    <components:confirmationModal
            id="finishEvent-modal-${event.evId}"
            titleKey="event.finish.confirm.title"
            messageKey="event.finish.confirm.message"
            confirmKey="event.finish.confirm.accept"
            cancelKey="event.finish.confirm.cancel"
            method="POST"
            confirmUrl="${pageContext.request.contextPath}/session/${sessionId}/events/${event.evId}/finish"/>


    <div id="duplicate-modal-${event.evId}" uk-modal>
        <div class="uk-modal-dialog uk-modal-body uk-border-rounded">
            <h2 class="uk-modal-title text-primary-color"><spring:message code="event.duplicate.title"/></h2>
            <p><spring:message code="event.duplicate.specify.date"/></p>
            <c:url value="/session/${sessionId}/events/${event.evId}/duplicate" var="postPath"/>
            <form:form modelAttribute="duplicateEventForm" method="post" action="${postPath}">


                <!-- Date and Time -->
                <div class="uk-margin">
                    <form:label path="scheduledAt" cssClass="uk-form-label">
                        <spring:message code="event.create.form.date"/>
                    </form:label>
                    <div class="uk-form-controls">
                        <div class="uk-inline uk-width-1-1">
                            <form:input type="datetime-local" path="scheduledAt" step="600" cssClass="uk-input"/>
                        </div>
                        <form:errors path="scheduledAt" cssClass="uk-text-danger uk-text-small" element="p"/>
                    </div>
                </div>

                <div class="uk-text-right">
                    <button class="uk-button uk-button-default uk-modal-close" type="button">
                        <spring:message code="event.duplicate.cancel"/>
                    </button>
                    <button type="submit"
                            class="uk-button primary-color on-primary-color primary-color-hover">
                        <spring:message code="event.duplicate.submit"/>
                    </button>
                </div>
                <input type="hidden" name="page" value="${currentPage}"/>
                <input type="hidden" name="pageSize" value="${pageSize}"/>
            </form:form>
        </div>
    </div>

    <c:if test="${isCreator}">
        <div class="uk-position-top-right uk-margin-small-top uk-margin-small-right">
            <a href="">
                <span uk-icon="icon: more-vertical; ratio: 0.8"></span>
            </a>

            <div uk-dropdown="mode: click;
                        offset: 0;
                        boundary: !.event-card;
                        pos: top-right;
                        animation: uk-animation-slide-bottom-small">
                <ul class="uk-nav uk-dropdown-nav">
                    <li>
                        <a href="<c:url value='/session/${sessionId}/events/${event.evId}/edit'/>">
                            <span uk-icon="icon: pencil; ratio: 0.8"></span>
                            <spring:message code="event.edit"/>
                        </a>
                    </li>
                    <li>
                        <a href="#duplicate-modal-${event.evId}" uk-toggle>
                            <span uk-icon="icon: copy; ratio: 0.8"></span>
                            <spring:message code="event.duplicate"/>
                        </a>
                    </li>
                    <li class="uk-nav-divider"></li>
                    <li>
                        <a href="#cancel-modal-${event.evId}" uk-toggle>
                            <span uk-icon="icon: trash; ratio: 0.8"></span>
                            <c:choose>
                                <c:when test="${event.finished == false}">
                                    <spring:message code="event.cancel"/>
                                </c:when>
                                <c:otherwise>
                                    <spring:message code="group.delete.delete"/>
                                </c:otherwise>
                            </c:choose>
                        </a>
                    </li>
                </ul>
            </div>
        </div>
    </c:if>

</div>

