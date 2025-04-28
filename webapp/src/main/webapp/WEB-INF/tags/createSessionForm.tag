<%@ tag description="Formulario de creación de sesión con estilos internos" pageEncoding="UTF-8" %>
<%@ attribute name="modelAttribute" required="true" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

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
                <form:option value="FOOTBALL" label="Football"/>
                <form:option value="TENNIS" label="Tennis"/>
            </form:select>
            <form:errors path="sport" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <form:label path="groupName" cssClass="form-label">
                <spring:message code="session.create.form.groupname"/>
            </form:label>
            <form:input path="groupName" cssClass="form-input"/>
            <form:errors path="groupName" cssClass="form-error" element="div"/>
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
            <form:select path="location" cssClass="form-select">
                <spring:message var="locationHint" code="session.create.form.location"/>
                <form:option value="" label="${locationHint}"/>
                <form:option value="Almagro" label="Almagro"/>
                <form:option value="Balvanera" label="Balvanera"/>
                <form:option value="Barracas" label="Barracas"/>
                <form:option value="Belgrano" label="Belgrano"/>
                <form:option value="Boedo" label="Boedo"/>
                <form:option value="Caballito" label="Caballito"/>
                <form:option value="Chacarita" label="Chacarita"/>
                <form:option value="Coghlan" label="Coghlan"/>
                <form:option value="Colegiales" label="Colegiales"/>
                <form:option value="Constitución" label="Constitución"/>
                <form:option value="Flores" label="Flores"/>
                <form:option value="Floresta" label="Floresta"/>
                <form:option value="La Boca" label="La Boca"/>
                <form:option value="La Paternal" label="La Paternal"/>
                <form:option value="Liniers" label="Liniers"/>
                <form:option value="Mataderos" label="Mataderos"/>
                <form:option value="Monte Castro" label="Monte Castro"/>
                <form:option value="Montserrat" label="Montserrat"/>
                <form:option value="Nueva Pompeya" label="Nueva Pompeya"/>
                <form:option value="Núñez" label="Núñez"/>
                <form:option value="Palermo" label="Palermo"/>
                <form:option value="Parque Avellaneda" label="Parque Avellaneda"/>
                <form:option value="Parque Chacabuco" label="Parque Chacabuco"/>
                <form:option value="Parque Chas" label="Parque Chas"/>
                <form:option value="Parque Patricios" label="Parque Patricios"/>
                <form:option value="Puerto Madero" label="Puerto Madero"/>
                <form:option value="Recoleta" label="Recoleta"/>
                <form:option value="Retiro" label="Retiro"/>
                <form:option value="Saavedra" label="Saavedra"/>
                <form:option value="San Cristóbal" label="San Cristóbal"/>
                <form:option value="San Nicolás" label="San Nicolás"/>
                <form:option value="San Telmo" label="San Telmo"/>
                <form:option value="Vélez Sarsfield" label="Vélez Sarsfield"/>
                <form:option value="Versalles" label="Versalles"/>
                <form:option value="Villa Crespo" label="Villa Crespo"/>
                <form:option value="Villa del Parque" label="Villa del Parque"/>
                <form:option value="Villa Devoto" label="Villa Devoto"/>
                <form:option value="Villa General Mitre" label="Villa General Mitre"/>
                <form:option value="Villa Lugano" label="Villa Lugano"/>
                <form:option value="Villa Luro" label="Villa Luro"/>
                <form:option value="Villa Ortúzar" label="Villa Ortúzar"/>
                <form:option value="Villa Pueyrredón" label="Villa Pueyrredón"/>
                <form:option value="Villa Real" label="Villa Real"/>
                <form:option value="Villa Riachuelo" label="Villa Riachuelo"/>
                <form:option value="Villa Santa Rita" label="Villa Santa Rita"/>
                <form:option value="Villa Soldati" label="Villa Soldati"/>
                <form:option value="Villa Urquiza" label="Villa Urquiza"/>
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