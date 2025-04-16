<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title><spring:message code="events.title" /></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />

    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/tennisMatch.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css" />

</head>
<body>
<a href="<c:url value='/session/${sessionId}/events/' />" class="floating-button">
    <span uk-icon="icon: arrow-left; ratio: 1.5"></span>
</a><section class="players-section">
    <h2>Players</h2>
    <div class="players-container">
        <div class="player-card" id="player1">
            <div class="player-image">
                <img src="Foto de perfil" alt="Player 1">
            </div>
            <div class="player-info">
                <h3><c:out value="${peopleWithStats.match.u_id} ${peopleWithStats.user.lastName}"/></h3>
            </div>
        </div>

        <div class="vs-indicator">VS</div>

        <div class="player-card" id="player2">
            <div class="player-image">
                <img src="Foto del perfil" alt="Player 2">
            </div>
            <div class="player-info">
                <h3>Nombre del jugador 2</h3>
            </div>
        </div>
    </div>
</section>

<section class="match-form-section">
    <h2>Record Match Result</h2>
    <form id="matchForm">
        <div class="sets-container">
            <h3>Sets</h3>
            <div class="set">
                <div class="set-header">
                    <span>Set 1</span>
                </div>
                <div class="set-scores">
                    <div class="player-score">
                        <label for="p1-score">Games nombre 1</label>
                        <input type="number" id="p1-score" min="0" max="7" class="p1-score" required>
                    </div>
                    <div class="player-score">
                        <label for="p2-score">Games nombre 2</label>
                        <input type="number" id="p2-score" min="0" max="7" class="p2-score" required>
                    </div>
                </div>
            </div>

            <div id="sets-container">
                <!-- Additional sets will be added here -->
            </div>

            <button type="button" id="addSetBtn">+ Add Set</button>
        </div>
        <div class="form-buttons">
            <button type="button" id="cancelFormBtn" class="cancel-btn">Cancel</button>
            <button type="submit" class="submit-btn">Save Match Result</button>
        </div>
    </form>
</section>
</body>
