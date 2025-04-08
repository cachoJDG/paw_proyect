<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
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
            <div id="teamA" class="team-box"></div>
        </div>

        <!-- Unassigned -->
        <div class="team unassigned">
            <h2>Unassigned</h2>
            <div id="unassigned" class="team-box">
                <c:forEach var="participant" items="${allPeopleList}">
                    <div class="participant" data-id="${participant.u_id}">
                        <span>${participant.mail}</span>
                        <div class="actions">
                            <button onclick="moveTo('teamA', this)">🅰</button>
                            <button onclick="moveTo('teamB', this)">🅱</button>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>

        <!-- Team B -->
        <div class="team team-b">
            <h2>Team B</h2>
            <div id="teamB" class="team-box"></div>
        </div>
    </div>

    <!-- Save Form -->
    <form id="saveForm" method="post" action="saveTeams">
        <input type="hidden" name="eventId" value="${event}" />
        <button type="button" onclick="saveTeams()">✅ OK - Save Changes</button>
    </form>
</div>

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
        teams.forEach(team => {
            const container = document.getElementById(team);
            const participants = container.querySelectorAll(".participant");
            participants.forEach(p => {
                const input = document.createElement("input");
                input.type = "hidden";
                input.name = "assignments";
                input.value = p.dataset.id + ":" + team;
                form.appendChild(input);
            });
        });

        console.log("Saving assignments...");
        [...form.querySelectorAll("input[name='assignments']")].forEach(i => console.log(i.value));


        //form.submit();
    }
</script>
</body>
</html>
