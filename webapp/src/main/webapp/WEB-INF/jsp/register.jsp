

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
    <link rel="stylesheet" href="<c:url value="${pageContext.request.contextPath}/css/main.css"/>" />
    <title>Register</title>
</head>
<body>
<h2><spring:message code="register.title"/> </h2>
<h4><spring:message code="register.subtitle"/></h4>
<c:url value="/register" var="postPath"/>
<form:form modelAttribute="registerForm" action="${postPath}" method="post">
    <div>
        <form:label path="username">
            <spring:message code="register.form.username"/>
        </form:label>
        <spring:message var="userHint" code="register.form.hint.username"/>
        <form:input  path="username" type="text" placeholder="${userHint}"/>
        <form:errors path="username" cssClass="formError" element="p"/>
    </div>
    <div>
        <form:label path="password">
            <spring:message code="register.form.password"/> </form:label>
        <form:input type="password" path="password" />
        <form:errors path="password" cssClass="formError" element="p"/>
    </div>
    <div>
        <form:label path="repeatPassword">
            <spring:message code="register.form.repeatpassword"/> </form:label>
        <form:input type="password" path="repeatPassword"/>
        <form:errors path="repeatPassword" cssClass="formError" element="p"/>
    </div>
    <div>
        <input type="submit" value="<spring:message code="register.form.submit"/>"/>
    </div>
</form:form>
</body>
</html>