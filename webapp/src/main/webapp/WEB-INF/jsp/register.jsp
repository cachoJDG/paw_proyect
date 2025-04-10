<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
    <title><spring:message code="register.title"/></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/forms.css" />
</head>
<body>

<div class="form-container">
    <h2 class="form-title"><spring:message code="register.title"/></h2>
    <p style="text-align:center; margin-bottom: 30px;">
        <spring:message code="register.subtitle"/>
    </p>

    <c:url value="/register" var="postPath"/>
    <form:form modelAttribute="registerForm" action="${postPath}" method="post">

        <form:errors cssClass="form-error global-error" element="div"/>

        <div class="form-group">
            <form:label path="username" cssClass="form-label">
                <spring:message code="register.form.email"/>
            </form:label>
            <spring:message var="userHint" code="register.form.hint.email"/>
            <form:input path="username" cssClass="form-input" placeholder="${userHint}"/>
            <form:errors path="username" cssClass="form-error" element="div"/>
        </div>

<%--        <div class="form-group">--%>
<%--            <form:label path="password" cssClass="form-label">--%>
<%--                <spring:message code="register.form.password"/>--%>
<%--            </form:label>--%>
<%--            <form:password path="password" cssClass="form-input"/>--%>
<%--            <form:errors path="password" cssClass="form-error" element="div"/>--%>
<%--        </div>--%>

<%--        <div class="form-group">--%>
<%--            <form:label path="repeatPassword" cssClass="form-label">--%>
<%--                <spring:message code="register.form.repeatpassword"/>--%>
<%--            </form:label>--%>
<%--            <form:password path="repeatPassword" cssClass="form-input"/>--%>
<%--            <form:errors path="repeatPassword" cssClass="form-error" element="div"/>--%>
<%--        </div>--%>

        <div class="form-submit-highlight">
            <input type="submit" value="<spring:message code='register.form.submit'/>" class="btn-submit"/>
        </div>

    </form:form>

    <div class="form-back-links">
        <c:url value="/login" var="registerUrl" />
        <a href="${registerUrl}" class="form-btn-back">
            ← <spring:message code="login.back.register" />
        </a>

        <c:url value="/" var="indexUrl" />
        <a href="${indexUrl}" class="form-btn-back">
            → <spring:message code="login.back.index"  />
        </a>
    </div>

</div>

</body>
</html>
