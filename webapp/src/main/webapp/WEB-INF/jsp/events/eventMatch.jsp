<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title><spring:message code="event.assign.title"/></title>
    <link rel="stylesheet"
          href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>


    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Events/eventMatch.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>

    <!-- UIkit CSS -->

</head>

<body class="background-color">

<div>
    <l:header user="${loggedUser}"/>
    <div class="uk-container uk-height-viewport uk-align-center uk-padding-large">
        <div class="container">
            <div class="back-button-container">
                <a href="${pageContext.request.contextPath}/session/${sessionId}/events/" class="back-button">
                    <span uk-icon="icon: arrow-left"></span>
                </a>
                <h1 class="uk-heading-medium uk-text-center text-primary-color">
                    <spring:message code="event.stats.title" arguments="${eventId}"/></h1>
            </div>

            <c:url value="/session/${sessionId}/events/${eventId}/submitWinner" var="postPath"/>
            <form action="${postPath}" method="post">
                <div class="winner-selection-container">
                    <!-- Dropdown Trigger -->
                    <div class="winner-dropdown">
                        <div class="uk-inline">
                            <button class="uk-button uk-button-default primary-color on-secondary-color" type="button"
                                    id="dropdownButton">
                                <spring:message code="event.stats.selectWinner"/>
                                <span id="chevron-icon" class="chevron-icon" uk-icon="icon: chevron-down"></span>
                            </button>
                            <!-- Dropdown Content -->
                            <div uk-dropdown="mode: click" class="background-color">
                                <ul class="uk-nav uk-dropdown-nav">
                                    <li>
                                        <a href="#" class="dropdown-option on-background" data-value="1"><spring:message
                                                code="event.form.stats.team.option.1"/></a>
                                    </li>
                                    <li class="uk-nav-divider"></li>
                                    <li>
                                        <a href="#" class="dropdown-option on-background" data-value="2"><spring:message
                                                code="event.form.stats.team.option.2"/></a>
                                    </li>
                                </ul>
                            </div>
                        </div>
                    </div>

                    <!-- Hidden Field for the Selected Team -->
                    <input type="hidden" name="winner" id="winner" value="">

                    <!-- Submit Button to Post the Data -->
                    <div class="winner-submit">
                        <c:choose>
                            <c:when test="${event.win_team != 0}">
                                <input type="submit" value="<spring:message code='event.stats.updateWinner'/>"
                                       class="uk-button" id="submitUpdateWinner" disabled/>
                            </c:when>
                            <c:otherwise>
                                <input type="submit" value="<spring:message code='event.stats.saveWinner' />"
                                       class="uk-button" id="submitSaveWinner" disabled/>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </form>

            <script>

            </script>


            <div class="uk-child-width-expand@s uk-text-center uk-flex uk-flex-center gap">
                <div class="uk-card uk-card-default uk-card-body ">
                    <h3 class="uk-card-title"><spring:message code="event.form.stats.team.option.1"/> </h3>
                    <t:TeamAddOrModifyStats modalTarget="#modify-player-stats-modal" teamWithStats="${team1}"/>
                </div>
                <div class="uk-card uk-card-default uk-card-body">
                    <h3 class="uk-card-title"> <spring:message code="event.form.stats.team.option.2"/></h3>
                    <t:TeamAddOrModifyStats modalTarget="#modify-player-stats-modal" teamWithStats="${team2}"/>
                </div>
            </div>


            <%--MODIFY PLAYER STATS MODAL--%>
            <div id="modify-player-stats-modal" class="uk-modal" uk-modal>
                <div class="uk-modal-dialog uk-modal-body">

                    <button class="uk-modal-close-default" type="button" uk-close></button>


                    <%--    Esto es complicado de entender--%>
                    <%--    data-template "guarda mas informacion" sobre el objeto h2 en este caso--%>
                    <%--    yo le estoy diciendo que voy a tener guardado el <spring:message code="event.form.stats.title"/>--%>
                    <%--    que seria "saving stats for player {0}" o algo asi--%>
                    <%--    explicacion sigue en el javaScript --%>
                    <h2 class="uk-modal-title" id="modal-player-name"
                        data-template="<spring:message code='event.form.stats.title' javaScriptEscape='true'/>">
                        <spring:message code="event.form.stats.title"/>
                    </h2>
                    <t:UpdateFootballEventPlayerStat modelAttribute="fStats"/>
                </div>
            </div>
        </div>
    </div>
