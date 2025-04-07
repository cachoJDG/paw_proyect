<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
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
                        ${person.mail}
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
        <button class="tertiary">Save Teams</button>
    </div>
    <div class="result-container">
        <h2>Match Result</h2>
        <div id="result" class="result-message">No result yet</div>
        <button id="submitResult" class="submit-btn">Submit Result</button>
</div>
</div>

<script>
    let availablePeople = [];
    let team1People = [];
    let team2People = [];



<%--    <c:forEach var="person" items="${allPeopleList}">--%>
<%--    availablePeople.push("${person}");--%>
<%--    </c:forEach>--%>


    <c:forEach var="team" items="${teams}">

            <c:if test ="${team.key == 0}">
            <c:forEach var="person" items="${team.value}">
                availablePeople.push("${person}");
            </c:forEach>
            </c:if>
<%--        </c:when>--%>


    // Esto obviamente se puede hacer mejor. Con un teamPeople[][] puedes ir iterando más dinámicamente para n equipos,
    //pero como tengo hardcode 2 equipos, por ahora con esto va a nadar
            <c:if test ="${team.key == 1}">
            <c:forEach var="person" items="${team.value}">
            team1People.push("${person}");
            </c:forEach>
            </c:if>

            <c:if test ="${team.key == 2}">
            <c:forEach var="person" items="${team.value}">
            team1People.push("${person}");
            </c:forEach>
            </c:if>

<%--        <c:forEach var="person" items="${team.people}">--%>
<%--            team1People.push("${person}");--%>
<%--        </c:forEach>--%>

    </c:forEach>


    const assignTeamsBtn = document.getElementById('assignTeams');
    const clearTeamsBtn = document.getElementById('clearTeams');
    const team1Element = document.getElementById('team1');
    const team2Element = document.getElementById('team2');
    const allPeopleContainer = document.getElementById('allPeopleContainer');

    displayAvailablePeople();
    updateTeam(team1Element, team1People);
    updateTeam(team2Element, team2People);

    document.addEventListener("DOMContentLoaded", () => {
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
</script>
</body>
</html>
