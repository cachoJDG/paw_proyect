<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="session" required="true" type="ar.edu.itba.paw.models.SessionDetails"%>
<%@ attribute name="userSessions" required="true" type="java.util.List"%>
<%@ taglib prefix="u" tagdir="/WEB-INF/tags/Utils" %>

<a href="#private-session-modal-${session.session.s_id}" class="session-card clickeable-card" id="session-card-${session.session.s_id}" uk-toggle>
<%--     onclick="window.location.href='${pageContext.request.contextPath}/session/${session.session.s_id}/events/'">--%>
    <div class="uk-card-media-top">
        <img src="<c:url value='/images/session/${session.session.s_id}'/>"
             alt="Fallback image"
             width="600" height="300"
             onerror="this.src='${pageContext.request.contextPath}/images/logo.png'"/>
    </div>
    <br>


    <div class="uk-card-header uk-padding-small">
        <div class="uk-flex uk-flex-between uk-flex-middle">
            <h3 class="uk-card-title uk-margin-remove text-primary-color">
                <c:out value="${session.session.groupName}"/>
                <c:if test="${session.session.isPrivate}">
                    <span uk-icon="icon: lock; ratio: 0.7" class="uk-margin-small-left" uk-tooltip="<spring:message code="session.card.private"/>"></span>
                </c:if>
                <spring:message code="session.create.form.sport.${fn:toLowerCase(session.session.sport)}" />
            </h3>
            <span class="uk-badge"><c:out value ="${session.session.current_players}/${session.session.max_players}"/> <span uk-icon="icon: users; ratio: 0.7"></span></span>
        </div>
    </div>

    <div class="uk-card-body uk-padding-small">
        <div class="session-info">
            <p class="uk-margin-small-bottom location-text">
                <strong><c:out value ="${fn:length(session.session.description) > 60 ? fn:substring(session.session.description, 0, 60).concat('...') : session.session.description}"/></strong>
            </p>

            <p class="uk-margin-small-bottom uk-flex uk-flex-middle">
                <span uk-icon="icon: location; ratio: 0.9" class="uk-margin-small-right location-icon"></span>
                <span class="location-text" uk-tooltip="${session.session.location}">
                    <c:out value="${fn:length(session.session.location) > 30 ? fn:substring(session.session.location, 0, 30).concat('...') : session.session.location}"/>
                </span>
            </p>
        </div>
    </div>

    <div class="session-card-footer">
        <c:choose>
            <c:when test="${userSessions.contains(session.session.s_id)}">
                <div class="joined-indicator">
                    <span uk-icon="icon: check; ratio: 0.8"></span>
                    <strong><spring:message code="session.all.alreadyjoined" /></strong>
                </div>
            </c:when>
            <c:otherwise>
                <c:choose>
                    <c:when test="${pendingRequests.contains(session.session.s_id)}">
                        <div class="details-indicator">
                            <strong class="text-primary-color ">
                                <spring:message code="session.all.requestpending" /> <span uk-icon="icon: check; ratio: 0.8"></span>
                            </strong>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="details-indicator">
                            <strong class="text-primary-color ">
                                <spring:message code="session.all.details" /> <span uk-icon="icon: arrow-right"></span>
                            </strong>
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </div>

</a>

<u:confirmationModal
        id="private-session-modal-${session.session.s_id}"
        titleKey="session.private.title"
        messageKey="session.private.message"
        confirmKey="session.private.confirm"
        cancelKey="session.private.cancel"
        confirmUrl="${pageContext.request.contextPath}/session/${session.session.s_id}/request/join"
        method="POST" />

<style>
    .clickeable-card{
        color: grey;
    }

    .clickeable-card:hover{
        color:grey;
        text-decoration: none;
    }
</style>


<script>
    document.addEventListener('DOMContentLoaded', function() {
        // Use querySelector with a more specific selector instead of getElementById
        const card = document.querySelector('a#session-card-${session.session.s_id}[href="#private-session-modal-${session.session.s_id}"]');

        // Only proceed if we found the card element
        if (card) {
            const isPrivate = ${session.session.isPrivate};
            const isJoined = ${userSessions.contains(session.session.s_id)};
            const isPending = ${pendingRequests.contains(session.session.s_id)};

            if (isJoined) {
                card.setAttribute('href', "${pageContext.request.contextPath}/session/${session.session.s_id}/events/");
                card.removeAttribute('uk-toggle');
            }
            else if (!isPrivate) {
                card.setAttribute('href', "${pageContext.request.contextPath}/session/${session.session.s_id}/events/");
                card.removeAttribute('uk-toggle');
            }
            else if (isPending) {
                card.removeAttribute('href');
                card.removeAttribute('uk-toggle');
            }
            // else: keep the modal toggle behavior for private sessions
        }
    });
</script>