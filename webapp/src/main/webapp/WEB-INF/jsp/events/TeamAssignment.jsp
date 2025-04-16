<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Team Assignment</title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teams.css?v=2"/>

</head>
<body>
<div style="height: 50px;"></div>

<div class="container">
    <div class="team-columns">
        <!-- Team 1 -->
        <div class="team team-a">
            <h2>Team 1</h2>
            <div id="team1" class="team-box">
                <c:if test="${not empty team1}">
                    <c:forEach var="user" items="${team1}">
                        <div class="participant" data-id="${user.u_id}">
                            <span><c:out value="${user.mail}" /></span>
                            <div class="actions">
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
                                <button onclick="moveTo('team1', this)">1</button>
                                <button onclick="moveTo('team2', this)">2</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
                <!-- Aquí podemos incluir el participante actual si aún no fue asignado -->
<%--                <c:if test="${not empty loggedUser}">--%>
<%--                    <!-- Se verifica que el usuario actual (loggedUser) no figure ya en alguno de los equipos -->--%>
<%--                    <div class="participant" data-id="${loggedUser.u_id}">--%>
<%--                        <span><c:out value="${loggedUser.mail}" /></span>--%>
<%--                        <div class="actions">--%>
<%--                            <button onclick="moveTo('team1', this)">1</button>--%>
<%--                            <button onclick="moveTo('team2', this)">2</button>--%>
<%--                        </div>--%>
<%--                    </div>--%>
<%--                </c:if>--%>
            </div>
        </div>

        <!-- Team 2 -->
        <div class="team team-b">
            <h2>Team 2</h2>
            <div id="team2" class="team-box">
                <c:if test="${not empty team2}">
                    <c:forEach var="user" items="${team2}">
                        <div class="participant" data-id="${user.u_id}">
                            <span><c:out value="${user.mail}" /></span>
                            <div class="actions">
                                <button onclick="moveTo('team1', this)">1</button>
                                <button onclick="moveTo('unassigned', this)">↩</button>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
            </div>
        </div>
    </div>

    <!-- Save Form: se enviarán las asignaciones -->
    <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath" />
    <form:form id="saveForm" method="post" action="${savePath}">
        <!-- Se construyen inputs ocultos con la asignación en el script -->
        <button type="button" onclick="saveTeams()" class="details-btn">
            ✅ OK - Save Changes
        </button>
    </form:form>
</div>

<!-- Script para mover participantes y guardar la asignación -->
<script>
    function moveTo(teamId, button) {
        const participantDiv = button.closest(".participant");
        const targetTeamDiv = document.getElementById(teamId);
        if (participantDiv && targetTeamDiv) {
            targetTeamDiv.appendChild(participantDiv);
            // Actualizamos los botones de acción según el equipo destino
            const actionsDiv = participantDiv.querySelector(".actions");
            if (teamId === "team1") {
                actionsDiv.innerHTML = `
                        <button onclick="moveTo('team2', this)">2</button>
                        <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else if (teamId === "team2") {
                actionsDiv.innerHTML = `
                        <button onclick="moveTo('team1', this)">1</button>
                        <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else { // unassigned
                actionsDiv.innerHTML = `
                        <button onclick="moveTo('team1', this)">1</button>
                        <button onclick="moveTo('team2', this)">2</button>`;
            }
        }
    }

    function saveTeams() {
        const form = document.getElementById("saveForm");
        // Limpiar inputs previos
        form.querySelectorAll("input[name='assignments']").forEach(el => el.remove());
        const teams = ["team1", "team2", "unassigned"];
        // Mapeo: Unassigned = 0, Team 1 = 1, Team 2 = 2
        const teamMapping = { "unassigned": "0", "team1": "1", "team2": "2" };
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
        // Puedes ver los valores por consola para debug
        console.log("Saving assignments:");
        [...form.querySelectorAll("input[name='assignments']")].forEach(i => console.log(i.value));
        form.submit();
    }
</script>
</body>
</html>