</div>
</body>
</html>

<script>
    function prepareModal(button) {
        //Estos son los atributos data-algo que tiene metido el boton. los pusimos para usarlos aca
        const userId = button.getAttribute('data-user-id');
        const goals = button.getAttribute('data-goals');
        const assists = button.getAttribute('data-assists');
        const minutes = button.getAttribute('data-minutes');
        const team = button.getAttribute('data-team');
        const cards = button.getAttribute('data-cards');
        const playerName = button.getAttribute('data-user-name');

        // Update modal title
        //yo aca entonces le digo que guarde en la variable template lo que estaria en data-template
        //quiero que agarres entonces de esa variable y reemplaces el {0} por el nombre del jugador
        const template = document.getElementById('modal-player-name').dataset.template;

        //el textContent es el texto que va dentro del elemento con el id que especifique (en este caso el <h2>
        //y le estoy diciendo que le meta lo que esta en template pero reemplazando {0} por el nombre del jugador
        //textContent toma el texto como texto plano directamente, osea que supuestamente no te pueden hacer HTML injection
        document.getElementById('modal-player-name').textContent = template.replace('{0}', playerName);

        // Update form fields
        document.getElementById('userId').value = userId;
        document.getElementById('goals').value = goals;
        document.getElementById('assists').value = assists;
        document.getElementById('minutes').value = minutes;
        document.getElementById('team').value = team;
        document.getElementById('card').value = cards;


        // Update form attributes
        // const form = document.getElementById('player-stats-form');
        // form.setAttribute('userId', userId);
        // form.setAttribute('goals', goals || 0);
        // form.setAttribute('assists', assists || 0);
        // form.setAttribute('minutes', minutes || 0);
        // form.setAttribute('team', team || 1);
        // form.setAttribute('cards', cards || 'none');

        // Update hidden input directly
        // const userIdInput = form.querySelector('input[name="userId"]');
        if (userIdInput) userIdInput.value = userId;
    }

    // Initialize dropdown selection based on current winner
    document.addEventListener('DOMContentLoaded', function () {
        const currentWinner = ${event.win_team};
        if (currentWinner === 1 || currentWinner === 2) {
            // Set hidden input value
            document.getElementById('winner').value = currentWinner;

            // Update dropdown button text
            const buttonText = currentWinner === 1 ? 'Team 1' : 'Team 2';
            document.getElementById('dropdownButton').innerText = buttonText;

            const updateWinnerBtn = document.getElementById('submitUpdateWinner');
            if (updateWinnerBtn) {
                updateWinnerBtn.removeAttribute('disabled');
                updateWinnerBtn.classList.add('uk-button-primary');
            }
        }
        else{

        }
    });

    // Add event listeners to each dropdown option.
    document.querySelectorAll('.dropdown-option').forEach(function (option) {
        option.addEventListener('click', function (event) {
            event.preventDefault();
            // Retrieve the selected value from the data attribute.
            // Update the hidden field with the selected value.
            document.getElementById('winner').value = this.getAttribute('data-value');
            // Optionally, update the button text for user feedback.
            document.getElementById('dropdownButton').innerText = this.textContent;
            // Check if elements exist before modifying them
            const updateWinnerBtn = document.getElementById('submitUpdateWinner');
            const saveWinnerBtn = document.getElementById('submitSaveWinner');

            if (updateWinnerBtn) {
                updateWinnerBtn.removeAttribute('disabled');
                updateWinnerBtn.classList.add('uk-button-primary');
            }

            if (saveWinnerBtn) {
                saveWinnerBtn.removeAttribute('disabled');
                saveWinnerBtn.classList.add('uk-button-primary');
            }
        });
    });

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
        }<c:if test="${!loop.last}">, </c:if>
        </c:forEach>
    };
</script>
