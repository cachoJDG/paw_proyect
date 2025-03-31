<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
  <link rel="stylesheet" href="<c:url value="${pageContext.request.contextPath}/css/main.css"/>" />
</head>
<body>
<h2><spring:message code="session.create.title"/> </h2>
<h4><spring:message code="session.create.subtitle"/></h4>
<c:url value="/session/create" var="postPath"/>
<form:form modelAttribute="sessionCreateForm" action="${postPath}" method="post">
  <div>
    <form:label path="sport">
      <spring:message code="session.create.form.sport"/>
    </form:label>
    <form:input  path="sport" type="text" />
    <form:errors path="sport" cssClass="formError" element="p"/>
  </div>
  <div>
    <form:label path="description">
      <spring:message code="session.create.form.description"/> </form:label>
    <form:input type="text" path="description" />
    <form:errors path="description" cssClass="formError" element="p"/>
  </div>
  <div>
    <form:label path="location">
      <spring:message code="session.create.form.location"/> </form:label>
    <form:input type="text" path="location"/>
    <form:errors path="location" cssClass="formError" element="p"/>
  </div>
  <div>
    <form:label path="maxPlayers">
      <spring:message code="session.create.form.maxplayers"/> </form:label>
    <form:input type="text" path="maxPlayers"/>
    <form:errors path="maxPlayers" cssClass="formError" element="p"/>
  </div>
  <div>
    <input type="submit" value="<spring:message code="session.create.form.submit"/>" />
  </div>
</form:form>
</body>
</html>