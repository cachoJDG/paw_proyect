<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title>Team Assignment</title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />

    <link rel="stylesheet" href="<c:url value='/css/teams.css?v=2' />" />

    <!-- UIkit CSS -->
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

</head>

<body>

<div style="height: 50px;"></div>

<div class="uk-container uk-margin-small-top uk-text-left">
    <a href="<c:url value='/session/${sessionId}/events/' />" class="uk-button uk-button-default uk-button-small">
        <spring:message code="event.details.back"/>
    </a>
</div>

<div class="container">
    <div class="team-columns">
        <!-- Team A -->
        <div class="team team-a">
            <h2>Team 1</h2>
            <div id="team1" class="team-box">
                <c:if test="${not empty team1}">
                    <c:forEach var="user" items="${team1}">
                        <div class="participant" data-id="${user.u_id}">
                            <span><c:out value="${user.mail}" /></span>
                            <div class="actions">
                                <!-- Button to move to Team B or Unassigned -->
                                <button onclick="moveTo('team2', this)">2</button>
                                <button onclick="moveTo('unassigned', this)">↩</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
            </div>
        </div>

        <!-- Unassigned -->
        <div class="team unassigned">
            <h2>Unassigned</h2>
            <div id="unassigned" class="team-box">
                <c:if test="${not empty unasigned}">
                    <c:forEach var="user" items="${unasigned}">
                        <div class="participant" data-id="${user.u_id}">
                            <span><c:out value="${user.mail}" /></span>
                            <div class="actions">
                                <!-- Button to move to Team 1 or Team 2 -->
                                <button onclick="moveTo('team1', this)">1</button>
                                <button onclick="moveTo('team2', this)">2</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
            </div>
        </div>

        <!-- Team B -->
        <div class="team team-b">
            <h2>Team 2</h2>
            <div id="team2" class="team-box">
                <c:if test="${not empty team2}">
                    <c:forEach var="user" items="${team2}">
                        <div class="participant" data-id="${user.u_id}">
                            <span><c:out value="${user.mail}" /></span>
                            <div class="actions">
                                <!-- Button to move to Team A or Unassigned -->
                                <button onclick="moveTo('team1', this)">1</button>
                                <button onclick="moveTo('unassigned', this)">↩</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
            </div>
        </div>
    </div>
    <!-- Save Form -->
    <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath" />
    <form:form id="saveForm" method="post" action="${savePath}">
        <input type="hidden" name="eventId" value="${event}" />
        <button type="button" onclick="saveTeams()" class="details-btn">✅ OK - Save Changes</button>
    </form:form>
</div>
<button class="uk-button uk-button-default" uk-toggle="target: #modify-player-stats-modal">
    <spring:message code="session.all.createSession" />
</button>


<%--MODIFY PLAYER STATS MODAL--%>
<div id="modify-player-stats-modal" class="uk-modal" uk-modal>
    <div class="uk-modal-dialog uk-modal-body">

                <button class="uk-modal-close-default" type="button" uk-close></button>
                <h2 class="uk-modal-title">
                    <spring:message code="session.create.title" />
                </h2>
                <!-- Aquí tu formulario (tag file) -->
<%--                <t:createSessionForm modelAttribute="sessionCreateForm" />--%>



    <c:url value="/session/${sessionId}/events/${event}/submitStats" var="postPath" />
    <!-- Single player-stats-form, JS will populate fields based on selected user -->
    <form:form modelAttribute="fStats" action="${postPath}" method="post" class="player-stats-form" data-event="${event}">
        <div class="player-stats-card">
            <h3>Select player:
                <form:select path="userId">
                    <c:forEach var="entry" items="${peopleWithStats}">
                        <form:option value="${entry.user.u_id}">${entry.user.mail}</form:option>
                    </c:forEach>
                </form:select>
            </h3>
            <div class="stats-row">
                <div class="stats-field">
                    <form:label path="goals">
                        <spring:message code="label.goals"/>
                    </form:label>
                    <form:input type="number" id="goals" path="goals" min="0" max="15"/>
                </div>
                <div class="stats-field">
                    <label for="assists">Assists</label>
                    <form:input type="number" id="assists" path="assists" min="0" max="15"/>
                </div>
            </div>
            <div class="stats-row">
                <div class="stats-field">
                    <label for="team">Team</label>
                    <form:select id="team" path="team">
                        <form:option value="1">Team 1</form:option>
                        <form:option value="2">Team 2</form:option>
                    </form:select>
                </div>
                <div class="stats-field">
                    <label for="card">Card Status</label>
                    <form:select id="card" path="card_status">
                        <form:option value="none">None</form:option>
                        <form:option value="yellow">Yellow Card</form:option>
                        <form:option value="red">Red Card</form:option>
                    </form:select>
                </div>
            </div>
            <div class="stats-row">
                <div class="stats-field">
                    <label for="minutes">Minutes Played</label>
                    <form:input type="number" id="minutes" path="minutes_played" min="0" max="90" />
                </div>
            </div>
            <button type="submit" class="details-stats">Save Stats</button>
        </div>
    </form:form>
    </div>
