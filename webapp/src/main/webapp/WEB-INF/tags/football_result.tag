<%@ attribute name="event" %>
<%@ attribute name="name" %>
<%@ attribute name="sessionId" %>
<%@ attribute name="goals" %>
<%@ attribute name="assists" %>
<%@ attribute name="minutes" %>
<%@ attribute name="team"%>
<%@ attribute name="cards" %>
<%@ attribute name="userId"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ tag language="java" pageEncoding="UTF-8" %>


<div class="player-stats-card">
    <h3><spring:message code="stats.football.title"> ${name}</h3>
    <c:url value="/session/${sessionId}/events/${event}/submitStats" var="postPath" />
    <form:form modelAttribute="fStats" action="${postPath}" method="post" class="player-stats-form" data-player="${name}" data-event="${event}">
        <form:hidden path="userId" value="${userId}" />
        <div class="stats-row">
            <div class="stats-field">
                <form:label path="goals">
                    <spring:message code="label.goals"/>
                </form:label>
                <form:input type="number" id="goals-${name}" path="goals" min="0" value="${goals}"/>
            </div>

            <div class="stats-field">
                <label for="assists-${name}"><spring:message code="event.form.stats.assists"/></label>
                <form:input type="number" id="assists-${name}" path="assists" min="0" value="${assists}"/>
            </div>
        </div>

        <div class="stats-row">
            <div class="stats-field">
                <label for="team-${name}"><spring:message code="event.form.stats.team"/></label>
                <form:select id="team-${name}" path="team" value="${team}">
                    <form:option value="1"><spring:message code="event.form.stats.team.option.1"/> </form:option>
                    <form:option value="2"><spring:message code="event.form.stats.team.option.2"/> </form:option>
                </form:select>
            </div>

            <div class="stats-field">
                <label for="card-${name}">Card Status</label>
                <form:select id="card-${name}" path="card_status" value="${cards}">
                    <form:option value="none"><spring:message code="event.form.stats.cards.options.none"/></form:option>
                    <form:option value="yellow"><spring:message code="session.stats.yellow_card"/></form:option>
                    <form:option value="red"><spring:message code="session.stats.red_card"/></form:option>
                </form:select>
            </div>
        </div>

        <div class="stats-row">
            <div class="stats-field">
                <label for="minutes-${name}"><spring:message code="event.form.stats.minutesPlayed"/></label>
                <form:input type="number" id="minutes-${name}" path="minutes_played" min="0" max="90" value="${minutes}"/>
            </div>
        </div>

        <button type="submit" class="save-stats-btn"><spring:message code="event.form.stats.saveStats"/></button>
    </form:form>
</div>

<style>
    .player-stats-card {
        border: 1px solid #ddd;
        border-radius: 8px;
        padding: 15px;
        margin: 10px 0;
        background-color: #f9f9f9;
        box-shadow: 0 2px 4px rgba(0,0,0,0.1);
    }

    .player-stats-form {
        display: flex;
        flex-direction: column;
        gap: 12px;
    }

    .stats-row {
        display: flex;
        gap: 15px;
    }

    .stats-field {
        flex: 1;
        display: flex;
        flex-direction: column;
    }

    .stats-field label {
        margin-bottom: 5px;
        font-weight: bold;
    }

    .stats-field input,
    .stats-field select {
        padding: 8px;
        border: 1px solid #ccc;
        border-radius: 4px;
    }

    .save-stats-btn {
        background-color: #4caf50;
        color: white;
        border: none;
        border-radius: 4px;
        padding: 10px 15px;
        cursor: pointer;
        margin-top: 10px;
        font-weight: bold;
    }

    .save-stats-btn:hover {
        background-color: #45a049;
    }
</style>