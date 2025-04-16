<%@ attribute name="modalTarget" required="true" %>
<%@ attribute name="teamWithStats" type="java.util.List" required="true" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ tag language="java" pageEncoding="UTF-8" %>



<c:forEach var="entry" items="${teamWithStats}">
    <div class="uk-flex uk-flex-between uk-padding-small">
        <div class="uk-margin-auto-vertical">
        <span uk-icon="icon: user; ratio: 1"></span>
        <c:out value="${entry.user.mail}" />
        </div>
        <button class="uk-button uk-button-primary uk-button-default primary-color on-primary-color"
                uk-toggle="target: ${modalTarget}"
                data-user-id="${entry.user.u_id}"
                data-user-name="${entry.user.mail}"
                data-goals="${entry.event.goals}"
                data-assists="${entry.event.assists}"
                data-minutes="${entry.event.minutes_played}"
                data-team="${entry.event.team}"
                data-cards="${entry.event.card_status}"
                data-alreadyAdded="${entry.alreadyAdded}"
                onclick="prepareModal(this)">
                <%--    <c:out value="${entry.user.mail}" />--%>
            <c:choose>
                <c:when test="${entry.alreadyAdded}">
                    <spring:message code="event.form.stats.modify" />
                </c:when>
                <c:otherwise>
                    <spring:message code="event.form.stats.add" />
                </c:otherwise>
            </c:choose>
        </button>

    </div>
</c:forEach>
