<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<html>
<head>
    <title><spring:message code="resetpassword.title" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css

"/>
</head>
<body>
<div class="uk-container uk-flex uk-flex-middle uk-flex-center" style="height:100vh;">
    <div class="uk-card uk-card-body uk-width-large">
        <h2 class="uk-card-title uk-text-center">
            <spring:message code="resetpassword.title" />
        </h2>
        <c:url value="/changePassword" var="resetPath"/>
        <form:form action="${resetPath}" method="post" class="uk-form-stacked">
            <div class="uk-margin">
                <label class="uk-form-label">
                    <spring:message code="login.form.email"/>
                <div class="uk-form-controls">
                    <input class="uk-input" type="email" name="email" required
                           placeholder="<spring:message code='login.form.hint.email'/>"/>
                </div>
                </label>
            </div>
            <div class="uk-margin uk-text-center">
                <button type="submit" class="uk-button uk-button-primary">
                    <spring:message code="resetpassword.submit"/>
                </button>
            </div>
        </form:form>
        <c:if test="${not empty error}">
            <div class="uk-alert-danger" uk-alert>
                <p>${error}</p>
            </div>
        </c:if>
        <c:if test="${not empty message}">
            <div class="uk-alert-success" uk-alert id="success-notification">
                <p>${message}</p>
                <p>
                    You will be redirected in
                    <span id="countdown" data-redirect="${pageContext.request.contextPath}/login">10</span>
                    seconds...
                </p>            </div>
        </c:if>
    </div>
    <script src="${pageContext.request.contextPath}/js/resetPassword.js"></script>
</div>
</body>
</html>