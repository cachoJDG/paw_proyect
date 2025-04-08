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

<%--        <div class="team team-a">--%>
<%--            <h2>Team A</h2>--%>
<%--            <div id="teamA" class="team-box">--%>
<%--                <c:if test="${not empty teams[1]}">--%>
<%--                    <c:forEach var="user" items="${teams[1]}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span>${user.mail}</span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team B or Unassigned -->--%>
<%--                                <button onclick="moveTo('teamB', this)">🅱</button>--%>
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
<%--                <c:if test="${not empty teams[0]}">--%>
<%--                    <c:forEach var="user" items="${teams[0]}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span>${user.mail}</span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team A or Team B -->--%>
<%--                                <button onclick="moveTo('teamA', this)">🅰</button>--%>
<%--                                <button onclick="moveTo('teamB', this)">🅱</button>--%>
<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:if>--%>
<%--            </div>--%>
<%--        </div>--%>

<%--        <!-- Team B -->--%>
<%--        <div class="team team-b">--%>
<%--            <h2>Team B</h2>--%>
<%--            <div id="teamB" class="team-box">--%>
<%--                <c:if test="${not empty teams[2]}">--%>
<%--                    <c:forEach var="user" items="${teams[2]}">--%>
<%--                        <div class="participant" data-id="${user.u_id}">--%>
<%--                            <span>${user.mail}</span>--%>
<%--                            <div class="actions">--%>
<%--                                <!-- Button to move to Team A or Unassigned -->--%>
<%--                                <button onclick="moveTo('teamA', this)">🅰</button>--%>
<%--                                <button onclick="moveTo('unassigned', this)">↩</button>--%>
<%--                            </div>--%>
<%--                        </div>--%>
<%--                    </c:forEach>--%>
<%--                </c:if>--%>
<%--            </div>--%>
<%--        </div>--%>

    </div>


<%--    <div class="team-columns">--%>
<%--        <!-- Team A -->--%>
<%--        <div class="team team-a">--%>
<%--            <h2>Team A</h2>--%>
<%--            <div id="teamA" class="team-box"></div>--%>
<%--        </div>--%>

<%--        <!-- Unassigned -->--%>
<%--        <div class="team unassigned">--%>
<%--            <h2>Unassigned</h2>--%>
<%--            <div id="unassigned" class="team-box">--%>
<%--                <c:forEach var="participant" items="${teams}">--%>
<%--                    <div class="participant" data-id="${participant.u_id}">--%>
<%--                        <span>${participant.mail}</span>--%>
<%--                        <div class="actions">--%>
<%--                            <button onclick="moveTo('teamA', this)">🅰</button>--%>
<%--                            <button onclick="moveTo('teamB', this)">🅱</button>--%>
<%--                        </div>--%>
<%--                    </div>--%>
<%--                </c:forEach>--%>
<%--            </div>--%>
<%--        </div>--%>

<%--        <!-- Team B -->--%>
<%--        <div class="team team-b">--%>
<%--            <h2>Team B</h2>--%>
<%--            <div id="teamB" class="team-box"></div>--%>
<%--        </div>--%>
<%--    </div>--%>

    <!-- Save Form -->
    <form id="saveForm" method="post" action="/session/${sessionId}/events/${eventId}/saveTeams">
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
</script>
</body>
</html>
