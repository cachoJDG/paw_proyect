<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html class="background-color">
<head>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <!-- UIKit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/css/uikit.min.css"/>
    <!-- UIKit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit-icons.min.js"></script>
    <!-- Estilos personalizados -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Login&Register/login.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <title><spring:message code="join.email.title" text="Join Group"/></title>
</head>

<body>
<!-- Emojis deportivos decorativos -->
<div class="sport-emoji emoji-1">🎾</div>
<div class="sport-emoji emoji-2">⚽</div>
<div class="sport-emoji emoji-3">🏀</div>
<div class="sport-emoji emoji-4">🏐</div>
<div class="sport-emoji emoji-5">🏉</div>
<div class="sport-emoji emoji-6">⚾</div>
<div class="sport-emoji emoji-7">🏓</div>

<div class="uk-container uk-height-1-1 uk-flex uk-flex-middle uk-flex-center">
    <div class="uk-card uk-card-body uk-width-large login-card">
        <h2 class="uk-card-title uk-text-center uk-margin-medium-bottom text-primary-color">
            <spring:message code="join.email.title"/>
        </h2>

        <div class="uk-text-center uk-margin-medium-bottom">
            <p class="uk-text-lead">
                <spring:message code="join.email.message" text=""/>
            </p>
        </div>

        <form action="${pageContext.request.contextPath}/session/${sessionId}/join-from-email/${loggedUser.uId}" method="post" class="uk-form-stacked">
            <div class="uk-margin uk-text-center">
                <button type="submit" class="uk-button primary-color on-primary-color uk-width-1-1">
                    <spring:message code="join.email.accept" text="Accept Invitation"/>
                </button>
            </div>
        </form>

        <div class="uk-text-center uk-margin-top">
            <spring:message code="join.email.cancel" text="Not interested?"/>
            <a href="${pageContext.request.contextPath}/" class="text-primary-color">
                <spring:message code="login.form.go.home" text="Go to homepage"/>
            </a>
        </div>
    </div>
</div>
</body>
</html>