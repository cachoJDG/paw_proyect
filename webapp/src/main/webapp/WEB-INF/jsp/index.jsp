<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>SportTrack - Your Sports Community</title>
    <link href="https://fonts.googleapis.com/css2?family=Oswald:wght@300;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/main.css">
</head>
<body>

<header>
    <div class="logo">SportTrack&Meet</div>
    <nav>
        <ul>
            <li><a href="#">Home</a></li>
            <li><a href="#">How It Works</a></li>
            <li><a href="#">Login</a></li>
            <li><a href="#">About us</a></li>
            <li><a href="#" class="btn-register">Sign Up</a></li>
        </ul>
    </nav>
</header>

<section class="hero">
    <div class="hero-text">
        <h1>Improve your performance and find playing partners!</h1>
        <p>Track your progress, form teams, and challenge other athletes.</p>
        <a href="${pageContext.request.contextPath}/session/" class="btn-primary">Get Started</a>
    </div>
</section>

<section class="features">
    <div class="feature">
        <h2>📊 Track your performance</h2>
        <p>Record your workouts and matches to see your progress.</p>
    </div>
    <div class="feature">
        <h2>🤝 Find players</h2>
        <p>Connect with people who share your passion for sports.</p>
    </div>
    <div class="feature">
        <h2>🏆 Join tournaments</h2>
        <p>Participate in competitions and show your skills.</p>
    </div>
</section>

<footer>
    <p>© 2025 SportTrack&Meet - All rights reserved.</p>
</footer>

</body>
</html>
