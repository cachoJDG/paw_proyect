<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
  <title><spring:message code="login.title" /></title>
  <jsp:include page="/WEB-INF/fragments/head.jsp" />
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/forms.css" />
</head>
<body>

<div class="form-container">
  <h2 class="form-title"><spring:message code="login.title"/></h2>

  <c:url value="/login" var="postPath"/>
  <form:form modelAttribute="loginForm" action="${postPath}" method="post">

    <form:errors cssClass="form-error global-error" element="div"/>

    <div class="form-group">
      <form:label path="username" cssClass="form-label" for="username">
        <spring:message code="login.form.email"/>
      </form:label>
      <spring:message var="userHint" code="login.form.hint.email"/>
      <form:input path="username" id="username" cssClass="form-input" placeholder="${userHint}"/>
      <form:errors path="username" cssClass="form-error" element="div"/>
    </div>

    <div class="form-group">
      <form:label path="password" cssClass="form-label" for="password">
        <spring:message code="login.form.password"/>
      </form:label>
      <form:password path="password" id="password" cssClass="form-input"/>
      <form:errors path="password" cssClass="form-error" element="div"/>
    </div>

    <div class="form-group">
      <form:label path="rememberme" cssClass="form-label" for="rememberme">
        <spring:message code="login.form.rememberme"/>
      </form:label>
      <form:checkbox path="rememberme" id="rememberme" cssClass="form-input"/>
    </div>

    <div class="form-submit-highlight">
      <spring:message var="loginSub" code="login.title"/>
      <input type="submit" value="${loginSub}" class="btn-submit"/>
    </div>
  </form:form>
</div>

</body>
</html>
