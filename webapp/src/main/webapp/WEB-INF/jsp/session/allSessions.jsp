<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="s" tagdir="/WEB-INF/tags/Sessions" %>
<html>

<head>
    <title>
        <spring:message code="session.all.wTitle" />
    </title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/allSessions.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Layout/header.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Sessions/sessionCard.css" />

    <!-- Font Awesome -->
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

    <!-- UIkit CSS -->
    <link rel="stylesheet" href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

    <!-- UIkit JS -->
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
</head>

<body class="background-color">

    <style>
        /* Apunta específicamente a tu modal y su diálogo */
        #create-session-modal .uk-modal-dialog.uk-modal-body {
            background-color: #2c2c2c !important;
            /* gris oscuro */
            color: #ffffff !important;
            /* texto blanco */
            border-radius: 20px;
            /* opcional, para bordes redondeados */
        }

        #create-session-modal .uk-modal-title {
            color: #ffffff !important;
            /* Título en blanco */
        }
    </style>

    <l:header user="${loggedUser}" />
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

    <!-- Uso del modal genérico -->
    <t:modal modalId="create-session-modal" title="<spring:message code='session.create.title'/>" modalClass="custom-modal-class">
        <!-- Contenido personalizado dentro del modal; por ejemplo, tu formulario -->
        <t:createSessionForm modelAttribute="sessionCreateForm" />
    </t:modal>

    <!-- Botón para abrir el modal (usa uk-toggle de UIkit) -->
    <a href="#" uk-toggle="target: #create-session-modal" class="floating-button">
        <span uk-icon="icon: plus; ratio: 1.5"></span>
    </a>

    <c:if test="${openModal == true}">
        <script>
            document.addEventListener('DOMContentLoaded', function() {
                UIkit.modal('#create-session-modal').show();
            });
        </script>
    </c:if>

</body>

</html>