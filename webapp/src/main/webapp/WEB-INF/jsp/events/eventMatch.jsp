<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title>Team Assignment</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teams.css">
</head>
<body>
<div class="container">
    <h1>Assign Teams for: <span class="event-name">${event}</span></h1>

    <div class="team-columns">
        <!-- Team A -->
                <div class="team team-a">
                    <h2>Team A</h2>
                    <div id="teamA" class="team-box">
                        <c:if test="${not empty teamA}">
                            <c:forEach var="user" items="${teamA}">
                                <div class="participant" data-id="${user.u_id}">
                                    <span>${user.mail}</span>
                                    <div class="actions">
                                        <!-- Button to move to Team B or Unassigned -->
                                        <button onclick="moveTo('teamB', this)">🅱</button>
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
                                    <span>${user.mail}</span>
                                    <div class="actions">
                                        <!-- Button to move to Team A or Team B -->
                                        <button onclick="moveTo('teamA', this)">🅰</button>
                                        <button onclick="moveTo('teamB', this)">🅱</button>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:if>
                    </div>
                </div>

                <!-- Team B -->
                <div class="team team-b">
                    <h2>Team B</h2>
                    <div id="teamB" class="team-box">
                        <c:if test="${not empty teamB}">
                            <c:forEach var="user" items="${teamB}">
                                <div class="participant" data-id="${user.u_id}">
                                    <span>${user.mail}</span>
                                    <div class="actions">
                                        <!-- Button to move to Team A or Unassigned -->
                                        <button onclick="moveTo('teamA', this)">🅰</button>
                                        <button onclick="moveTo('unassigned', this)">↩</button>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:if>
                    </div>
                </div>
    </div>
    <!-- Save Form -->
    <form id="saveForm" method="post" action="/session/${sessionId}/events/${eventId}/saveTeams">
        <input type="hidden" name="eventId" value="${event}" />
        <button type="button" onclick="saveTeams()">✅ OK - Save Changes</button>
    </form>
</div>

    <c:url value="/session/${sessionId}/events/${event}/submitStats" var="postPath" />
    <!-- Convert peopleWithStats to a JS object -->
    <script>
        const playerStatsMap = {
            <c:forEach var="entry" items="${peopleWithStats}" varStatus="loop">
            "${entry.value.u_id}": {
                name: "${entry.key}",
                goals: ${entry.value.goals},
                assists: ${entry.value.assists},
                team: ${entry.value.team},
                card_status: "${entry.value.card_status}",
                minutes_played: ${entry.value.minutes_played}
            }<c:if test="${!loop.last}">,</c:if>
            </c:forEach>
        };
    </script>

    <!-- Single player-stats-form, JS will populate fields based on selected user -->
<form:form modelAttribute="fStats" action="${postPath}" method="post" class="player-stats-form" data-event="${event}">
    <div class="player-stats-card">
        <h3>Select player:
            <form:select path="userId">
                <c:forEach var="entry" items="${peopleWithStats}">
                    <form:option value="${entry.value.u_id}">${entry.key}</form:option>
                </c:forEach>
            </form:select>
        </h3>
        <div class="stats-row">
            <div class="stats-field">
                <form:label path="goals">
                    <spring:message code="label.goals"/>
                </form:label>
                <form:input type="number" id="goals" path="goals" min="0" />
            </div>
                <div class="stats-field">
                    <label for="assists">Assists</label>
                    <form:input type="number" id="assists" path="assists" min="0" />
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
        <button type="submit" class="save-stats-btn">Save Stats</button>
    </div>
</form:form>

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

<script>
    function moveTo(teamId, button) {
        const participantDiv = button.closest(".participant");
        const targetTeamDiv = document.getElementById(teamId);
        if (participantDiv && targetTeamDiv) {
            targetTeamDiv.appendChild(participantDiv);

            const actionsDiv = participantDiv.querySelector(".actions");
            actionsDiv.innerHTML = "";

            if (teamId === "teamA") {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('teamB', this)">🅱</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else if (teamId === "teamB") {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('teamA', this)">🅰</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else {
                actionsDiv.innerHTML = `
                    <button onclick="moveTo('teamA', this)">🅰</button>
                    <button onclick="moveTo('teamB', this)">🅱</button>`;
            }
        }
    }

    function saveTeams() {
        const form = document.getElementById("saveForm");
        form.querySelectorAll("input[name='assignments']").forEach(el => el.remove()); // limpiar viejos

        const teams = ["teamA", "teamB", "unassigned"];
        const teamMapping = {
            "unassigned": "0",
            "teamA": "1",
            "teamB": "2"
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
</script>
</body>
</html>
