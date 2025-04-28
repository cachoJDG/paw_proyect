<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags/Sessions" %>
<html class="background-color">

<head>
    <title>
        <spring:message code="session.all.wTitle" />
    </title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/allSessions.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/sessionCard.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css" />

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="fade-in">
<l:header user="${loggedUser}" />


<!-- Sección de bienvenida -->
<div class="hero-section">
    <div class="hero-content">
        <h1 class="hero-title"><spring:message code="landing.welcome.title" /></h1>
        <p class="hero-subtitle"><spring:message code="landing.welcome.subtitle" /></p>

        <div class="hero-options">
            <div class="option-card">
                <div class="option-content">
                    <h3><spring:message code="landing.create.title" /></h3>
                    <p><spring:message code="landing.create.description" /></p>
                    <button class="uk-button create-button primary-color on-primary-color myhover" onclick="openModal('create-session-modal')">
                        <spring:message code="landing.create.button" />
                    </button>
                </div>
            </div>

            <div class="option-card">
                <div class="option-content">
                    <h3><spring:message code="landing.join.title" /></h3>
                    <p><spring:message code="landing.join.description" /></p>
                    <a href="#available-sessions" class="uk-button create-button text-primary-color background-color myhover">
                        <spring:message code="landing.join.button" />
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>
<!-- Lista de sesiones con ID para scroll -->
<div id="available-sessions">
    <div class="container">
        <h1 class="uk-heading-medium uk-margin-medium-bottom uk-text-center text-primary-color">
            <spring:message code="session.all.availableGroups" />
        </h1>
        <!-- Sección de filtros -->
        <div class="filter-section">
            <div class="uk-container">
                <form:form action="${pageContext.request.contextPath}/session" method="GET" cssClass="filter-form" >
                    <div class="uk-grid-medium" uk-grid>
                        <div class="uk-width-1-2@s uk-width-1-4@m">
                            <label class="uk-form-label" for="location">
                                <spring:message code="session.filters.location" />
                            </label>
                            <div class="uk-form-controls">
                                <select class="uk-select" id="location" name="location">
                                    <option value=""><spring:message code="session.filters.locationSelect" /></option>
                                    <option value="Almagro" ${param.location == 'Almagro' ? 'selected' : ''}>Almagro</option>
                                    <option value="Balvanera" ${param.location == 'Balvanera' ? 'selected' : ''}>Balvanera</option>
                                    <option value="Barracas" ${param.location == 'Barracas' ? 'selected' : ''}>Barracas</option>
                                    <option value="Belgrano" ${param.location == 'Belgrano' ? 'selected' : ''}>Belgrano</option>
                                    <option value="Boedo" ${param.location == 'Boedo' ? 'selected' : ''}>Boedo</option>
                                    <option value="Caballito" ${param.location == 'Caballito' ? 'selected' : ''}>Caballito</option>
                                    <option value="Chacarita" ${param.location == 'Chacarita' ? 'selected' : ''}>Chacarita</option>
                                    <option value="Coghlan" ${param.location == 'Coghlan' ? 'selected' : ''}>Coghlan</option>
                                    <option value="Colegiales" ${param.location == 'Colegiales' ? 'selected' : ''}>Colegiales</option>
                                    <option value="Constitución" ${param.location == 'Constitución' ? 'selected' : ''}>Constitución</option>
                                    <option value="Flores" ${param.location == 'Flores' ? 'selected' : ''}>Flores</option>
                                    <option value="Floresta" ${param.location == 'Floresta' ? 'selected' : ''}>Floresta</option>
                                    <option value="La Boca" ${param.location == 'La Boca' ? 'selected' : ''}>La Boca</option>
                                    <option value="La Paternal" ${param.location == 'La Paternal' ? 'selected' : ''}>La Paternal</option>
                                    <option value="Liniers" ${param.location == 'Liniers' ? 'selected' : ''}>Liniers</option>
                                    <option value="Mataderos" ${param.location == 'Mataderos' ? 'selected' : ''}>Mataderos</option>
                                    <option value="Monte Castro" ${param.location == 'Monte Castro' ? 'selected' : ''}>Monte Castro</option>
                                    <option value="Montserrat" ${param.location == 'Montserrat' ? 'selected' : ''}>Montserrat</option>
                                    <option value="Nueva Pompeya" ${param.location == 'Nueva Pompeya' ? 'selected' : ''}>Nueva Pompeya</option>
                                    <option value="Núñez" ${param.location == 'Núñez' ? 'selected' : ''}>Núñez</option>
                                    <option value="Palermo" ${param.location == 'Palermo' ? 'selected' : ''}>Palermo</option>
                                    <option value="Parque Avellaneda" ${param.location == 'Parque Avellaneda' ? 'selected' : ''}>Parque Avellaneda</option>
                                    <option value="Parque Chacabuco" ${param.location == 'Parque Chacabuco' ? 'selected' : ''}>Parque Chacabuco</option>
                                    <option value="Parque Chas" ${param.location == 'Parque Chas' ? 'selected' : ''}>Parque Chas</option>
                                    <option value="Parque Patricios" ${param.location == 'Parque Patricios' ? 'selected' : ''}>Parque Patricios</option>
                                    <option value="Puerto Madero" ${param.location == 'Puerto Madero' ? 'selected' : ''}>Puerto Madero</option>
                                    <option value="Recoleta" ${param.location == 'Recoleta' ? 'selected' : ''}>Recoleta</option>
                                    <option value="Retiro" ${param.location == 'Retiro' ? 'selected' : ''}>Retiro</option>
                                    <option value="Saavedra" ${param.location == 'Saavedra' ? 'selected' : ''}>Saavedra</option>
                                    <option value="San Cristóbal" ${param.location == 'San Cristóbal' ? 'selected' : ''}>San Cristóbal</option>
                                    <option value="San Nicolás" ${param.location == 'San Nicolás' ? 'selected' : ''}>San Nicolás</option>
                                    <option value="San Telmo" ${param.location == 'San Telmo' ? 'selected' : ''}>San Telmo</option>
                                    <option value="Vélez Sarsfield" ${param.location == 'Vélez Sarsfield' ? 'selected' : ''}>Vélez Sarsfield</option>
                                    <option value="Versalles" ${param.location == 'Versalles' ? 'selected' : ''}>Versalles</option>
                                    <option value="Villa Crespo" ${param.location == 'Villa Crespo' ? 'selected' : ''}>Villa Crespo</option>
                                    <option value="Villa del Parque" ${param.location == 'Villa del Parque' ? 'selected' : ''}>Villa del Parque</option>
                                    <option value="Villa Devoto" ${param.location == 'Villa Devoto' ? 'selected' : ''}>Villa Devoto</option>
                                    <option value="Villa General Mitre" ${param.location == 'Villa General Mitre' ? 'selected' : ''}>Villa General Mitre</option>
                                    <option value="Villa Lugano" ${param.location == 'Villa Lugano' ? 'selected' : ''}>Villa Lugano</option>
                                    <option value="Villa Luro" ${param.location == 'Villa Luro' ? 'selected' : ''}>Villa Luro</option>
                                    <option value="Villa Ortúzar" ${param.location == 'Villa Ortúzar' ? 'selected' : ''}>Villa Ortúzar</option>
                                    <option value="Villa Pueyrredón" ${param.location == 'Villa Pueyrredón' ? 'selected' : ''}>Villa Pueyrredón</option>
                                    <option value="Villa Real" ${param.location == 'Villa Real' ? 'selected' : ''}>Villa Real</option>
                                    <option value="Villa Riachuelo" ${param.location == 'Villa Riachuelo' ? 'selected' : ''}>Villa Riachuelo</option>
                                    <option value="Villa Santa Rita" ${param.location == 'Villa Santa Rita' ? 'selected' : ''}>Villa Santa Rita</option>
                                    <option value="Villa Soldati" ${param.location == 'Villa Soldati' ? 'selected' : ''}>Villa Soldati</option>
                                    <option value="Villa Urquiza" ${param.location == 'Villa Urquiza' ? 'selected' : ''}>Villa Urquiza</option>
                                </select>
                            </div>
                        </div>

                        <div class="uk-width-1-2@s uk-width-1-4@m">
                            <label class="uk-form-label" for="groupName">
                                <spring:message code="session.filters.groupName" />
                            </label>
                            <div class="uk-form-controls">
                                <input class="uk-input" id="groupName" type="text" name="groupName"
                                       value="${param.groupName}" placeholder="<spring:message code="session.filters.groupNamePlaceholder" />">
                            </div>
                        </div>

                        <div class="uk-width-1-2@s uk-width-1-4@m">
                            <label class="uk-form-label" for="startDate">
                                <spring:message code="session.filters.startdate" />
                            </label>
                            <div class="uk-form-controls">
                                <input class="uk-input" type="date" id="startDate" name="startDate" value="${param.startDate}" />
                            </div>
                        </div>

                        <div class="uk-width-1-2@s uk-width-1-4@m">
                            <label class="uk-form-label" for="endDate">
                                <spring:message code="session.filters.enddate" />
                            </label>
                            <div class="uk-form-controls">
                                <input class="uk-input" type="date" id="endDate" name="endDate" value="${param.endDate}" />
                            </div>
                        </div>
                        <!-- Checkboxes para usuarios logueados -->
                        <c:if test="${not empty loggedUser}">
                            <div class="uk-width-1-1 uk-margin-small-top filter-checkbox-container">
                                <div class="uk-grid-small uk-child-width-auto" uk-grid>
                                    <label class="filter-checkbox-label">
                                        <input class="uk-checkbox" type="checkbox" name="myGroups" value="true" ${param.myGroups == 'true' ? 'checked' : ''}>
                                        <span class="filter-checkbox-text"><spring:message code="session.filters.myGroups" /></span>
                                    </label>
                                    <label class="filter-checkbox-label">
                                        <input class="uk-checkbox" type="checkbox" name="joinedGroups" value="true" ${param.joinedGroups == 'true' ? 'checked' : ''}>
                                        <span class="filter-checkbox-text"><spring:message code="session.filters.joinedGroups" /></span>
                                    </label>
                                </div>
                            </div>
                        </c:if>

                        <div class="uk-width-1-1 uk-margin-small-top">
                            <div class="filter-button-group uk-flex uk-flex-right">
                                <a href="${pageContext.request.contextPath}/session" class="uk-button filter-button filter-button-secondary accent-color uk-width-auto">
                                    <span uk-icon="refresh"></span> <spring:message code="session.filters.clear" />
                                </a>
                                <button class="uk-button on-primary-color filter-button filter-button-primary uk-width-auto" type="submit">
                                    <span uk-icon="search"></span> <spring:message code="session.filters.apply" />
                                </button>
                            </div>
                        </div>
                    </div>
                </form:form>
            </div>
        </div>

        <c:if test="${empty sessions}">
            <spring:message code="session.all.noSessions" var="noSessionsMessage" />
            <p class="no-sessions-message">
                <c:out value="${noSessionsMessage}" />
            </p>
        </c:if>

        <c:if test="${not empty sessions}">
            <div class="sessions-grid">
                <c:forEach var="session" items="${sessions}">
                    <s:sessionCard session="${session}" userSessions="${userSessions}"/>
                </c:forEach>
            </div>
        </c:if>
    </div>

    <!-- Invocación del modal: asigna el id y el título deseado -->
    <t:modal modalId="create-session-modal" title="Crear Grupo">
        <!-- Aquí puedes incluir tu formulario u otro contenido -->
        <t:createSessionForm modelAttribute="sessionCreateForm" />
    </t:modal>

    <c:if test="${openModal == true}">
        <script>
            document.addEventListener('DOMContentLoaded', function() {
                openModal('create-session-modal');
            });
        </script>
    </c:if>
</div>



</body>

</html>