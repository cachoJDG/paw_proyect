<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

<html>
<head>
    <title><spring:message code="event.assign.title"/></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teams.css?v=2"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>
<body>

<l:header user="${loggedUser}" />


<div style="height: 50px;"></div>

<div class="container">
    <div class="team-columns">
        <!-- Team 1 -->
        <div class="team team-a">
            <h2><spring:message code="event.form.stats.team.option.1"/></h2>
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
            <h2><spring:message code="event.unassigned"/></h2>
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
            </div>
        </div>

        <!-- Team 2 -->
        <div class="team team-b">
            <h2><spring:message code="event.form.stats.team.option.2"/></h2>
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

    <!-- Save Form -->
    <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath"/>
    <form:form id="saveForm" method="post" action="${savePath}">
        <button type="button" onclick="saveTeams()" class="details-btn">
            ✅ <spring:message code="event.assign.teams.saveChanges"/>
        </button>
    </form:form>
</div>


<script>
    function moveTo(teamId, button) {
        const participantDiv = button.closest(".participant");
        const targetTeamDiv = document.getElementById(teamId);
        if (!participantDiv || !targetTeamDiv) return;

        targetTeamDiv.appendChild(participantDiv);
        const actionsDiv = participantDiv.querySelector(".actions");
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
