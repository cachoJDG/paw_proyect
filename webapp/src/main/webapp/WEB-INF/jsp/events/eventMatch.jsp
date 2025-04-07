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
        <div id="allPeopleContainer" class="all-people-container drop-zone"
             ondragover="event.preventDefault()"
             ondrop="dropOnAvailable(event)">
            <!-- Use JSTL to iterate over your Java collection -->
            <c:forEach var="person" items="${allPeopleList}">
                <div class="person-chip" draggable="true"
                     ondragstart="dragStart(event, '${person}', 'available')"
                     ondragend="dragEnd(event)">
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
            <div id="team1" class="team-members drop-zone"
                 ondragover="event.preventDefault()"
                 ondrop="dropOnTeam(event, 'team1')">
                <div class="empty-message">Drag people here or use "Randomly Assign Teams"</div>
            </div>
        </div>
        <div class="team">
            <div class="team-header">Team 2</div>
            <div id="team2" class="team-members drop-zone"
                 ondragover="event.preventDefault()"
                 ondrop="dropOnTeam(event, 'team2')">
                <div class="empty-message">Drag people here or use "Randomly Assign Teams"</div>
            </div>
        </div>
    </div>
</div>
<div class="result-container">
    <h2>Match Result</h2>
    <div id="result" class="result-message">No result yet</div>
    <button id="submitResult" class="submit-btn">Submit Result</button>
</div>

<script>
    // Initialize with data from the server
    let availablePeople = [];
    let team1People = [];
    let team2People = [];

    // Convert JSTL data to JavaScript arrays
    <c:forEach var="person" items="${allPeopleList}">
    availablePeople.push("${person}");
    </c:forEach>

    // DOM elements
    const assignTeamsBtn = document.getElementById('assignTeams');
    const clearTeamsBtn = document.getElementById('clearTeams');
    const team1Element = document.getElementById('team1');
    const team2Element = document.getElementById('team2');
    const allPeopleContainer = document.getElementById('allPeopleContainer');

    // Add drag-over styling
    const dropZones = document.querySelectorAll('.drop-zone');
    dropZones.forEach(zone => {
        zone.addEventListener('dragenter', function(e) {
            this.classList.add('drag-over');
        });

        zone.addEventListener('dragleave', function(e) {
            this.classList.remove('drag-over');
        });

        zone.addEventListener('drop', function(e) {
            this.classList.remove('drag-over');
        });
    });

    // Drag start handler
    function dragStart(e, person, source) {
        e.dataTransfer.setData('text/plain', person);
        e.dataTransfer.setData('source', source);
        e.target.classList.add('dragging');
    }

    // Drag end handler
    function dragEnd(e) {
        e.target.classList.remove('dragging');
    }

    // Display all available people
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

            // Set up drag events
            personElement.addEventListener('dragstart', function(e) {
                dragStart(e, person, 'available');
            });

            personElement.addEventListener('dragend', dragEnd);

            allPeopleContainer.appendChild(personElement);
        });
    }

    // Update team display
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

            // Set up drag events
            memberElement.addEventListener('dragstart', function(e) {
                dragStart(e, person, teamElement.id);
            });

            memberElement.addEventListener('dragend', dragEnd);

            teamElement.appendChild(memberElement);
        });
    }

    // Handle dropping on a team
    function dropOnTeam(e, teamId) {
        e.preventDefault();
        const person = e.dataTransfer.getData('text/plain');
        const source = e.dataTransfer.getData('source');

        // Determine which team array to use
        const teamPeople = teamId === 'team1' ? team1People : team2People;

        // If the person is already in this team, do nothing
        if (source === teamId) return;

        // Remove from source
        if (source === 'available') {
            availablePeople = availablePeople.filter(p => p !== person);
        } else if (source === 'team1') {
            team1People = team1People.filter(p => p !== person);
        } else if (source === 'team2') {
            team2People = team2People.filter(p => p !== person);
        }

        // Add to destination team if not already there
        if (!teamPeople.includes(person)) {
            teamPeople.push(person);
        }

        // Update displays
        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    }

    // Handle dropping back to available
    function dropOnAvailable(e) {
        e.preventDefault();
        const person = e.dataTransfer.getData('text/plain');
        const source = e.dataTransfer.getData('source');

        // If already in available, do nothing
        if (source === 'available') return;

        // Remove from source team
        if (source === 'team1') {
            team1People = team1People.filter(p => p !== person);
        } else if (source === 'team2') {
            team2People = team2People.filter(p => p !== person);
        }

        // Add back to available if not already there
        if (!availablePeople.includes(person)) {
            availablePeople.push(person);
        }

        // Update displays
        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    }

    // Randomly assign teams
    assignTeamsBtn.addEventListener('click', () => {
        if (availablePeople.length === 0) {
            alert('No people available to assign!');
            return;
        }

        // Create a copy of available people and shuffle it
        const shuffledPeople = [...availablePeople].sort(() => Math.random() - 0.5);

        // Distribute people evenly between teams
        shuffledPeople.forEach((person, index) => {
            if (index % 2 === 0) {
                team1People.push(person);
            } else {
                team2People.push(person);
            }
        });

        // Clear available people
        availablePeople = [];

        // Update the UI
        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    });

    // Reset everything
    clearTeamsBtn.addEventListener('click', () => {
        // Get all people from both teams
        const allPeopleFromTeams = [...team1People, ...team2People];

        // Reset arrays
        availablePeople = allPeopleFromTeams;
        team1People = [];
        team2People = [];

        // Update the UI
        displayAvailablePeople();
        updateTeam(team1Element, team1People);
        updateTeam(team2Element, team2People);
    });

    // Initialize the teams (they start empty)
    updateTeam(team1Element, team1People);
    updateTeam(team2Element, team2People);
</script>
</body>
</html>
