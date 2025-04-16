<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ tag description="Player update stat form" pageEncoding="UTF-8" %>


<%@ attribute name="modelAttribute" required="true" %>
<%@ attribute name="eventId" %>
<%@ attribute name="sessionId" %>
<%@ attribute name="goals" %>
<%@ attribute name="assists" %>
<%@ attribute name="minutes" %>
<%@ attribute name="team"%>
<%@ attribute name="cards" %>
<%@ attribute name="userId"%>

<c:url value="/session/${sessionId}/events/${eventId}/submitStats" var="postPath" />
<!-- Single player-stats-form, JS will populate fields based on selected user -->
<form:form modelAttribute="${modelAttribute}" action="${postPath}" method="post" class="player-stats-form" data-event="${event}">
    <div class="player-stats-card">
<%--        <h3>Select player:--%>
<%--            <form:select path="userId">--%>
<%--                <c:forEach var="entry" items="${peopleWithStats}">--%>
<%--                    <form:option value="${entry.user.u_id}">${entry.user.mail}</form:option>--%>
<%--                </c:forEach>--%>
<%--            </form:select>--%>
<%--        </h3>--%>
        <form:hidden path="userId" value="${userId}" />
        <div class="stats-row">
            <div class="stats-field">
                <form:label path="goals">
                    <spring:message code="label.goals"/>
                </form:label>
                <form:input type="number" id="goals" path="goals" min="0" max="15" value="${empty goals? 0 : goals}"/>
            </div>
            <div class="stats-field">
                <label for="assists"><spring:message code="event.form.stats.assists"/></label>
                <form:input type="number" id="assists" path="assists" min="0" max="15" value="${empty assists? 0:assists}"/>
            </div>
        </div>
        <div class="stats-row">
            <div class="stats-field">
                <label for="team"><spring:message code="event.form.stats.team"/></label>
                <form:select id="team" path="team" value="${team}">
                    <form:option value="1"><spring:message code="event.form.stats.team.option.1"/></form:option>
                    <form:option value="2"><spring:message code="event.form.stats.team.option.2"/></form:option>
                </form:select>
            </div>
            <div class="stats-field">
                <label for="card"><spring:message code="event.form.stats.cards"/></label>
                <form:select id="card" path="card_status" value="${empty cards? 'none' : cards}">
                    <form:option value="none"><spring:message code="event.form.stats.cards.options.none"/></form:option>
                    <form:option value="yellow"><spring:message code="event.form.stats.cards.options.yellow"/></form:option>
                    <form:option value="red"><spring:message code="event.form.stats.cards.options.red"/></form:option>
                </form:select>
            </div>
        </div>
        <div class="stats-row">
            <div class="stats-field">
                <label for="minutes"><spring:message code="event.form.stats.minutesPlayed"/></label>
                <form:input type="number" id="minutes" path="minutes_played" min="0" max="90" value="${empty minutes? 0:minutes}" />
            </div>
        </div>
        <button type="submit" class="details-stats"><spring:message code="event.form.stats.saveStats"/></button>
    </div>
</form:form>