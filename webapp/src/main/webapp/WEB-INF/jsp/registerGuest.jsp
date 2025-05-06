<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<html class="background-color">

<head>
    <title>
        <spring:message code="register.title" />
    </title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <!-- UIKit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/css/uikit.min.css" />
    <!-- UIKit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit-icons.min.js"></script>
    <!-- Estilos personalizados -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Login&Register/login.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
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
    <div class="form-container">
        <h2 class="form-title text-primary-color">
            <spring:message code="register.guest.title" />
        </h2>
        <p style="text-align:center; margin-bottom: 30px;">
            <spring:message code="register.guest.subtitle" />
        </p>

        <c:url value="/register/guest" var="postPath" />
        <form:form modelAttribute="registerForm" action="${postPath}" method="post">

            <form:errors cssClass="form-error global-error" element="div" />

            <!-- Hidden fields for userId and sessionId -->
            <form:hidden path="userId" value="${userId}"/>
            <form:hidden path="sessionId" value="${sessionId}" />
            <form:hidden path="email" value="${email}" />

            <div class="form-group">
                <label class="form-label">
                    <spring:message code="register.form.email" />
                </label>
                <div class="uk-inline uk-width-1-1">
                    <span class="uk-form-icon" uk-icon="icon: mail"></span>
                    <div class="form-input uk-input">
                        <c:out value="${email}"/>
                    </div>
                </div>
            </div>

            <div class="form-group">
                <form:label path="password.password" cssClass="form-label">
                    <spring:message code="register.form.password" />
                </form:label>
                <spring:message var="passwordHint" code="login.form.hint.password" />
                <div class="uk-inline uk-width-1-1">
                    <span class="uk-form-icon" uk-icon="icon: lock"></span>
                    <form:password path="password.password" cssClass="form-input uk-input"
                                   placeholder="${passwordHint}" />
                </div>
                <form:errors path="password.password" cssClass="form-error" element="div" />
            </div>
            <div class="form-group">
                <form:label path="password.repeatPassword" cssClass="form-label">
                    <spring:message code="login.form.hint.repeat.password" />
                </form:label>
                <div class="uk-inline uk-width-1-1">
                    <span class="uk-form-icon" uk-icon="icon: lock"></span>
                    <form:password path="password.repeatPassword" cssClass="form-input uk-input"
                                   placeholder="${passwordHint}" />
                </div>
                <form:errors path="password.repeatPassword" cssClass="form-error" element="div" />
            </div>

            <div class="form-submit-highlight">
                <button type="submit" class="uk-button primary-color on-primary-color uk-width-1-1">
                    <spring:message code='register.form.submit' />
                </button>
            </div>
        </form:form>
    </div>
</div>
</body>

</html>