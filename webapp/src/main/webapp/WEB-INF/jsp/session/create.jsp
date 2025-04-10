<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt"%>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<html>
<head>
  <title><spring:message code="session.create.title"/></title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/forms.css" />
</head>
<body>

<div class="form-container">
  <h2 class="form-title"><spring:message code="session.create.title"/></h2>
  <p style="text-align:center; margin-bottom: 30px;">
    <spring:message code="session.create.subtitle"/>
  </p>

  <c:url value="/session/create" var="postPath"/>
  <form:form modelAttribute="sessionCreateForm" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);">

    <form:errors cssClass="form-error global-error" element="div"/>

    <div class="form-group">
      <form:label path="sport" cssClass="form-label">
        <spring:message code="session.create.form.sport"/>
      </form:label>
      <form:select path="sport" cssClass="form-select">
<%--        <form:option value="" label="-- Select a sport --"/>--%>
        <form:option value="FOOTBALL" label="Football"/>
<%--        <form:option value="TENNIS" label="Tennis"/>--%>
      </form:select>
      <form:errors path="sport" cssClass="form-error" element="div"/>
    </div>


    <div class="form-group">
      <form:label path="description" cssClass="form-label">
        <spring:message code="session.create.form.description"/>
      </form:label>
      <form:input path="description" cssClass="form-input"/>
      <form:errors path="description" cssClass="form-error" element="div"/>
    </div>

    <div class="form-group">
      <form:label path="location" cssClass="form-label">
        <spring:message code="session.create.form.location"/>
      </form:label>
      <form:input path="location" cssClass="form-input"/>
      <form:errors path="location" cssClass="form-error" element="div"/>
    </div>

    <div class="form-group">
      <form:label path="maxPlayers" cssClass="form-label">
        <spring:message code="session.create.form.maxplayers"/>
      </form:label>
      <form:input path="maxPlayers" cssClass="form-input" type="number"/>
      <form:errors path="maxPlayers" cssClass="form-error" element="div"/>
    </div>

    <div class="form-submit-highlight">
      <input type="submit" value="<spring:message code='session.create.form.submit'/>" class="btn-submit"/>
    </div>

  </form:form>
</div>

<script>

    function disableSubmitButton(form) {
        const submitButton = form.querySelector('input[type="submit"]');
        if (submitButton) {
            submitButton.disabled = true;
        }
        return true; // Para continuar con el envío del formulario
    }

    document.addEventListener('DOMContentLoaded', function() {
        const maxPlayersInput = document.querySelector('input[name="maxPlayers"]');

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


