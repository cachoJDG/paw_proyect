<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
TODO: Si esta página está en
<head>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <title>Session Stats</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/SessionStats.css" /> <!-- replace with your real path -->
</head>
<body>
<header>
    Session Stats
</header>

<div class="container">
    <h2 class="stats-title">Stats for Session ID: ${sessionId}</h2>

    <c:choose>
        <c:when test="${not empty emailStatsMap}">
            <div class="stats-table-wrapper">
                <table class="stats-table">
                    <thead>
                    <tr>
                        <th>Player</th>
                        <th>Goals</th>
                        <th>Assists</th>
                        <th>Yellow Cards</th>
                        <th>Red Cards</th>
                        <th>Wins</th>
                        <th>Defeats</th>
                        <th>WinRate (%)</th>
                        <th>Participations</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="stat" items="${emailStatsMap}">
                        <tr>
                            <td>${stat.key}</td>
                            <td>${stat.value.goals}</td>
                            <td>${stat.value.assists}</td>
                            <td>${stat.value.yellow_cards}</td>
                            <td>${stat.value.red_cards}</td>
                            <td>${stat.value.wins}</td>
                            <td>${stat.value.defeats}</td>
                            <td>${stat.value.winrate}</td>
                            <td>${stat.value.participations}</td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <p>No stats found for this session.</p>
        </c:otherwise>
    </c:choose>
</div>
</body>
</html>
