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
        <spring:message code="session.all.wTitle"/>
    </title>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/allSessions.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/global.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/sessionCard.css"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Utils/Components/buttons.css"/>

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css"/>

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="fade-in">
<l:header user="${loggedUser}"/>


<!-- Sección de bienvenida -->
<div class="hero-section">
    <div class="hero-content">
        <h1 class="hero-title"><spring:message code="landing.welcome.title"/></h1>
        <p class="hero-subtitle"><spring:message code="landing.welcome.subtitle"/></p>

        <div class="hero-options">
            <div class="option-card">
                <div class="option-content">
                    <h3><spring:message code="landing.create.title"/></h3>
                    <p><spring:message code="landing.create.description"/></p>
                    <button class="uk-button create-button primary-color on-primary-color myhover"
                            onclick="openModal('create-session-modal')">
                        <spring:message code="landing.create.button"/>
                    </button>
                </div>
            </div>

            <div class="option-card">
                <div class="option-content">
                    <h3><spring:message code="landing.join.title"/></h3>
                    <p><spring:message code="landing.join.description"/></p>
                    <a href="#available-sessions"
                       class="uk-button create-button text-primary-color background-color myhover">
                        <spring:message code="landing.join.button"/>
                    </a>
                </div>
            </div>
        </div>
    </div>
