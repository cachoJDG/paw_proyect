<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<html>
<head>
    <title><spring:message code="events.title" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/tennisMatch.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />

    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>

</head>
<body>
<l:header user="${loggedUser}" />
<a href="<c:url value='/session/${sessionId}/events/' />" class="floating-button">
    <span uk-icon="icon: arrow-left; ratio: 1.5"></span>
</a>

<section class="players-section">
    <h2><spring:message code="label.players"/></h2>
    <div class="players-container">
        <c:forEach items="${team1}" var="player1">
            <div class="player-card" id="player1">
                <div class="player-image">
                    <img src="<spring:url value='${pageContext.request.contextPath}/images/users/${player1.user.u_id}'/>"
                         alt="Fallback image"
                         style="width: 55px; height: 55px; border-radius: 50%; object-fit: cover; margin-right: 10px"
                         onerror="this.onerror=null; this.src='<spring:url value='${pageContext.request.contextPath}/images/logo.png' />';"/>
                </div>
                <div class="player-info">
                    <c:choose>
                        <c:when test="${ empty player1.user.firstName}">
                            <h3><c:out value="${player1.user.mail}"/></h3>
                        </c:when>
                        <c:otherwise>
                            <h3><c:out value="${player1.user.firstName} ${player1.user.lastName}"/></h3>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>

        <div class="vs-indicator"><spring:message code="label.vs"/></div>

        <c:forEach items="${team2}" var="player2">
            <div class="player-card" id="player2">
                <div class="player-image">
                    <img src="<spring:url value='${pageContext.request.contextPath}/images/users/${player2.user.u_id}'/>"
                         alt="Fallback image"
                         style="width: 55px; height: 55px; border-radius: 50%; object-fit: cover; margin-right: 10px"
                         onerror="this.onerror=null; this.src='<spring:url value='${pageContext.request.contextPath}/images/logo.png' />';"/>
                </div>
                <div class="player-info">
                    <c:choose>
                        <c:when test="${ empty player2.user.firstName}">
                            <h3><c:out value="${player2.user.mail}"/></h3>
                        </c:when>
                        <c:otherwise>
                            <h3><c:out value="${player2.user.firstName} ${player2.user.lastName}"/></h3>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </c:forEach>
    </div>
</section>

<c:url value="/session/${sessionId}/events/${eventId}/submitTennisStats" var="postPath"/>
<form:form modelAttribute="tStatsForm" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);">
    <section class="match-form-section">
        <h2><spring:message code="label.match.result"/></h2>
        <input type="hidden" id="isDoubles" value="${team1.size() > 1}" />

        <div class="sets-container">
            <h3><spring:message code="label.sets"/></h3>
            <div class="set">
                <div class="set-header">
                    <span><spring:message code="label.set1"/></span>
                </div>
                <div class="set-scores">
                    <div class="player-score">
                        <label><spring:message code="label.team1"/></label>
                        <c:forEach items="${team1}" var="player" varStatus="status">
                            <form:input path="userId[${status.index}]" type="hidden" value="${player.user.u_id}"/>
                        </c:forEach>
                        <form:input path="set1GamesWon[0]" type="number" min="0" max="7" class="p1-score"/>
                        <form:errors path="set1GamesWon[0]" cssClass="formError" element="p" />

                    </div>
                    <div class="player-score">
                        <label><spring:message code="label.team2"/></label>
                        <c:forEach items="${team2}" var="player" varStatus="status">
                            <form:input path="userId[${team1.size() + status.index}]" type="hidden" value="${player.user.u_id}"/>
                        </c:forEach>
                        <form:input path="set1GamesWon[1]" type="number" min="0" max="7" class="p2-score"/>
                        <form:errors path="set1GamesWon[1]" cssClass="formError" element="p" />
                    </div>
                </div>
            </div>

            <div class="set">
                <div class="set-header">
                    <span><spring:message code="label.set2"/></span>
                </div>
                <div class="set-scores">
                    <div class="player-score">
                        <label><spring:message code="label.team1"/></label>
                        <form:input path="set2GamesWon[0]" type="number" min="0" max="7" class="p1-score"/>
                        <form:errors path="set2GamesWon[0]" cssClass="formError" element="p" />
                    </div>
                    <div class="player-score">
                        <label><spring:message code="label.team2"/></label>
                        <form:input path="set2GamesWon[1]" type="number" min="0" max="7" class="p2-score"/>
                        <form:errors path="set2GamesWon[1]" cssClass="formError" element="p" />

                    </div>
                </div>
            </div>

            <div id="sets-container">
                <!-- Additional sets will be added here -->
            </div>

            <button type="button" id="addSetBtn">+ Add Set</button>

            <div class="stats-container">
                <h3><spring:message code="label.addstats"/></h3>
                <div class="stat-group">
                    <div class="stat">
                        <label><spring:message code="label.aces"/><spring:message code="label.team1"/></label>
                        <form:input path="aces[0]" type="number" min="0" max="35"/>
                        <form:errors path="aces[0]" cssClass="formError" element="p" />

                    </div>
                    <div class="stat">
                        <label><spring:message code="label.aces"/><spring:message code="label.team2"/></label>
                        <form:input path="aces[1]" type="number" min="0" max="35"/>
                        <form:errors path="aces[1]" cssClass="formError" element="p" />
                    </div>
                </div>
                <div class="stat-group">
                    <div class="stat">
                        <label><spring:message code="label.doblefaults"/><spring:message code="label.team1"/></label>
                        <form:input path="doubleFaults[0]" type="number" min="0" max="35"/>
                        <form:errors path="doubleFaults[0]" cssClass="formError" element="p" />
                    </div>
                    <div class="stat">
                        <label><spring:message code="label.doblefaults"/><spring:message code="label.team2"/></label>
                        <form:input path="doubleFaults[1]" type="number" min="0" max="35"/>
                        <form:errors path="doubleFaults[1]" cssClass="formError" element="p" />
                    </div>
                </div>
            </div>
        </div>

        <div class="form-buttons">
            <button type="button" id="cancelFormBtn" class="cancel-btn"><spring:message code="event.cancel"/></button>
            <button type="submit" class="submit-btn"><spring:message code="event.stats.saveMatch"/></button>
        </div>
    </section>
