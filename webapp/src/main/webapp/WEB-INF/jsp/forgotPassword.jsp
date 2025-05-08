<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>


<html class="background-color">
<head>
    <jsp:include page="/WEB-INF/fragments/head.jsp"/>
    <!-- UIKit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/css/uikit.min.css"/>
    <!-- Estilos personalizados -->
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Login&Register/login.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <title><spring:message code="login.title"/></title>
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
            <spring:message code="resetpassword.title"/>
        </h2>
        <form id="resetForm" action="${pageContext.request.contextPath}/verify/changePassword" method="post" class="uk-form-stacked">
            <div class="uk-margin">
                <label class="uk-form-label">
                    <spring:message code="login.form.email"/>
                </label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: mail"></span>
                        <spring:message var="userHint" code="login.form.hint.email"/>
                    <input class="uk-input custom-focus" type="email" name="email" required
                           placeholder="${userHint}"/>
                    </div>
                </div>
            </div>
            <div class="uk-margin uk-text-center">
                <button type="submit" class="uk-button uk-button-primary">
                    <spring:message code="resetpassword.submit"/>
                </button>
            </div>
            <div class="uk-text-center uk-margin-top">
                <a href="${pageContext.request.contextPath}/login" class="uk-button uk-button-default">
                    <spring:message code="verification.login"/>
                </a>
            </div>
        </form>
    </div>
</div>
<div id="emailSentModal" class="uk-flex-top" uk-modal>
    <div class="uk-modal-dialog uk-modal-body uk-margin-auto-vertical">
        <h2 class="uk-modal-title"><spring:message code="resetpassword.modal.title"/></h2>
        <p><spring:message code="resetpassword.modal.text"/></p>
        <div class="uk-text-center uk-margin-top">
            <div uk-spinner="ratio: 2"></div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.19/dist/js/uikit-icons.min.js"></script>
<script src="${pageContext.request.contextPath}/js/resetPassword.js"></script>
</body>
</html>