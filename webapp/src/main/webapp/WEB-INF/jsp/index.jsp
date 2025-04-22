<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title><spring:message code="index.title"/></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />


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
            <span><spring:message code="index.title"/></span>
        </h1>
    </div>
</header>

<section class="hero">
    <div class="overlay"></div>
    <div class="hero-content">
        <img src="<c:url value='/images/logo.png'/>" alt="logo" class="hero-logo"/>
        <h1><spring:message code="index.cheer"/></h1>
        <p><spring:message code="index.poscheer"/></p>
        <div class="hero-buttons">
            <a href="${pageContext.request.contextPath}/session/" class="btn-primary"><spring:message code="index.login"/></a>
            <a href="${pageContext.request.contextPath}/register" class="btn-secondary"><spring:message code="index.signup"/></a>
        </div>
    </div>
</section>

<footer>
    <p><spring:message code="index.footer"/></p>
</footer>

</body>
</html>
