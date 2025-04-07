<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Team Assignment</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teams.css">
    <script>
        function moveTo(teamId, participantDiv) {
            document.getElementById(teamId).appendChild(participantDiv);
        }

        function saveTeams() {
            const form = document.getElementById("saveForm");
            form.innerHTML = ""; // Clear existing form content

            const teams = ["teamA", "unassigned", "teamB"];
            teams.forEach(team => {
                const container = document.getElementById(team);
                const participants = container.querySelectorAll(".participant");
                participants.forEach(p => {
                    const inputId = document.createElement("input");
                    inputId.type = "hidden";
                    inputId.name = "assignments";
                    inputId.value = p.dataset.id + ":" + team;
                    form.appendChild(inputId);
                });
            });

            form.submit();
        }
    </script>
</head>
<body>
<div class="container">
    <h1>Assign Teams for: <span class="event-name">${event}</span></h1>

    <div class="team-columns">
        <!-- Team A -->
        <div class="team team-a">
            <h2>Team A</h2>
            <div id="teamA">
                <c:forEach var="participant" items="${teamA}">
                    <div class="participant" data-id="${participant.id}">
                            ${participant.name}
                        <div class="actions">
                            <button onclick="moveTo('unassigned', this.parentElement.parentElement)">↩</button>
                            <button onclick="moveTo('teamB', this.parentElement.parentElement)">➡</button>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>

        <!-- Unassigned -->
        <div class="team unassigned">
            <h2>Unassigned</h2>
            <div id="unassigned">
                <c:forEach var="participant" items="${allPeopleList}">
                    <div class="participant" data-id="${participant.u_id}">
                            ${participant.mail}
                        <div class="actions">
                            <button onclick="moveTo('teamA', this.parentElement.parentElement)">🅰</button>
                            <button onclick="moveTo('teamB', this.parentElement.parentElement)">🅱</button>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>

        <!-- Team B -->
        <div class="team team-b">
            <h2>Team B</h2>
            <div id="teamB">
                <c:forEach var="participant" items="${teamB}">
                    <div class="participant" data-id="${participant.id}">
                        <div class="actions">
                            <button onclick="moveTo('teamA', this.parentElement.parentElement)">⬅</button>
                            <button onclick="moveTo('unassigned', this.parentElement.parentElement)">↩</button>
                        </div>
                            ${participant.name}
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>

    <!-- Save Form -->
    <form id="saveForm" method="post" action="saveTeams">
        <input type="hidden" name="eventId" value="${event}" />
        <button type="button" onclick="saveTeams()">✅ OK - Save Changes</button>
    </form>
</div>
</body>
</html>
