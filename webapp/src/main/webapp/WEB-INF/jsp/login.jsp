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
            <spring:message code="login.title"/>
        </h2>

        <c:url var="loginUrl" value="/login"/>
        <form action="${loginUrl}" method="post" class="uk-form-stacked">
            <div class="uk-margin">
                <label class="uk-form-label">
                    <spring:message code="login.form.email"/>
                </label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: mail"></span>
                        <spring:message var="userHint" code="login.form.hint.email"/>
                        <input class="uk-input custom-focus" type="email" name="username" placeholder="${userHint}"
                               required>
                    </div>
                </div>
            </div>

            <div class="uk-margin">
                <label class="uk-form-label">
                    <spring:message code="login.form.password"/>
                </label>
                <div class="uk-form-controls">
                    <div class="uk-inline uk-width-1-1">
                        <span class="uk-form-icon" uk-icon="icon: lock"></span>
                        <spring:message var="passwordHint" code="login.form.hint.password"/>
                        <input class="uk-input custom-focus" type="password" id="password" name="password"
                               placeholder="${passwordHint}" required>
                        <a class="uk-form-icon uk-form-icon-flip" href="#" uk-icon="icon: eye"
                           onclick="togglePassword(this, 'password'); return false;"></a>
                    </div>
                </div>
            </div>

            <div class="uk-margin">
                <label class="uk-flex uk-flex-middle">
                    <input class="uk-checkbox uk-margin-small-right custom-focus" type="checkbox" name="rememberme">
                    <spring:message code="login.form.rememberme"/>
                </label>
            </div>

            <div class="uk-margin uk-text-center">
                <spring:message var="loginSub" code="login.title"/>
                <button type="submit" class="uk-button primary-color on-primary-color uk-width-1-1">${loginSub}</button>
            </div>
        </form>

            <c:if test="${not empty error}">
                <c:choose>
                    <c:when test="${error == 'badcredentials'}">
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.loginError.badCredentials"/></p>
                        </div>
                    </c:when>
                    <c:when test="${error == 'guest'}">
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.loginError.isGuest"/></p>
                        </div>
                    </c:when>
                    <c:when test="${error == 'notverified'}">
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.loginError.isNotVerified"/>
                            <form id="resendForm" action="${pageContext.request.contextPath}/verify/email/send" method="post" style="display:none;">
                                <input type="hidden" name="email" value="${email}"/>
                            </form>
                            <a href="#" onclick="document.getElementById('resendForm').submit(); return false;">
                                <spring:message code="login.form.loginError.isNotVerified.resend"/> <c:out value="${email}"/>
                            </a>
                        </div>
                    </c:when>
                    <c:when test="${error =='invalid_token'}">
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.token.expired"/></p>
                        </div>
                    </c:when>
                    <c:when test="${error =='invalid_mailToken'}">
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.token.incorrect"/></p>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="uk-alert-danger" uk-alert>
                            <p><spring:message code="login.form.loginError.badCredentials"/></p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </c:if>

            <div class="uk-text-center uk-margin-top">
                <spring:message code="login.form.noaccount"/>
                <a href="${pageContext.request.contextPath}/register" class="text-primary-color">
                    <spring:message code="login.form.register"/>
                </a>
            </div>
            <div class="uk-text-center uk-margin-top">
                <spring:message code="login.form.forgotpassword"/>
                <a href="${pageContext.request.contextPath}/changePassword" class="text-primary-color">
                    <spring:message code="login.form.changePassword"/>
                </a>
            </div>
          <div class="uk-text-center uk-margin-top">
            <spring:message code="login.form.continue.browsing"/>
            <a href="${pageContext.request.contextPath}/" class="text-primary-color">
              <spring:message code="login.form.go.home"/></a>
          </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/js/login.js"></script>
</body>
</html>