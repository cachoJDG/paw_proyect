<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>SportTrack&Meet</title>

    <!-- Google Fonts -->
    <link href="https://fonts.googleapis.com/css2?family=Oswald:wght@500;700&display=swap" rel="stylesheet">

    <!-- Custom CSS -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/index.css" />

    <!-- UIkit -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>
<body>

<header class="compact-header">
    <div class="uk-container uk-text-center">
        <h1 class="uk-heading-line uk-text-bold uk-light">
            <span>SportTrack&Meet</span>
        </h1>
    </div>
</header>

<section class="hero">
    <div class="overlay"></div>
    <div class="hero-content">
        <img src="<c:url value='/images/logo.png'/>" alt="logo" class="hero-logo"/>
        <h1>Level Up Your Game</h1>
        <p>Join the top sports community. Track your stats, find teammates, and compete with the best.</p>
        <div class="hero-buttons">
            <a href="${pageContext.request.contextPath}/session/" class="btn-primary">Log In</a>
            <a href="${pageContext.request.contextPath}/register" class="btn-secondary">Sign Up</a>
        </div>
    </div>
</section>

<footer>
    <p>© 2025 SportTrack&Meet - All rights reserved.</p>
</footer>

</body>
</html>
