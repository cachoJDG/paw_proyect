<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<html>
<head>
    <title>Sports Sessions</title>
    <link rel="stylesheet" href="<c:url value='${pageContext.request.contextPath}/css/allSessions.css'/>" />
</head>
<body>
<header>
    <h1>🏆 Available Sports Sessions 🏆</h1>
</header>

<div class="container">
    <button class="create-session-btn" onclick="window.location.href='<c:url value='/session/create' />'">+ Create New Session</button>
    <div class="sessions-grid">
        <c:forEach var="session" items="${sessions}">
            <div class="session-card">
                <h2>${session.session.sport}</h2>
                <p class="desc">${session.session.description}</p>
                <div class="session-details">
                    <p><strong>📍 Location:</strong> ${session.session.location}</p>
                    <p><strong>👥 Max Players:</strong> ${session.session.max_players}</p>
                    <p><strong>🕒 Date Created:</strong> ${session.session.date_created}</p>
                </div>
                <p class="creator">Created by: <span>${session.creator.username}</span></p>
                <form action="<c:url value='/session/join/${session.session.s_id}' />" method="post">
                    <button type="submit" class="join-btn">Join</button>
                </form>
            </div>
        </c:forEach>
    </div>
</div>

<footer>
    <p>&copy; 2024 Sports Sessions</p>
</footer>
</body>
</html>