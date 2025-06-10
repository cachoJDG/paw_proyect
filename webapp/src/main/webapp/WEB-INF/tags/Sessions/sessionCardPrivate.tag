<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ attribute name="session" required="true" type="ar.edu.itba.paw.models.session.SessionDetails"%>
<%@ attribute name="userSessions" required="true" type="java.util.List"%>
<%@ attribute name="matchesLastMonth" required="false" type="java.util.Map" %>
<%@ taglib prefix="u" tagdir="/WEB-INF/tags/Utils" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />

<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/tags.css">

<a href="#private-session-modal-${session.session.sId}" class="session-card clickeable-card" id="session-card-${session.session.sId}" uk-toggle>
<%--     onclick="window.location.href='${pageContext.request.contextPath}/session/${session.session.s_id}/events/'">--%>
    <div class="uk-card-media-top">
        <img src="<c:url value='/images/session/${session.session.sId}'/>"
             alt="Session image"
             width="600" height="300"
             onerror="this.onerror=null;this.src='${ctx}/images/logo.png';"/>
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
            <span class="uk-badge"><c:out value ="${session.session.currentPlayers}/${session.session.maxPlayers}"/> <span uk-icon="icon: users; ratio: 0.7"></span></span>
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
            <c:if test="${not empty matchesLastMonth and matchesLastMonth[session.session.sId] ne null}">
                <p class="uk-margin-small-bottom uk-flex uk-flex-middle">
                    <span uk-icon="icon: calendar; ratio: 0.9" class="uk-margin-small-right location-icon"></span>
                    <span class="location-text">
                        <spring:message code="session.last.month" arguments="${matchesLastMonth[session.session.sId]}" />
                    </span>
                </p>
            </c:if>
        </div>
    </div>

    <div class="session-card-footer">
        <c:choose>
            <c:when test="${userSessions.contains(session.session.sId)}">
                <div class="joined-indicator">
                    <span uk-icon="icon: check; ratio: 0.8"></span>
                    <strong><spring:message code="session.all.alreadyjoined" /></strong>
                </div>
            </c:when>
            <c:otherwise>
                <c:choose>
                    <c:when test="${pendingRequests.contains(session.session.sId)}">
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
        id="private-session-modal-${session.session.sId}"
        titleKey="session.private.title"
        messageKey="session.private.message"
        confirmKey="session.private.confirm"
        cancelKey="session.private.cancel"
        confirmUrl="${ctx}/session/${session.session.sId}/request/join"
        method="POST" />

