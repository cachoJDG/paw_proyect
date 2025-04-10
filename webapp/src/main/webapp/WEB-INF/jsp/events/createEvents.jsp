<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
    <title><spring:message code="event.create.title" /></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/allEvents.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/createEvent.css" />
</head>
<body>
<div class="container">
    <div class="form-card">
        <h2><spring:message code="event.create.title" /></h2>
        <h4><spring:message code="event.create.subtitle" /></h4>

        <c:if test="${not empty errorMessage}">
            <div class="error-message">${errorMessage}</div>
        </c:if>

        <c:url value="/session/${sessionId}/events/create" var="postPath" />
        <form:form modelAttribute="eventCreateForm" action="${postPath}" method="post">

            <div class="form-group">
                <form:label path="location">
                    <spring:message code="event.create.form.location" />
                </form:label>
                <form:input type="text" path="location" />
                <form:errors path="location" cssClass="formError" element="p" />
            </div>

            <div class="form-group">
                <form:label path="scheduledAt">
                    <spring:message code="event.create.form.date" />
                </form:label>
                <form:input type="datetime-local" path="scheduledAt" />
                <form:errors path="scheduledAt" cssClass="formError" element="p" />
                <small>Formato: YYYY-MM-DDThh:mm</small>
            </div>

            <div class="form-group">
                <form:label path="max_participants">
                    <spring:message code="event.create.form.max_people" />
                </form:label>
                <form:input type="number" path="max_participants"/>
                <form:errors path="max_participants" cssClass="formError" element="p" />
            </div>

            <div class="form-group center-submit">
                <input type="submit" value="<spring:message code='event.create.form.submit' />" />
            </div>
        </form:form>
    </div>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const maxPlayersInput = document.querySelector('input[name="max_participants"]');

        // Prevent form submission with empty value
        document.querySelector('form').addEventListener('submit', function() {
            if (!maxPlayersInput.value || maxPlayersInput.value.trim() === '') {
                maxPlayersInput.value = '0';
            }
        });
    });
</script>
</body>
</html>
