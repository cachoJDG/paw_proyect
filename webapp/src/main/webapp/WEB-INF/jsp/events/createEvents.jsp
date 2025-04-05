<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
    <title>Create Event</title>
    <!--<link rel="stylesheet" href="c:url value='{pageContext.request.contextPath}/css/createEvent.css'/>" /> -->
</head>
<body>
<h2><spring:message code="event.create.title"/> </h2>
<h4><spring:message code="event.create.subtitle"/></h4>
<c:url value="/session/${sessionId}/events/create" var="postPath"/>
<form:form modelAttribute="eventCreateForm" action="${postPath}" method="post">

    <div>
    <form:label path="location">
        <spring:message code="event.create.form.location"/> </form:label>
    <form:input type="text" path="location" />
    <form:errors path="location" cssClass="formError" element="p"/>
    </div>

    <div>
        <form:label path="scheduledAt">
            <spring:message code="event.create.form.date"/> </form:label>
        <form:input type="text" path="scheduledAt" />
        <form:errors path="scheduledAt" cssClass="formError" element="p"/>
    </div>
    <div>
        <form:label path="max_participants">
            <spring:message code="event.create.form.max_people"/> </form:label>
        <form:input type="text" path="max_participants" />
        <form:errors path="max_participants" cssClass="formError" element="p"/>
    </div>
    <div>
        <input type="submit" value="<spring:message code="event.create.form.submit"/>" />
    </div>
</form:form>
</body>
</html>
