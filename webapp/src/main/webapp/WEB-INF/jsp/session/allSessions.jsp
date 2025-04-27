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
<!-- Sección de filtros -->
<div class="filter-section uk-margin-medium-bottom">
    <div class="uk-container">
        <form action="${pageContext.request.contextPath}/session" method="GET" class="uk-grid-small" uk-grid>
            <div class="uk-width-1-3@s">
                <label class="uk-form-label" for="location">
                    <spring:message code="session.filters.location" />
                </label>
                <div class="uk-form-controls">
                    <input class="uk-input" id="location" type="text" name="location"
                           value="${param.location}" placeholder="<spring:message code="session.filters.location" />">
                </div>
            </div>

            <div class="uk-width-1-3@s">
                <label class="uk-form-label" for="groupName">
                    <spring:message code="session.filters.groupName" />
                </label>
                <div class="uk-form-controls">
                    <input class="uk-input" id="groupName" type="text" name="groupName"
                           value="${param.groupName}" placeholder="<spring:message code="session.filters.groupNamePlaceholder" />">
                </div>
            </div>

            <div class="uk-width-1-3@s uk-flex uk-flex-bottom">
                <button class="uk-button uk-button-primary uk-width-1-1" type="submit">
                    <span uk-icon="search"></span> <spring:message code="session.filters.apply" />
                </button>
            </div>
            <div class="uk-width-1-1 uk-margin-small-top">
                <a href="${pageContext.request.contextPath}/session" class="uk-button uk-button-default uk-width-1-1">
                    <spring:message code="session.filters.clear" />
                </a>
            </div>
        </form>
    </div>
</div>
<!-- Lista de sesiones con ID para scroll -->
<div id="available-sessions">
    <div class="container">
        <h1 class="uk-heading-medium uk-margin-medium-bottom uk-text-center text-primary-color">
            <spring:message code="session.all.availableGroups" />
        </h1>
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