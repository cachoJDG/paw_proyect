<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Team Assignment and Result</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/eventMatch.css/>"/>
</head>
<body>
<div class="container">
    <h1>Team Assignment</h1>

    <div class="button-group">
        <button id="assignTeams">Randomly Assign Teams</button>
        <button id="clearTeams" class="secondary">Clear Teams</button>
    </div>

    <div class="teams-container">
        <div class="team">
            <div class="team-header">Team 1</div>
            <div id="team1" class="team-members">
                <div class="empty-message">Click "Randomly Assign Teams" to add</div>
            </div>
        </div>
        <div class="team">
            <div class="team-header">Team 2</div>
            <div id="team2" class="team-members">
                <div class="empty-message">Click "Randomly Assign Teams" to add</div>
            </div>
        </div>
    </div>
</div>
<div class="result-container">
    <h2>Match Result</h2>
    <div id="result" class="result-message">No result yet</div>
    <button id="submitResult" class="submit-btn">Submit Result</button>
</div>
</body>
</html>
