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
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>

    <link rel="stylesheet" href="<c:url value='/css/global.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>"/>

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

    <style>
        .button-container {
            display: flex;
            justify-content: center;
            gap: 15px;
            margin: 20px 0;
        }

        .details-btn {
            padding: 10px 20px;
            border-radius: 4px;
            cursor: pointer;
            font-weight: bold;
            border: none;
            transition: all 0.3s ease;
        }

        .assign-btn {
            background-color: #f0f0f0;
            color: #333;
        }

        .assign-btn:hover {
            background-color: #e0e0e0;
        }

        .save-btn {
            background-color: #e8f5e9;
            color: #2e7d32;
        }

        .save-btn:hover {
            background-color: #c8e6c9;
        }

        .loading-overlay {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            height: 100%;
            background-color: rgba(255, 255, 255, 0.8);
            display: flex;
            justify-content: center;
            align-items: center;
            z-index: 1000;
            visibility: hidden;
            opacity: 0;
            transition: visibility 0s, opacity 0.3s;
        }

        .loading-spinner {
            width: 50px;
            height: 50px;
            border: 5px solid #f3f3f3;
            border-top: 5px solid #3498db;
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        .team-view {
            display: block;
            transition: opacity 0.3s ease;
        }

        .team-view.hidden {
            display: none;
        }

        .toggle-btn {
            background-color: #e3f2fd;
            color: #1565c0;
        }

        .toggle-btn:hover {
            background-color: #bbdefb;
        }

        .toggle-btn.active {
            background-color: #1565c0;
            color: white;
        }

        .apply-btn {
            background-color: #1b264f;
            color: white;
        }

        .apply-btn:hover {
            background-color: #4caf50;
        }

        .notification {
            position: fixed;
            top: 20px;
            right: 20px;
            padding: 15px 20px;
            background-color: #4caf50;
            color: white;
            border-radius: 4px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.2);
            transform: translateY(-100px);
            opacity: 0;
            transition: transform 0.3s, opacity 0.3s;
            z-index: 1001;
        }

        .notification.show {
            transform: translateY(0);
            opacity: 1;
        }
    </style>
</head>
<body>

<l:header user="${loggedUser}" />
<div style="height: 50px;"></div>