</div>
<!-- Lista de sesiones con ID para scroll -->
<div id="available-sessions">
    <div class="container">

        <ul class="uk-tab uk-flex-center uk-margin-medium-bottom" uk-tab="connect: #session-tabs">
            <li class="uk-active"><a href="#"><spring:message code="session.tabs.allGroups"/></a></li>
            <li><a href="#"><spring:message code="session.tabs.myGroups"/></a></li>
        </ul>

        <ul id="session-tabs" class="uk-switcher">
            <li> <!-- Pestaña de todos los grupos -->
                <!-- Botón de filtros -->
                <div class="uk-text-center uk-margin-medium-bottom">
                    <button id="toggle-filters-btn" class="uk-button" type="button">
                        <span id="filters-icon"></span>
                    </button>
                </div>

                <!-- Sección de filtros -->
                <div class="filter-section uk-animation-slide-top" id="filters-container" style="display: none;">
                    <div class="uk-container">
                        <form:form action="${pageContext.request.contextPath}/session" method="GET"
                                   modelAttribute="filterForm" cssClass="filter-form">
                            <div class="uk-grid-medium" uk-grid>
                                <div class="uk-width-1-2@s uk-width-1-4@m">
                                    <form:label path="location" cssClass="uk-form-label">
                                        <spring:message code="session.filters.location"/>
                                    </form:label>
                                    <div class="uk-form-controls">
                                        <form:select path="location" cssClass="uk-select">
                                            <form:option value=""><spring:message
                                                    code="session.filters.locationSelect"/></form:option>
                                            <form:option value="Almagro">Almagro</form:option>
                                            <form:option value="Balvanera">Balvanera</form:option>
                                            <form:option value="Barracas">Barracas</form:option>
                                            <form:option value="Belgrano">Belgrano</form:option>
                                            <form:option value="Boedo">Boedo</form:option>
                                            <form:option value="Caballito">Caballito</form:option>
                                            <form:option value="Chacarita">Chacarita</form:option>
                                            <form:option value="Coghlan">Coghlan</form:option>
                                            <form:option value="Colegiales">Colegiales</form:option>
                                            <form:option value="Constitución">Constitución</form:option>
                                            <form:option value="Flores">Flores</form:option>
                                            <form:option value="Floresta">Floresta</form:option>
                                            <form:option value="La Boca">La Boca</form:option>
                                            <form:option value="La Paternal">La Paternal</form:option>
                                            <form:option value="Liniers">Liniers</form:option>
                                            <form:option value="Mataderos">Mataderos</form:option>
                                            <form:option value="Monte Castro">Monte Castro</form:option>
                                            <form:option value="Montserrat">Montserrat</form:option>
                                            <form:option value="Nueva Pompeya">Nueva Pompeya</form:option>
                                            <form:option value="Núñez">Núñez</form:option>
                                            <form:option value="Palermo">Palermo</form:option>
                                            <form:option value="Parque Avellaneda">Parque Avellaneda</form:option>
                                            <form:option value="Parque Chacabuco">Parque Chacabuco</form:option>
                                            <form:option value="Parque Chas">Parque Chas</form:option>
                                            <form:option value="Parque Patricios">Parque Patricios</form:option>
                                            <form:option value="Puerto Madero">Puerto Madero</form:option>
                                            <form:option value="Recoleta">Recoleta</form:option>
                                            <form:option value="Retiro">Retiro</form:option>
                                            <form:option value="Saavedra">Saavedra</form:option>
                                            <form:option value="San Cristóbal">San Cristóbal</form:option>
                                            <form:option value="San Nicolás">San Nicolás</form:option>
                                            <form:option value="San Telmo">San Telmo</form:option>
                                            <form:option value="Vélez Sarsfield">Vélez Sarsfield</form:option>
                                            <form:option value="Versalles">Versalles</form:option>
                                            <form:option value="Villa Crespo">Villa Crespo</form:option>
                                            <form:option value="Villa del Parque">Villa del Parque</form:option>
                                            <form:option value="Villa Devoto">Villa Devoto</form:option>
                                            <form:option value="Villa General Mitre">Villa General Mitre</form:option>
                                            <form:option value="Villa Lugano">Villa Lugano</form:option>
                                            <form:option value="Villa Luro">Villa Luro</form:option>
                                            <form:option value="Villa Ortúzar">Villa Ortúzar</form:option>
                                            <form:option value="Villa Pueyrredón">Villa Pueyrredón</form:option>
                                            <form:option value="Villa Real">Villa Real</form:option>
                                            <form:option value="Villa Riachuelo">Villa Riachuelo</form:option>
                                            <form:option value="Villa Santa Rita">Villa Santa Rita</form:option>
                                            <form:option value="Villa Soldati">Villa Soldati</form:option>
                                            <form:option value="Villa Urquiza">Villa Urquiza</form:option>
                                        </form:select>
                                    </div>
                                </div>

                                <div class="uk-width-1-2@s uk-width-1-4@m">
                                    <form:label path="groupName" cssClass="uk-form-label">
                                        <spring:message code="session.filters.groupName"/>
                                    </form:label>
                                    <div class="uk-form-controls">
                                        <spring:message var="groupNamePlaceholder"
                                                        code="session.filters.groupNamePlaceholder"/>
                                        <form:input path="groupName" cssClass="uk-input"
                                                    placeholder="${groupNamePlaceholder}"/>
                                    </div>
                                </div>

                                <div class="uk-width-1-2@s uk-width-1-4@m">
                                    <form:label path="startDate" cssClass="uk-form-label">
                                        <spring:message code="session.filters.startdate"/>
                                    </form:label>
                                    <div class="uk-form-controls">
                                        <form:input path="startDate" cssClass="uk-input" type="date"/>
                                    </div>
                                </div>

                                <div class="uk-width-1-2@s uk-width-1-4@m">
                                    <form:label path="endDate" cssClass="uk-form-label">
                                        <spring:message code="session.filters.enddate"/>
                                    </form:label>
                                    <div class="uk-form-controls">
                                        <form:input path="endDate" cssClass="uk-input" type="date"
                                                    onkeydown="return false;"/>
                                    </div>
                                </div>

                                <!-- Checkboxes para usuarios logueados -->
                                <c:if test="${not empty loggedUser}">
                                    <div class="uk-width-1-1 uk-margin-small-top filter-checkbox-container">
                                        <div class="uk-grid-small uk-child-width-auto" uk-grid>
                                            <label class="filter-checkbox-label">
                                                <form:checkbox path="joinedGroups" cssClass="uk-checkbox"/>
                                                <span class="filter-checkbox-text"><spring:message
                                                        code="session.filters.joinedGroups"/></span>
                                            </label>
                                        </div>
                                    </div>
                                </c:if>

                                <div class="uk-width-1-1 uk-margin-small-top">
                                    <div class="filter-button-group uk-flex uk-flex-right">
                                        <a href="${pageContext.request.contextPath}/session"
                                           class="uk-button filter-button filter-button-secondary accent-color uk-width-auto">
                                            <span uk-icon="refresh"></span> <spring:message
                                                code="session.filters.clear"/>
                                        </a>
                                        <button class="uk-button on-primary-color filter-button filter-button-primary uk-width-auto"
                                                type="submit">
                                            <span uk-icon="search"></span> <spring:message
                                                code="session.filters.apply"/>
                                        </button>
                                    </div>
                                </div>
                            </div>
                        </form:form>
                    </div>
                </div>

                <c:if test="${empty sessions}">
                    <spring:message code="session.all.noSessions" var="noSessionsMessage"/>
                    <p class="no-sessions-message">
                        <span uk-icon="icon: search; ratio: 2"></span>
                        <c:out value="${noSessionsMessage}"/>
                    </p>
                </c:if>

                <c:if test="${not empty sessions}">
                    <div class="sessions-grid">
                        <c:forEach var="session" items="${sessions}">
                            <s:sessionCard session="${session}" userSessions="${userSessions}"/>
                        </c:forEach>
                    </div>
                </c:if>
            </li>
            <li> <!-- Pestaña de mis grupos -->
                <c:if test="${empty myGroups}">
                    <p class="no-sessions-message">
                        <span uk-icon="icon: users; ratio: 2"></span>
                        <spring:message code="session.all.noMyGroups"/>
                    </p>
                </c:if>

                <c:if test="${not empty myGroups}">
                    <div class="sessions-grid">
                        <c:forEach var="session" items="${myGroups}">
                            <s:sessionCard session="${session}" userSessions="${userSessions}"/>
                        </c:forEach>
                    </div>
                </c:if>
            </li>
        </ul>
    </div>


    <!-- Invocación del modal: asigna el id y el título deseado -->
    <t:modal modalId="create-session-modal" title="Crear Grupo">
        <!-- Aquí puedes incluir tu formulario u otro contenido -->
        <t:createSessionForm modelAttribute="sessionCreateForm"/>
    </t:modal>

    <c:if test="${openModal == true}">
        <script>
            document.addEventListener('DOMContentLoaded', function () {
                openModal('create-session-modal');
            });
        </script>
    </c:if>
</div>

<script>
    document.addEventListener('DOMContentLoaded', function () {
        const toggleBtn = document.getElementById('toggle-filters-btn');
        const filtersContainer = document.getElementById('filters-container');
        const filtersText = document.getElementById('filters-text');

        toggleBtn.addEventListener('click', function () {
            if (filtersContainer.style.display === 'none') {
                filtersContainer.style.display = 'block';
            } else {
                filtersContainer.style.display = 'none';
            }
        });

        // Si se ha enviado un filtro, mostrar la sección automáticamente
        if (window.location.search.includes('location=') ||
            window.location.search.includes('groupName=') ||
            window.location.search.includes('startDate=') ||
            window.location.search.includes('endDate=') ||
            window.location.search.includes('myGroups=') ||
            window.location.search.includes('joinedGroups=')) {
            filtersContainer.style.display = 'block';
            filtersIcon.setAttribute('uk-icon', 'icon: chevron-up');
            filtersText.textContent = hideFiltersText;
        }
    });
</script>

</body>

</html>