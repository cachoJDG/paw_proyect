<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><spring:message code="resetPassword.title"/></title>
    <link rel="icon" type="image/x-icon" href="<c:url value='/images/logo.png' />" />
    <!-- UI Kit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/css/uikit.min.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <style>
        body {
            background-color: #f8f8f8;
            height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }
        .reset-card {
            max-width: 500px;
            width: 90%;
            border-radius: 8px;
            box-shadow: 0 5px 15px rgba(0, 0, 0, 0.08);
        }
        .form-header {
            text-align: center;
            margin-bottom: 30px;
        }
        .lock-icon {
            background-color: #f0f0f0;
            width: 80px;
            height: 80px;
            border-radius: 50%;
            display: flex;
            justify-content: center;
            align-items: center;
            margin: 0 auto 20px;
        }
        .password-requirements ul {
            padding-left: 20px;
        }
    </style>
</head>
<body>
<div class="reset-card uk-card uk-card-default uk-card-body uk-animation-slide-bottom-small">
    <div class="form-header">
        <div class="lock-icon">
            <span uk-icon="icon: lock; ratio: 2"></span>
        </div>
        <h2 class="uk-card-title text-primary-color"><spring:message code="resetPassword.title"/></h2>
        <p class="uk-text-meta text-primary-color"><spring:message code="resetPassword.subtitle"/></p>
    </div>

    <c:url value="/verify/changePassword/${requestId}/send" var="postPath" />
    <form:form modelAttribute="passwordForm" method="POST"
               action="${postPath}">
        <form:errors cssClass="form-error global-error" element="div" />
        <div class="uk-margin">
            <form:label class="uk-form-label" path="password" cssClass="form-label"><spring:message code="resetPassword.form.password"/></form:label>
            <div class="uk-form-controls">
                <div class="uk-inline uk-width-1-1">
                    <span class="uk-form-icon" uk-icon="icon: lock"></span>
                    <spring:message var="passwordHint" code="login.form.hint.password"/>
                    <form:password path="password" id="password" cssClass="uk-input" placeholder="${passwordHint}" required="required"/>
                    <a class="uk-form-icon uk-form-icon-flip" href="#" uk-icon="icon: eye"
                       onclick="togglePassword(this, 'password', 'confirm-password'); return false;"></a>
                </div>
                <form:errors path="password" cssClass="form-error" element="div" />
            </div>
        </div>

        <div class="uk-margin">
            <form:label class="uk-form-label" path="repeatPassword" cssClass="form-label"><spring:message code="resetPassword.form.repeatPassword"/> </form:label>
            <div class="uk-form-controls">
                <div class="uk-inline uk-width-1-1">
                    <span class="uk-form-icon" uk-icon="icon: lock"></span>
                    <spring:message var="passwordHint" code="login.form.hint.password"/>
                    <form:password path="repeatPassword" id="confirm-password" cssClass="uk-input" placeholder="${passwordHint}" required="required"/>
                </div>
                <form:errors path="repeatPassword" cssClass="form-error" element="div" />
            </div>
        </div>
        <div id="password-error" class="uk-alert-danger" style="display:none; margin-bottom:10px;"></div>
        <div class="uk-margin uk-flex uk-flex-center">
            <button class="uk-button on-primary-color primary-color primary-color-hover" type="submit"><spring:message code="resetPassword.change"/></button>
        </div>

        <div class="uk-text-center uk-margin">
            <a href="${pageContext.request.contextPath}/login" class="uk-link-text"><spring:message code="verification.login"/></a>
        </div>
    </form:form>
</div>

<!-- UI Kit JS -->
<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/js/uikit.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/uikit@3.16.26/dist/js/uikit-icons.min.js"></script>
<script src="${pageContext.request.contextPath}/js/resetPassword.js"></script>
<script src="${pageContext.request.contextPath}/js/register&login/register.js"></script>


</body>
</html>