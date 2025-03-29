

<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
  <link rel="stylesheet" href="<c:url value="${pageContext.request.contextPath}/css/main.css"/>" />
</head>
<body>
<h2><spring:message code="login.title"/> </h2>

<c:url value="/login" var="postPath"/>
<form:form modelAttribute="loginForm" action="${postPath}" method="post">
  <div>
    <form:label path="username">
      <spring:message code="login.form.username"/>
    </form:label>
    <form:input  path="username" type="text" />
    <form:errors path="username" cssClass="formError" element="p"/>
  </div>
  <div>
    <input type="submit" value="Login!"/>
  </div>
</form:form>
</body>
</html>