<div class="container">

    <c:if test="${param.error == 'participant.limit'}">
        <div id="js-limit-alert"
             class="uk-alert-danger"
             uk-alert>
            <a class="uk-alert-close" uk-close></a>
            <p>
                <spring:message code="event.assign.participants.limit.exceeded"
                                arguments="${maxParticipants}"/>
            </p>
        </div>
        <script>
            // cierra la alerta automáticamente a los 3s
            setTimeout(() => {
                const alert = document.getElementById('js-limit-alert');
                if (alert) UIkit.alert(alert).close();
            }, 3000);
        </script>
    </c:if>

    <c:url var="sessionsUrl" value="/session/${sessionId}/events/" />

    <div class="back-button-container">
        <a href="${sessionsUrl}"
           class="back-button">
            <span uk-icon="icon: arrow-left"></span>
        </a>
        <h1 class="session-title uk-margin-auto">
            <c:out value="${s_name}"/>
        </h1>
    </div>

    <button
            type="button"
            class="uk-icon-button uk-button-primary uk-position-fixed uk-position-bottom-right uk-margin-medium-right uk-margin-medium-bottom uk-box-shadow-large"
            style="width: 56px; height: 56px; border-radius: 50%; background-color: #1e87f0; display: flex; align-items: center; justify-content: center; transition: transform 0.2s ease, background-color 0.2s ease;"
            onmouseover="this.style.transform='scale(1.1)'; this.style.backgroundColor='#0f7ae5';"
            onmouseout="this.style.transform='scale(1)'; this.style.backgroundColor='#1e87f0';"
            uk-icon="icon: plus; ratio: 1.2"
            uk-toggle="target: #addParticipantsModal"
            aria-label="Agregar participantes">
    </button>

    <!-- Improved Modal for Unassigned Participants -->
    <c:url value="${addParticipantsPath}" var="addParticipantsUrl"/>

    <div id="addParticipantsModal" uk-modal>
        <div class="uk-modal-dialog uk-modal-body">
                <h2 class="uk-modal-title">
                    <spring:message code="event.assign.participants.add.title"/>
                </h2>

            <form:form id="addParticipantsForm"
                       method="post"
                       action="${addParticipantsUrl}">
                <input type="hidden"
                       name="${_csrf.parameterName}"
                       value="${_csrf.token}"/>

                <div class="uk-height-medium uk-overflow-auto">
                    <ul class="uk-list uk-list-divider">
                        <c:forEach var="user" items="${notAssignedParticipants}">
                            <li class="participant-item">
                                <label class="uk-flex uk-flex-middle">
                                    <input type="checkbox"
                                           name="newParticipants"
                                           value="${user.u_id}"
                                           class="uk-checkbox uk-margin-small-right"/>
                                    <span><c:out value="${user.mail}"/></span>
                                </label>
                            </li>
                        </c:forEach>
                        <c:if test="${empty notAssignedParticipants}">
                            <li class="no-participants">
                                <em><spring:message code="event.assign.participants.none"/></em>
                            </li>
                        </c:if>
                    </ul>
                </div>

                <div class="uk-margin-top uk-flex uk-flex-between">
                    <button type="button"
                            class="uk-modal-close uk-button uk-button-default">
                        <spring:message code="close"/>
                    </button>
                    <button type="button"
                            class="uk-button uk-button-primary"
                            onclick="addSelectedParticipants()">
                        <spring:message code="event.assign.participants.add.button"/>
                    </button>
                </div>
            </form:form>
        </div>
    </div>
    <div class="button-container">
        <button id="manualBtn" class="details-btn toggle-btn active" onclick="toggleView('manual')">
            <spring:message code="event.assign.teams.manual" />
        </button>
        <button id="autoBtn" class="details-btn toggle-btn" onclick="toggleView('auto')">
            <spring:message code="event.assign.teams.auto" />
        </button>
    </div>

    <!-- Manual Assignment View -->
    <div id="manualView" class="team-view">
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
    </div>

    <!-- Auto Assignment View -->
    <div id="autoView" class="team-view hidden">
        <div class="team-columns">
            <!-- Team 1 With Stats -->
            <div class="team team-a">
                <h2><spring:message code="event.form.stats.team.option.1"/></h2>
                <div id="team1WithStats" class="team-box">
                    <c:if test="${not empty team1WithStats}">
                        <c:forEach var="user" items="${team1WithStats}">
                            <div class="participant" data-id="${user.u_id}">
                                <span><c:out value="${user.mail}" /></span>
                            </div>
                        </c:forEach>
                    </c:if>
                </div>
            </div>

            <!-- Unassigned With Stats -->
            <div class="team unassigned">
                <h2><spring:message code="event.unassigned"/></h2>
                <div id="unassignedWithStats" class="team-box">
                    <c:if test="${not empty unasignedWithStats}">
                        <c:forEach var="user" items="${unasignedWithStats}">
                            <div class="participant" data-id="${user.u_id}">
                                <span><c:out value="${user.mail}" /></span>
                            </div>
                        </c:forEach>
                    </c:if>
                </div>
            </div>

            <!-- Team 2 With Stats -->
            <div class="team team-b">
                <h2><spring:message code="event.form.stats.team.option.2"/></h2>
                <div id="team2WithStats" class="team-box">
                    <c:if test="${not empty team2WithStats}">
                        <c:forEach var="user" items="${team2WithStats}">
                            <div class="participant" data-id="${user.u_id}">
                                <span><c:out value="${user.mail}" /></span>
                            </div>
                        </c:forEach>
                    </c:if>
                </div>
            </div>
        </div>

        <div class="button-container">
            <button id="applyAutoBtn" class="details-btn apply-btn" onclick="applyAutoAssignment()">
                <spring:message code="event.assign.teams.apply" />
            </button>
        </div>
    </div>

    <!-- Save Form -->
    <div id="saveContainer" class="button-container">
        <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath"/>
        <form:form id="saveForm" modelAttribute="assignments" method="post" action="${savePath}">
            <button type="button" onclick="saveTeams()" class="details-btn save-btn">
                ✅ <spring:message code="event.assign.teams.saveChanges"/>
            </button>
        </form:form>
    </div>
</div>

<!-- Loading Overlay -->
<div id="loadingOverlay" class="loading-overlay">
    <div class="loading-spinner"></div>
</div>

