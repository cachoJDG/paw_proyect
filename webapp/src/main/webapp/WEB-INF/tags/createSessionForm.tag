<%@ tag description="Formulario de creación de sesión con estilos internos" pageEncoding="UTF-8" %>
<%@ attribute name="modelAttribute" required="true" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spting" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Estilos internos que usan la paleta global -->
<style>
    /* Colores globales:
       Background: #f5f3f5
       on-background: #302b27
       Secondary: #274690 y on-secondary: #f5f3f5
       Primary: #1b264f y on-primary: #f5f3f5
       Accent: #576ca8
    */

    /* Contenedor del formulario */
    .form-container-inner {
        background: #f5f3f5;
        color: #302b27;
        padding: 20px;
        border: 1px solid #1b264f;
        border-radius: 8px;
        max-width: 600px;
        margin: auto;
    }

    /* Grupo del formulario */
    .form-group {
        margin-bottom: 15px;
    }

    /* Etiquetas del formulario */
    .form-label {
        display: block;
        margin-bottom: 5px;
        font-weight: bold;
        color: #1b264f; /* primary-color */
    }

    /* Inputs y selects */
    .form-input, .form-select {
        width: 100%;
        padding: 8px;
        border: 1px solid #274690; /* secondary-color */
        border-radius: 4px;
        box-sizing: border-box;
    }

    /* Errores del formulario */
    .form-error {
        color: RED; /* accent-color */
        font-size: 0.9em;
        margin-top: 5px;
    }

    /* Botón de submit */
    .btn-submit {
        background: #274690; /* secondary-color */
        color: #f5f3f5;    /* on-secondary-color */
        border: none;
        padding: 10px 20px;
        border-radius: 4px;
        cursor: pointer;
        font-size: 1em;
    }

    .btn-submit:hover {
        background: #1b264f; /* primary-color */
    }
</style>

<c:url value="/session/create" var="postPath"/>
<!-- Contenedor interno para el formulario -->
<div class="form-container-inner">
    <form:form modelAttribute="${modelAttribute}" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);" accept-charset="UTF-8">
        <form:errors cssClass="form-error global-error" element="div"/>

        <div class="form-group">
            <form:label path="sport" cssClass="form-label">
                <spring:message code="session.create.form.sport"/>
            </form:label>
            <form:select path="sport" cssClass="form-select">
                <spring:message var="Football" code="session.all.football"/>
                <spring:message var="Tennis" code="session.all.tennis"/>
                <spring:message var="SportPlaceHolder" code="session.create.form.sport"/>

                <form:option value="" label="${SportPlaceHolder}"/>
                <form:option value="FOOTBALL" label="${Football}"/>
                <form:option value="TENNIS" label="${Tennis}"/>
            </form:select>
            <form:errors path="sport" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <spring:message var="groupHint" code="session.create.form.hint.groupname"/>
            <form:label path="groupName" cssClass="form-label">
                <spring:message code="session.create.form.groupname"/>
            </form:label>
            <form:input path="groupName" cssClass="form-input" placeholder="${groupHint}"/>
            <form:errors path="groupName" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <spring:message var="descHint" code="session.create.form.hint.description"/>
            <form:label path="description" cssClass="form-label">
                <spring:message code="session.create.form.description"/>
            </form:label>
            <form:input path="description" cssClass="form-input" placeholder="${descHint}"/>
            <form:errors path="description" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <form:label path="location" cssClass="form-label">
                <spring:message code="session.create.form.location"/>
            </form:label>
            <form:select path="location" cssClass="form-select">
                <spring:message var="locationHint" code="session.create.form.location"/>
                <form:option value="" label="${locationHint}"/>
                <c:forEach items="${locations}" var="loc">
                    <form:option value="${loc.displayName}" label="${loc.displayName}"/>
                </c:forEach>
            </form:select>
            <form:errors path="location" cssClass="form-error" element="div"/>
        </div>
        <div class="form-group">
            <form:label path="maxPlayers" cssClass="form-label">
                <spring:message code="session.create.form.maxplayers"/>
            </form:label>
            <form:input path="maxPlayers" cssClass="form-input" type="number"/>
            <form:errors path="maxPlayers" cssClass="form-error" element="div"/>
        </div>
        <div class="form-group">
            <form:label path="isPrivate" cssClass="form-label">
                <spring:message code="session.create.form.is.private"/>
            </form:label>
            <form:checkbox path="isPrivate" cssClass="form-input"/>
            <form:errors path="isPrivate" cssClass="form-error" element="div"/>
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