</div>

<script>
    function moveTo(teamId, button) {
        const participantDiv = button.closest(".participant");
        const targetTeamDiv = document.getElementById(teamId);
        if (participantDiv && targetTeamDiv) {
            targetTeamDiv.appendChild(participantDiv);

            const actionsDiv = participantDiv.querySelector(".actions");
            actionsDiv.innerHTML = "";

            if (teamId === "team1") {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('team2', this)">2</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else if (teamId === "team2") {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('team2', this)">2</button>`;
            }
        }
    }

    function saveTeams() {
        const form = document.getElementById("saveForm");
        form.querySelectorAll("input[name='assignments']").forEach(el => el.remove()); // limpiar viejos

        const teams = ["team1", "team2", "unassigned"];
        const teamMapping = {
            "unassigned": "0",
            "team1": "1",
            "team2": "2"
        };
        teams.forEach(team => {
            const container = document.getElementById(team);
            const participants = container.querySelectorAll(".participant");
            participants.forEach(p => {
                const input = document.createElement("input");
                input.type = "hidden";
                input.name = "assignments";
                input.value = p.dataset.id + ":" + teamMapping[team];
                form.appendChild(input);
            });
        });

        console.log("Saving assignments...");
        [...form.querySelectorAll("input[name='assignments']")].forEach(i => console.log(i.value));
        form.submit();
    }

    document.addEventListener("DOMContentLoaded", function () {
        const form = document.querySelector(".player-stats-form");
        const playerSelect = form.querySelector("select[name$='userId']");

        const goalsInput = form.querySelector("#goals");
        const assistsInput = form.querySelector("#assists");
        const teamSelect = form.querySelector("#team");
        const cardSelect = form.querySelector("#card");
        const minutesInput = form.querySelector("#minutes");

        function fillStats(userId) {
            const stats = playerStatsMap[userId];
            if (stats) {
                goalsInput.value = stats.goals;
                assistsInput.value = stats.assists;
                teamSelect.value = stats.team;
                cardSelect.value = stats.card_status;
                minutesInput.value = stats.minutes_played;
            } else {
                // Clear form if no stats found
                goalsInput.value = '';
                assistsInput.value = '';
                teamSelect.value = '';
                cardSelect.value = '';
                minutesInput.value = '';
            }
        }

        // On change: fill stats for selected player
        playerSelect.addEventListener("change", function () {
            fillStats(this.value);
        });

        // Fill on initial load
        fillStats(playerSelect.value);
    });

    // Convert peopleWithStats to a JS object
    const playerStatsMap = {
        <c:forEach var="entry" items="${peopleWithStats}" varStatus="loop">
        "${entry.user.u_id}": {
            name: "${entry.user.mail}",
            goals: ${entry.event.goals},
            assists: ${entry.event.assists},
            team: ${entry.event.team},
            card_status: "${entry.event.card_status}",
            minutes_played: ${entry.event.minutes_played}
        }<c:if test="${!loop.last}">,</c:if>
        </c:forEach>
    };
</script>
</body>


<%--<body>--%>

<%--<div style="height: 50px;"></div>--%>

<%--<div class="uk-container uk-margin-small-top uk-text-left">--%>
<%--    <a href="<c:url value='/session/${sessionId}/events/' />" class="uk-button uk-button-default uk-button-small">--%>
<%--        <spring:message code="event.details.back"/>--%>
<%--    </a>--%>
<%--</div>--%>

<%--<div class="container">--%>
<%--    <div class="team-columns">--%>
<%--        <!-- Team A -->--%>
<%--        <div class="team team-a">--%>
<%--            <h2>Team 1</h2>--%>
<%--            <div id="team1" class="team-box">--%>
<%--                <c:if test="${not empty team1}">--%>
<%--                    <c:forEach var="user" items="${team1}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span><c:out value="${user.mail}" /></span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team B or Unassigned -->--%>
<%--                                <button onclick="moveTo('team2', this)">2</button>--%>
<%--                                <button onclick="moveTo('unassigned', this)">↩</button>--%>
<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:if>--%>
<%--            </div>--%>
<%--        </div>--%>

<%--        <!-- Unassigned -->--%>
<%--        <div class="team unassigned">--%>
<%--            <h2>Unassigned</h2>--%>
<%--            <div id="unassigned" class="team-box">--%>
<%--                <c:if test="${not empty unasigned}">--%>
<%--                    <c:forEach var="user" items="${unasigned}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span><c:out value="${user.mail}" /></span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team 1 or Team 2 -->--%>
<%--                                <button onclick="moveTo('team1', this)">1</button>--%>
<%--                                <button onclick="moveTo('team2', this)">2</button>--%>
<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:if>--%>
<%--            </div>--%>
<%--        </div>--%>

<%--        <!-- Team B -->--%>
<%--        <div class="team team-b">--%>
<%--            <h2>Team 2</h2>--%>
<%--            <div id="team2" class="team-box">--%>
<%--                <c:if test="${not empty team2}">--%>
<%--                    <c:forEach var="user" items="${team2}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span><c:out value="${user.mail}" /></span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team A or Unassigned -->--%>
<%--                                <button onclick="moveTo('team1', this)">1</button>--%>
<%--                                <button onclick="moveTo('unassigned', this)">↩</button>--%>
<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:if>--%>
<%--            </div>--%>
<%--        </div>--%>
<%--    </div>--%>
<%--    <!-- Save Form -->--%>
<%--    <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath" />--%>
<%--    <form:form id="saveForm" method="post" action="${savePath}">--%>
<%--        <input type="hidden" name="eventId" value="${event}" />--%>
<%--        <button type="button" onclick="saveTeams()">✅ OK - Save Changes</button>--%>
<%--    </form:form>--%>
<%--</div>--%>

<%--<div class="container">--%>
<%--    <c:url value="/session/${sessionId}/events/${event}/submitStats" var="postPath" />--%>
<%--    <!-- Single player-stats-form, JS will populate fields based on selected user -->--%>
<%--    <form:form modelAttribute="fStats" action="${postPath}" method="post" class="player-stats-form" data-event="${event}">--%>
<%--        <h3>Select player:--%>
<%--            <form:select path="userId">--%>
<%--                <c:forEach var="entry" items="${peopleWithStats}">--%>
<%--                    <form:option value="${entry.user.u_id}">${entry.user.mail}</form:option>--%>
<%--                </c:forEach>--%>
<%--            </form:select>--%>
<%--        </h3>--%>
<%--        <div class="stats-row" style="display: flex; gap: 15px; margin-bottom: 15px;">--%>
<%--            <div class="stats-field" style="flex: 1;">--%>
<%--                <form:label path="goals">--%>
<%--                    <spring:message code="label.goals"/>--%>
<%--                </form:label>--%>
<%--                <form:input type="number" id="goals" path="goals" min="0" style="width: 100%;" />--%>
<%--            </div>--%>
<%--            <div class="stats-field" style="flex: 1;">--%>
<%--                <label for="assists">Assists</label>--%>
<%--                <form:input type="number" id="assists" path="assists" min="0" style="width: 100%;" />--%>
<%--            </div>--%>
<%--        </div>--%>
<%--        <div class="stats-row" style="display: flex; gap: 15px; margin-bottom: 15px;">--%>
<%--            <div class="stats-field" style="flex: 1;">--%>
<%--                <label for="team">Team</label>--%>
<%--                <form:select id="team" path="team" style="width: 100%;">--%>
<%--                    <form:option value="1">Team 1</form:option>--%>
<%--                    <form:option value="2">Team 2</form:option>--%>
<%--                </form:select>--%>
<%--            </div>--%>
<%--            <div class="stats-field" style="flex: 1;">--%>
<%--                <label for="card">Card Status</label>--%>
<%--                <form:select id="card" path="card_status" style="width: 100%;">--%>
<%--                    <form:option value="none">None</form:option>--%>
<%--                    <form:option value="yellow">Yellow Card</form:option>--%>
<%--                    <form:option value="red">Red Card</form:option>--%>
<%--                </form:select>--%>
<%--            </div>--%>
<%--        </div>--%>
<%--        <div class="stats-row" style="display: flex; gap: 15px; margin-bottom: 15px;">--%>
<%--            <div class="stats-field" style="flex: 1;">--%>
<%--                <label for="minutes">Minutes Played</label>--%>
<%--                <form:input type="number" id="minutes" path="minutes_played" min="0" max="90" style="width: 100%;" />--%>
<%--            </div>--%>
<%--        </div>--%>
<%--        <button type="submit" class="save-stats-btn">Save Stats</button>--%>
<%--    </form:form>--%>
<%--</div>--%>

<%--<script>--%>
<%--    function moveTo(teamId, button) {--%>
<%--        const participantDiv = button.closest(".participant");--%>
<%--        const targetTeamDiv = document.getElementById(teamId);--%>
<%--        if (participantDiv && targetTeamDiv) {--%>
<%--            targetTeamDiv.appendChild(participantDiv);--%>

<%--            const actionsDiv = participantDiv.querySelector(".actions");--%>
<%--            actionsDiv.innerHTML = "";--%>

<%--            if (teamId === "team1") {--%>
<%--                actionsDiv.innerHTML = `--%>
<%--                    <button onclick="moveTo('team2', this)">2</button>--%>
<%--                    <button onclick="moveTo('unassigned', this)">↩</button>`;--%>
<%--            } else if (teamId === "team2") {--%>
<%--                actionsDiv.innerHTML = `--%>
<%--                    <button onclick="moveTo('team1', this)">1</button>--%>
<%--                    <button onclick="moveTo('unassigned', this)">↩</button>`;--%>
<%--            } else {--%>
<%--                actionsDiv.innerHTML = `--%>
<%--                    <button onclick="moveTo('team1', this)">1</button>--%>
<%--                    <button onclick="moveTo('team2', this)">2</button>`;--%>
<%--            }--%>
<%--        }--%>
<%--    }--%>

<%--    function saveTeams() {--%>
<%--        const form = document.getElementById("saveForm");--%>
<%--        form.querySelectorAll("input[name='assignments']").forEach(el => el.remove()); // limpiar viejos--%>

<%--        const teams = ["team1", "team2", "unassigned"];--%>
<%--        const teamMapping = {--%>
<%--            "unassigned": "0",--%>
<%--            "team1": "1",--%>
<%--            "team2": "2"--%>
<%--        };--%>
<%--        teams.forEach(team => {--%>
<%--            const container = document.getElementById(team);--%>
<%--            const participants = container.querySelectorAll(".participant");--%>
<%--            participants.forEach(p => {--%>
<%--                const input = document.createElement("input");--%>
<%--                input.type = "hidden";--%>
<%--                input.name = "assignments";--%>
<%--                input.value = p.dataset.id + ":" + teamMapping[team];--%>
<%--                form.appendChild(input);--%>
<%--            });--%>
<%--        });--%>

<%--        console.log("Saving assignments...");--%>
<%--        [...form.querySelectorAll("input[name='assignments']")].forEach(i => console.log(i.value));--%>
<%--        form.submit();--%>
<%--    }--%>

<%--    document.addEventListener("DOMContentLoaded", function () {--%>
<%--        const form = document.querySelector(".player-stats-form");--%>
<%--        const playerSelect = form.querySelector("select[name$='userId']");--%>

<%--        const goalsInput = form.querySelector("#goals");--%>
<%--        const assistsInput = form.querySelector("#assists");--%>
<%--        const teamSelect = form.querySelector("#team");--%>
<%--        const cardSelect = form.querySelector("#card");--%>
<%--        const minutesInput = form.querySelector("#minutes");--%>

<%--        function fillStats(userId) {--%>
<%--            const stats = playerStatsMap[userId];--%>
<%--            if (stats) {--%>
<%--                goalsInput.value = stats.goals;--%>
<%--                assistsInput.value = stats.assists;--%>
<%--                teamSelect.value = stats.team;--%>
<%--                cardSelect.value = stats.card_status;--%>
<%--                minutesInput.value = stats.minutes_played;--%>
<%--            } else {--%>
<%--                // Clear form if no stats found--%>
<%--                goalsInput.value = '';--%>
<%--                assistsInput.value = '';--%>
<%--                teamSelect.value = '';--%>
<%--                cardSelect.value = '';--%>
<%--                minutesInput.value = '';--%>
<%--            }--%>
<%--        }--%>

<%--        // On change: fill stats for selected player--%>
<%--        playerSelect.addEventListener("change", function () {--%>
<%--            fillStats(this.value);--%>
<%--        });--%>

<%--        // Fill on initial load--%>
<%--        fillStats(playerSelect.value);--%>
<%--    });--%>

<%--    // Convert peopleWithStats to a JS object--%>
<%--    const playerStatsMap = {--%>
<%--        <c:forEach var="entry" items="${peopleWithStats}" varStatus="loop">--%>
<%--        "${entry.user.u_id}": {--%>
<%--            name: "${entry.user.mail}",--%>
<%--            goals: ${entry.event.goals},--%>
<%--            assists: ${entry.event.assists},--%>
<%--            team: ${entry.event.team},--%>
<%--            card_status: "${entry.event.card_status}",--%>
<%--            minutes_played: ${entry.event.minutes_played}--%>
<%--        }<c:if test="${!loop.last}">,</c:if>--%>
<%--        </c:forEach>--%>
<%--    };--%>
<%--</script>--%>
<%--</body>--%>
</html>
