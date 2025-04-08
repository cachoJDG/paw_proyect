<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Team Assignment and Result</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/eventMatch.css"/>
</head>
<body>
<div class="container">
    <h1>Team Assignment</h1>

    <div class="all-people-section">
        <div class="section-header">Available People:</div>
        <div id="allPeopleContainer" class="all-people-container drop-zone">
            <c:forEach var="person" items="${allPeopleList}">
                <div class="person-chip" draggable="true">
                        ${person}
                </div>
            </c:forEach>

            <c:if test="${empty allPeopleList}">
                <div class="empty-message">All people have been assigned</div>
            </c:if>
        </div>
    </div>

    <div class="button-group">
        <button id="assignTeams" class="tertiary">Randomly Assign Teams</button>
        <button id="clearTeams" class="secondary">Reset All</button>
    </div>

    <div class="teams-container">
        <div class="team">
            <div class="team-header">Team 1</div>
            <div id="team1" class="team-members drop-zone" data-team-id="team1">
                <div class="empty-message">Drag people here or use "Randomly Assign Teams"</div>
            </div>
        </div>
        <div class="team">
            <div class="team-header">Team 2</div>
            <div id="team2" class="team-members drop-zone" data-team-id="team2">
                <div class="empty-message">Drag people here or use "Randomly Assign Teams"</div>
            </div>
        </div>
    </div>
    <div class="button-group">
        <form id="saveTeamsForm" method="POST" action="${pageContext.request.contextPath}/session/${sessionId}/events/${event}/saveTeams">
            <input type="hidden" id="team1Data" name="team1Data">
            <input type="hidden" id="team2Data" name="team2Data">
            <button type="button" onclick="submitTeams()" class="tertiary">Save Teams</button>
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

</div>
<script>
    let availablePeople = [];
    let team1People = [];
    let team2People = [];

    <c:forEach var="person" items="${allPeopleList}">
    availablePeople.push("${person}");
    </c:forEach>

const assignTeamsBtn = document.getElementById('assignTeams');
    const clearTeamsBtn = document.getElementById('clearTeams');
    const team1Element = document.getElementById('team1');
    const team2Element = document.getElementById('team2');
    const allPeopleContainer = document.getElementById('allPeopleContainer');

    document.addEventListener("DOMContentLoaded", () => {
        // Check if teams are already assigned
        const teamsAssigned = ${teamsAssigned};

        if (teamsAssigned) {
            // Initialize with pre-assigned teams
            team1People = [];
            team2People = [];

            <c:forEach var="player" items="${team1}">
            team1People.push("${player}");
            </c:forEach>

            <c:forEach var="player" items="${team2}">
            team2People.push("${player}");
            </c:forEach>

            // Remove assigned players from available list
            availablePeople = availablePeople.filter(person =>
                !team1People.includes(person) && !team2People.includes(person));
        }

        // Setup drop zones
        const dropZones = document.querySelectorAll('.drop-zone');

        dropZones.forEach(zone => {
            zone.addEventListener('dragover', e => {
                e.preventDefault();
                zone.classList.add('drag-over');
            });

            zone.addEventListener('dragleave', () => {
                zone.classList.remove('drag-over');
            });

            zone.addEventListener('drop', e => {
                e.preventDefault();
                zone.classList.remove('drag-over');

                const teamId = zone.dataset.teamId;
                if (teamId) {
                    dropOnTeam(e, teamId);
                } else {
                    dropOnAvailable(e);
                }
            });
        });

        // Initial UI
        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    });

    function dragStart(e, person, source) {
        e.dataTransfer.setData('text/plain', person);
        e.dataTransfer.setData('source', source);
        e.target.classList.add('dragging');
    }

    function dragEnd(e) {
        e.target.classList.remove('dragging');
    }

    function displayAvailablePeople() {
        allPeopleContainer.innerHTML = '';

        if (availablePeople.length === 0) {
            allPeopleContainer.innerHTML = '<div class="empty-message">All people have been assigned</div>';
            return;
        }

        availablePeople.forEach(person => {
            const personElement = document.createElement('div');
            personElement.className = 'person-chip';
            personElement.textContent = person;
            personElement.draggable = true;

            personElement.addEventListener('dragstart', e => {
                dragStart(e, person, 'available');
            });

            personElement.addEventListener('dragend', dragEnd);

            allPeopleContainer.appendChild(personElement);
        });
    }

    function updateTeam(teamElement, teamPeople) {
        teamElement.innerHTML = '';

        if (teamPeople.length === 0) {
            teamElement.innerHTML = '<div class="empty-message">No members assigned yet</div>';
            return;
        }

        teamPeople.forEach(person => {
            const memberElement = document.createElement('div');
            memberElement.className = 'member';
            memberElement.textContent = person;
            memberElement.draggable = true;

            memberElement.addEventListener('dragstart', e => {
                dragStart(e, person, teamElement.id);
            });

            memberElement.addEventListener('dragend', dragEnd);

            teamElement.appendChild(memberElement);
        });
    }

    function dropOnTeam(e, teamId) {
        const person = e.dataTransfer.getData('text/plain');
        const source = e.dataTransfer.getData('source');
        const teamPeople = teamId === 'team1' ? team1People : team2People;

        if (source === teamId) return;

        if (source === 'available') {
            availablePeople = availablePeople.filter(p => p !== person);
        } else if (source === 'team1') {
            team1People = team1People.filter(p => p !== person);
        } else if (source === 'team2') {
            team2People = team2People.filter(p => p !== person);
        }

        if (!teamPeople.includes(person)) {
            teamPeople.push(person);
        }

        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    }

    function dropOnAvailable(e) {
        const person = e.dataTransfer.getData('text/plain');
        const source = e.dataTransfer.getData('source');

        if (source === 'available') return;

        if (source === 'team1') {
            team1People = team1People.filter(p => p !== person);
        } else if (source === 'team2') {
            team2People = team2People.filter(p => p !== person);
        }

        if (!availablePeople.includes(person)) {
            availablePeople.push(person);
        }

        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    }

    assignTeamsBtn.addEventListener('click', () => {
        if (availablePeople.length === 0) {
            alert('No people available to assign!');
            return;
        }

        const shuffledPeople = [...availablePeople].sort(() => Math.random() - 0.5);

        shuffledPeople.forEach((person, index) => {
            if (index % 2 === 0) {
                team1People.push(person);
            } else {
                team2People.push(person);
            }
        });

        availablePeople = [];

        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    });

    clearTeamsBtn.addEventListener('click', () => {
        if (availablePeople.length > 0) {
            return;
        }

        availablePeople = team1People.concat(team2People);
        team1People = [];
        team2People = [];

        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    });
    function submitTeams() {
        if (team1People.length === 0 || team2People.length === 0) {
            alert('Both teams must have players assigned');
            return;
        }

        document.getElementById('team1Data').value = JSON.stringify(team1People);
        document.getElementById('team2Data').value = JSON.stringify(team2People);
        document.getElementById('saveTeamsForm').submit();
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
