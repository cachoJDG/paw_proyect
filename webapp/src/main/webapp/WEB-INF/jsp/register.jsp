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
                                <spring:message code="register.title" />
                            </h2>
                            <p style="text-align:center; margin-bottom: 30px;">
                                <spring:message code="register.subtitle" />
                            </p>

                            <c:url value="/register" var="postPath" />
                            <form:form modelAttribute="registerForm" action="${postPath}" method="post">

                                <c:if test="${not empty error}">
                                    <div class="uk-alert-danger" uk-alert>
                                        <spring:message code="${error}" />
                                    </div>
                                </c:if>
                                <form:errors cssClass="form-error global-error" element="div" />

                                <input type="hidden" name="sessionId" value="${param.sessionId}" />
                                <div class="form-group">
                                    <form:label path="username" cssClass="form-label">
                                        <spring:message code="register.form.email" />
                                    </form:label>
                                    <div class="uk-inline uk-width-1-1">
                                        <span class="uk-form-icon" uk-icon="icon: mail"></span>
                                        <spring:message var="userHint" code="register.form.hint.email" />
                                        <form:input path="username" cssClass="form-input uk-input"
                                                    placeholder="${userHint}" />
                                    </div>
                                    <form:errors path="username" cssClass="form-error" element="div" />
                                </div>

                                <!-- Nuevo campo: Nombre -->
                                <div class="form-group">
                                    <form:label path="firstName" cssClass="form-label">
                                        <spring:message code="register.form.firstName" />
                                    </form:label>
                                    <div class="uk-inline uk-width-1-1">
                                        <span class="uk-form-icon" uk-icon="icon: user"></span>
                                        <spring:message var="firstNameHint" code="register.form.hint.firstName" />
                                        <form:input path="firstName" cssClass="form-input uk-input"
                                                    placeholder="${firstNameHint}" />
                                    </div>
                                    <form:errors path="firstName" cssClass="form-error" element="div" />
                                </div>

                                <!-- Nuevo campo: Apellido -->
                                <div class="form-group">
                                    <form:label path="lastName" cssClass="form-label">
                                        <spring:message code="register.form.lastName" />
                                    </form:label>
                                    <div class="uk-inline uk-width-1-1">
                                        <span class="uk-form-icon" uk-icon="icon: user"></span>
                                        <spring:message var="lastNameHint" code="register.form.hint.lastName" />
                                        <form:input path="lastName" cssClass="form-input uk-input"
                                                    placeholder="${lastNameHint}" />
                                    </div>
                                    <form:errors path="lastName" cssClass="form-error" element="div" />
                                </div>

                                <div class="form-group">
                                    <form:label path="password" cssClass="form-label">
                                        <spring:message code="register.form.password" />
                                    </form:label>
                                    <spring:message var="passwordHint" code="login.form.hint.password" />
                                    <div class="uk-inline uk-width-1-1">
                                        <span class="uk-form-icon" uk-icon="icon: lock"></span>
                                        <form:password path="password" cssClass="form-input uk-input"
                                                       placeholder="${passwordHint}" />
                                        <a class="uk-form-icon uk-form-icon-flip" href="#" uk-icon="icon: eye"
                                           onclick="togglePassword(this, 'password', 'repeatPassword'); return false;"></a>
                                    </div>
                                    <form:errors path="password" cssClass="form-error" element="div" />
                                </div>
                                <div class="form-group">
                                    <spring:message var="passwordHint" code="login.form.hint.repeat.password" />
                                    <div class="uk-inline uk-width-1-1">
                                        <span class="uk-form-icon" uk-icon="icon: lock"></span>
                                        <form:password path="repeatPassword" cssClass="form-input uk-input"
                                                       placeholder="${passwordHint}" />
                                    </div>
                                    <form:errors path="repeatPassword" cssClass="form-error" element="div" />
                                </div>

                                <div class="form-submit-highlight">
                                    <button type="submit" class="uk-button primary-color on-primary-color uk-width-1-1">
                                        <spring:message code='register.form.submit' />
                                    </button>
                                </div>

                            </form:form>

                            <div class="form-back-links uk-text-center uk-margin-top">
                                <spring:message code="register.question" />
                                <c:url value="/login" var="loginUrl" />
                                <a href="${loginUrl}" class="text-primary-color">
                                    <spring:message code="register.back.login" />
                                </a>
                            </div>
                            <div class="form-back-links uk-text-center uk-margin-top">
                                <spring:message code="register.continue.browsing" />
                                <a href="${pageContext.request.contextPath}/" class="text-primary-color">
                                    <spring:message code="register.go.home" />
                                </a>
                            </div>

                        </div>
                    </div>

                    <script src="${pageContext.request.contextPath}/js/register&login/register.js"></script>
                </body>

                </html>