<%@ tag description="Formulario de creación de sesión" pageEncoding="UTF-8" %>
<%@ attribute name="modelAttribute" required="true" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!-- Se incluye la hoja de estilos si es necesario -->
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/forms.css" />

<c:url value="/session/create" var="postPath"/>
<!-- Contenedor interno para aplicar un fondo negro al formulario -->
<div class="form-container-inner">
    <form:form modelAttribute="${modelAttribute}" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);">
        <form:errors cssClass="form-error global-error" element="div"/>

        <div class="form-group">
            <form:label path="sport" cssClass="form-label">
                <spring:message code="session.create.form.sport"/>
            </form:label>
            <form:select path="sport" cssClass="form-select">
                <form:option value="FOOTBALL" label="Football"/>
                <form:option value="TENNIS" label="Tennis"/>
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
        return true;
    }

    document.addEventListener('DOMContentLoaded', function() {
        const maxPlayersInput = document.querySelector('input[name="maxPlayers"]');
        document.querySelector('form').addEventListener('submit', function() {
            if (!maxPlayersInput.value || maxPlayersInput.value.trim() === '') {
                maxPlayersInput.value = '0';
            }
        });
    });
</script>