<!-- Notification -->
<div id="notification" class="notification">
    <spring:message code="event.assign.teams.applied" />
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

        // Clear previous inputs
        form.querySelectorAll("input[type='hidden']").forEach(el => el.remove());

        // Get participants from each team container
        const team1Container = document.getElementById("team1");
        const team2Container = document.getElementById("team2");
        const unassignedContainer = document.getElementById("unassigned");

        // Add team1 participants
        const team1Participants = team1Container.querySelectorAll(".participant");
        team1Participants.forEach(p => {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = "team1";
            input.value = p.dataset.id;
            form.appendChild(input);
        });

        // Add team2 participants
        const team2Participants = team2Container.querySelectorAll(".participant");
        team2Participants.forEach(p => {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = "team2";
            input.value = p.dataset.id;
            form.appendChild(input);
        });

        // Add unassigned participants
        const unassignedParticipants = unassignedContainer.querySelectorAll(".participant");
        unassignedParticipants.forEach(p => {
            const input = document.createElement("input");
            input.type = "hidden";
            input.name = "unasigned";  // Note: match the Java field name
            input.value = p.dataset.id;
            form.appendChild(input);
        });

        showLoading();
        form.submit();
    }

    function toggleView(view) {
        const manualView = document.getElementById('manualView');
        const autoView = document.getElementById('autoView');
        const manualBtn = document.getElementById('manualBtn');
        const autoBtn = document.getElementById('autoBtn');
        const saveContainer = document.getElementById('saveContainer');

        if (view === 'manual') {
            manualView.classList.remove('hidden');
            autoView.classList.add('hidden');
            manualBtn.classList.add('active');
            autoBtn.classList.remove('active');
            saveContainer.style.display = 'flex';
        } else {
            manualView.classList.add('hidden');
            autoView.classList.remove('hidden');
            manualBtn.classList.remove('active');
            autoBtn.classList.add('active');
            saveContainer.style.display = 'none';
        }
    }

    function applyAutoAssignment() {
        // Clear existing teams
        document.getElementById('team1').innerHTML = '';
        document.getElementById('team2').innerHTML = '';
        document.getElementById('unassigned').innerHTML = '';

        // Copy participants from auto assignment to manual assignment
        copyParticipants('team1WithStats', 'team1');
        copyParticipants('team2WithStats', 'team2');
        copyParticipants('unassignedWithStats', 'unassigned');

        // Switch to manual view
        toggleView('manual');

        // Show notification
        const notification = document.getElementById('notification');
        notification.classList.add('show');
        setTimeout(() => {
            notification.classList.remove('show');
        }, 3000);

        saveTeams();
    }

    function copyParticipants(sourceId, targetId) {
        const sourceContainer = document.getElementById(sourceId);
        const targetContainer = document.getElementById(targetId);

        if (!sourceContainer || !targetContainer) return;

        const participants = sourceContainer.querySelectorAll('.participant');
        participants.forEach(p => {
            const userId = p.dataset.id;
            const email = p.querySelector('span').textContent;

            const newParticipant = document.createElement('div');
            newParticipant.className = 'participant';
            newParticipant.dataset.id = userId;

            const span = document.createElement('span');
            span.textContent = email;

            const actions = document.createElement('div');
            actions.className = 'actions';

            if (targetId === 'team1') {
                actions.innerHTML = `
                    <button onclick="moveTo('team2', this)">2</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else if (targetId === 'team2') {
                actions.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('unassigned', this)">↩</button>`;
            } else {
                actions.innerHTML = `
                    <button onclick="moveTo('team1', this)">1</button>
                    <button onclick="moveTo('team2', this)">2</button>`;
            }

            newParticipant.appendChild(span);
            newParticipant.appendChild(actions);
            targetContainer.appendChild(newParticipant);
        });
    }

    function showLoading() {
        const overlay = document.getElementById('loadingOverlay');
        overlay.style.visibility = 'visible';
        overlay.style.opacity = '1';
    }

    // Hide loading overlay when page is fully loaded
    window.addEventListener('load', function() {
        const overlay = document.getElementById('loadingOverlay');
        overlay.style.visibility = 'hidden';
        overlay.style.opacity = '0';
    });


    function filterParticipants() {
        const searchInput = document.getElementById('participantSearch');
        const filter = searchInput.value.toLowerCase();
        const participantItems = document.querySelectorAll('.participant-item');

        participantItems.forEach(item => {
            const email = item.querySelector('.participant-email').textContent.toLowerCase();
            if (email.includes(filter)) {
                item.style.display = '';
            } else {
                item.style.display = 'none';
            }
        });

        // Show/hide "no participants" message
        const noParticipantsItem = document.querySelector('.no-participants');
        if (noParticipantsItem) {
            const visibleItems = Array.from(participantItems).filter(item => item.style.display !== 'none');
            noParticipantsItem.style.display = visibleItems.length === 0 ? '' : 'none';
        }
    }

    // Add selected participants to the event
    function addSelectedParticipants() {
        const form = document.getElementById('addParticipantsForm');
        // ¿Algún checked?
        const checked = form.querySelectorAll('input[name="newParticipants"]:checked');
        if (checked.length === 0) {
            UIkit.notification({
                message: '<spring:message code="event.assign.participants.none.selected"/>',
                status: 'warning',
                pos: 'top-center',
                timeout: 3000
            });
            return;
        }
        showLoading();
        form.submit();
    }

    // Hide loading overlay function
    function hideLoading() {
        const overlay = document.getElementById('loadingOverlay');
        overlay.style.visibility = 'hidden';
        overlay.style.opacity = '0';
    }
</script>
</body>
</html>