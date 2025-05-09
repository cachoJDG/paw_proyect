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
                    <li>
                        <a href="#duplicate-modal-${event.ev_id}" uk-toggle>
                            <span uk-icon="icon: copy; ratio: 0.8"></span>
                            <spring:message code="event.duplicate"/>
                        </a>
                    </li>
                    <c:if test="${event.finished == false}">
                    <li class="uk-nav-divider"></li>
                    <li>
                        <a href="#finishEvent-modal-${event.ev_id}"  uk-toggle>
                            <span uk-icon="icon: check; ratio: 0.8" ></span>
                            <spring:message code="event.finish.confirm.accept"/>
                        </a>
                    </li>
                    </c:if>
                    <li class="uk-nav-divider"></li>
                    <li>
                        <a href="#cancel-modal-${event.ev_id}"  uk-toggle>
                            <span uk-icon="icon: trash; ratio: 0.8"></span>
                            <spring:message code="event.cancel"/>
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

                <c:when test="${event.alreadyUploaded == true}">
                    <c:url var="detailsUrl"
                           value="/session/${sessionId}/events/${event.ev_id}/details"/>
                    <a href="${detailsUrl}" class="join-btn">
                        <spring:message code="event.see.details"/>
                    </a>
                </c:when>

                <c:when test="${event.alreadyUploaded == false and event.finished == true}">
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
                <c:when test="${event.invalid == true}">
                    <c:choose>
                        <c:when test="${isCreator}">
                            <a href="<c:url value="/session/${sessionId}/events/${event.ev_id}/assignTeams"/>" class="join-btn join-match-btn">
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
                                        <a href="<c:url value="/session/${sessionId}/events/${event.ev_id}/viewTeams"/>" class="uk-button view-teams-btn text-primary-color">
                                            <spring:message code="event.view.teams"/>
                                        </a>
                                    </div>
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
                                        <div class="uk-width-1-1">
                                            <button type="submit" class="uk-button already-joined-btn" disabled>
                                                <spring:message code="event.already.joined"/>
                                            </button>
                                            <a href="<c:url value="/session/${sessionId}/events/${event.ev_id}/viewTeams"/>" class="uk-button view-teams-btn text-primary-color">
                                                <spring:message code="event.view.teams"/>
                                            </a>
                                        </div>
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
        <c:choose>
            <c:when test="${event.finished == true and event.alreadyUploaded == true}">
                <c:choose>
                    <c:when test="${event.win_team > 0}">
                        <p class="on-background"><strong class="on-background"><spring:message
                                code="event.winning.team"/>: </strong><c:out value="${event.win_team}"/></p>
                    </c:when>
                    <c:when test="${event.win_team == 0}">
                        <p class="on-background"><strong class="on-background"><spring:message
                                code="event.form.stats.team.option.0"/> </strong></p>
                    </c:when>
                </c:choose>
            </c:when>
            <c:when test="${event.invalid == true}">
                <div uk-alert class="uk-alert-danger uk-margin" uk-alert>
                    <!-- Close button -->
                    <a class="uk-alert-close" uk-close></a>
                    <!-- Warning icon and bold title -->
                    <span uk-icon="icon: warning; ratio: 1.0" class="uk-margin-small-right"></span>
                    <strong><spring:message code="event.invalid"/></strong>
                    <!-- Description -->
                    <p class="uk-margin-small-top">
                        <spring:message code="event.invalid.description"/>
                    </p>
                </div>
            </c:when>

            <c:otherwise>

            </c:otherwise>
        </c:choose>

    </div>

    <%-- CANCELAR EVENTO --%>
    <components:confirmationModal
            id="cancel-modal-${event.ev_id}"
            titleKey="event.cancel.confirm.title"
            messageKey="event.cancel.confirm.message"
            confirmKey="event.cancel.confirm.accept"
            cancelKey="event.cancel.confirm.cancel"
            method="DELETE"
            confirmUrl="/session/${sessionId}/events/${event.ev_id}/cancel"/>

    <%-- FINALIZAR EVENTO --%>
    <components:confirmationModal
            id="finishEvent-modal-${event.ev_id}"
            titleKey="event.finish.confirm.title"
            messageKey="event.finish.confirm.message"
            confirmKey="event.finish.confirm.accept"
            cancelKey="event.finish.confirm.cancel"
            method="POST"
            confirmUrl="/session/${sessionId}/events/${event.ev_id}/finish"/>



    <div id="duplicate-modal-${event.ev_id}" uk-modal>
        <div class="uk-modal-dialog uk-modal-body uk-border-rounded">
            <h2 class="uk-modal-title text-primary-color"><spring:message code="event.duplicate.title"/></h2>
            <p><spring:message code="event.duplicate.specify.date"/></p>
            <c:url value="/session/${sessionId}/events/${event.ev_id}/duplicate" var="postPath"/>
            <form:form modelAttribute="duplicateEventForm" method="post" action="${postPath}">


                <!-- Date and Time -->
                <div class="uk-margin">
                    <form:label path="scheduledAt" cssClass="uk-form-label">
                        <spring:message code="event.create.form.date" />
                    </form:label>
                    <div class="uk-form-controls">
                        <div class="uk-inline uk-width-1-1">
                            <form:input type="datetime-local" path="scheduledAt" step="600" cssClass="uk-input" />
                        </div>
                        <form:errors path="scheduledAt" cssClass="uk-text-danger uk-text-small" element="p" />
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
                <input type="hidden" name="page" value="${currentPage}" />
                <input type="hidden" name="pageSize" value="${pageSize}" />
            </form:form>
        </div>
    </div>

</div>

<script>


    document.addEventListener('DOMContentLoaded', function() {
        // Attach to all duplicate modals
        document.querySelectorAll('[id^="duplicate-modal-"]').forEach(function(modal) {
            const dateInput = modal.querySelector('input[name="scheduledAt"]');
        dateInput.addEventListener('change', () => {
            const date = new Date(dateInput.value);

            if (!isNaN(date.getTime())) {
                let minutes = date.getMinutes();
                let remainder = minutes % 10;

                if (remainder !== 0) {
                    if (remainder < 5) {
                        minutes -= remainder;
                    } else {
                        minutes += (10 - remainder);
                    }

                    date.setMinutes(minutes);
                    date.setSeconds(0);
                    date.setMilliseconds(0);

                    const offsetMinutes = date.getTimezoneOffset();
                    date.setMinutes(date.getMinutes() - offsetMinutes);
                    dateInput.value = date.toISOString().slice(0, 16);
                }
            }
        });
    });
    });
</script>