</form:form>

<script>
    let currentSet = 3;
    const maxSets = 5;
    const tStatsForm = {
        set1GamesWon: ${tStatsForm.set1GamesWon},
        set2GamesWon: ${tStatsForm.set2GamesWon},
        set3GamesWon: ${tStatsForm.set3GamesWon},
        set4GamesWon: ${tStatsForm.set4GamesWon},
        set5GamesWon: ${tStatsForm.set5GamesWon}
    };
    // Add more sets dynamically
    document.getElementById('addSetBtn').addEventListener('click', function () {
        if (currentSet <= maxSets) {
            const setsContainer = document.getElementById('sets-container');

            const setDiv = document.createElement('div');
            setDiv.className = 'set';

            const set1Value = tStatsForm[`set\${currentSet}GamesWon`] ? tStatsForm[`set\${currentSet}GamesWon`][0] : '';
            const set2Value = tStatsForm[`set\${currentSet}GamesWon`] ? tStatsForm[`set\${currentSet}GamesWon`][1] : '';
            console.log(set1Value);
            console.log(set2Value);
            setDiv.innerHTML = `
            <div class="set-header">
                <span>Set \${currentSet}</span>
            </div>
            <div class="set-scores">
                <div class="player-score">
                    <label>Team 1</label>
                    <input type="number" name="set\${currentSet}GamesWon[0]" min="0" max="7" class="p1-score" value="\${set1Value}" />
                    <p class="formError" id="error-set\${currentSet}-t1"></p>
                </div>
                <div class="player-score">
                    <label>Team 2</label>
                    <input type="number" name="set\${currentSet}GamesWon[1]" min="0" max="7" class="p2-score" value="\${set2Value}" />
                    <p class="formError" id="error-set\${currentSet}-t2"></p>
                </div>
            </div>
        `;

            setsContainer.appendChild(setDiv);
            currentSet++;

            if (currentSet > maxSets) {
                this.style.display = 'none';
            }
        }
    });

    // For doubles matches, automatically add team member data
    document.addEventListener('DOMContentLoaded', function () {
        const isDoubles = document.getElementById('isDoubles').value === 'true';

        if (isDoubles) {
            // The controller will handle team stats assignment
            console.log("Doubles match detected - same stats will be applied to teammates");
        }
    });

    function disableSubmitButton(form) {
        console.log("funciona el boton");
        const submitButton = form.querySelector('.submit-btn');
        if (submitButton) {
            submitButton.disabled = true;
        }
        return true;
    }
    document.getElementById('cancelFormBtn').addEventListener('click', function() {
        window.history.back();
    });
</script>
</body>
</html>