<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                    <%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>
                        <%@ taglib prefix="s" tagdir="/WEB-INF/tags/statsSport" %>
                            <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                                <html>

                                <head>
                                    <title>
                                        <spring:message code="events.title" />
                                    </title>
                                    <jsp:include page="/WEB-INF/fragments/head.jsp" />

                                    <link rel="stylesheet" href="<c:url value='/css/Events/allEvents.css'/>" />
                                    <link rel="stylesheet" href="<c:url value='/css/Events/events.css'/>" />
                                    <link rel="stylesheet" href="<c:url value='/css/Events/groupComponent.css'/>" />
                                    <link rel="stylesheet" href="<c:url value='/css/Utils/global.css'/>" />
                                    <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>" />
                                    <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>" />

                                    <link rel="stylesheet"
                                        href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                                </head>

                                <body class="background-color">
                                    <l:header user="${loggedUser}" />

                                    <div class="container events-page">
                                        <div class="back-button-container">
                                            <a href="${pageContext.request.contextPath}/session/" class="back-button">
                                                <span uk-icon="icon: arrow-left"></span>
                                            </a>
                                            <h1 class="session-title uk-margin-auto">
                                                <c:out value="${s_name}" />
                                            </h1>
                                        </div>
                                        <c:if test="${param.success == true}">
                                            <div class="uk-flex uk-flex-right uk-margin-small-right">
                                                <div class="uk-alert-success" uk-alert>
                                                    <a class="uk-alert-close" uk-close></a>
                                                    <spring:message code="event.cancel.success"/>
                                                </div>
                                            </div>
                                        </c:if>
                                        <c:if test="${param.finished == true}">
                                            <div class="uk-flex uk-flex-right uk-margin-small-right">
                                                <div class="uk-alert-success" uk-alert>
                                                    <a class="uk-alert-close" uk-close></a>
                                                    <spring:message code="event.finish.success"/>
                                                </div>
                                            </div>
                                        </c:if>

                                        <ul uk-tab>
                                            <li class="uk-active"><a href="#">
                                                    <spring:message code="session.details.match" />
                                                </a></li>
                                            <li><a href="#">
                                                    <spring:message code="session.details.details" />
                                                </a></li>
                                            <li><a href="#">
                                                    <spring:message code="session.details.stats" />
                                                </a></li>
                                            <li>
                                                <c:if test="${isCreator and s_isPrivate}"><a href="#">
                                                        <spring:message code="session.details.invitations"
                                                            arguments="${invitations.size()}" />
                                                    </a></c:if>
                                            </li>
                                        </ul>

                                        <ul class="uk-switcher">
                                            <li>
                                                <div class="uk-flex uk-flex-row uk-flex-between">
                                                    <!-- Eventos -->
                                                    <div>
                                                        <c:if test="${not empty error}">
                                                            <div id="error-alert" class="uk-alert uk-alert-danger"
                                                                uk-alert>
                                                                <p>
                                                                    <spring:message code="${error}" />
                                                                </p>
                                                            </div>
                                                        </c:if>

                                                        <div class="events-content">
                                                            <!-- Sub-tabs Próximos / Pasados -->
                                                            <ul uk-tab class="event-type-tab uk-margin-medium-bottom">
                                                                <li class="${param.tab ne 'past' ? 'uk-active' : ''}">
                                                                    <a>
                                                                        <spring:message code="events.upcoming" />
                                                                    </a>
                                                                </li>
                                                                <li class="${param.tab eq 'past' ? 'uk-active' : ''}">
                                                                    <a>
                                                                        <spring:message code="events.past" />
                                                                    </a>
                                                                </li>
                                                            </ul>
                                                            <div>
                                                                <c:if test="${isCreator}">
                                                                    <a href="<c:url value='/session/${sessionId}/events/create'/>"
                                                                        class="uk-button uk-button-primary join-btn create-match-btn uk-float-left">
                                                                        <spring:message code="event.create" />
                                                                    </a>
                                                                </c:if>
                                                            </div>
                                                            <ul class="uk-switcher">
                                                                <!-- Próximos -->
                                                                <li class="${param.tab eq 'past' ? '' : 'uk-active'}">
                                                                    <div class="events-grid">
                                                                        <c:if test="${empty upcomingEvents}">
                                                                            <div class="uk-alert-primary uk-width-1-1 uk-margin-medium-top uk-margin-medium-bottom"
                                                                                uk-alert>
                                                                                <p class="uk-text-center">
                                                                                    <span uk-icon="icon: info"></span>
                                                                                    <spring:message
                                                                                        code="events.noUpcoming" />
                                                                                </p>
                                                                            </div>
                                                                        </c:if>
                                                                        <c:forEach var="event"
                                                                            items="${upcomingEvents}">
                                                                            <t:eventCard event="${event}"
                                                                                sessionId="${sessionId}"
                                                                                canJoin="${isUserInSession}"
                                                                                isAlreadyJoined="${events_joined_by_user.get(event.evId)}"
                                                                                isCreator="${isCreator}"
                                                                                sport="${s_sport}"
                                                                                duplicateEventForm="${duplicateEventForm}" />
                                                                        </c:forEach>
                                                                    </div>
                                                                    <!-- Paginación próximos -->
                                                                    <c:if test="${not empty upcomingEvents}">
                                                                        <div
                                                                            class="uk-flex uk-flex-center uk-margin-large-top">
                                                                            <ul class="uk-pagination">
                                                                                <li
                                                                                    class="${currentPage <= 1 ? 'uk-disabled' : ''}">
                                                                                    <c:url var="prevPageUrl"
                                                                                        value="/session/${sessionId}/events/">
                                                                                        <c:param name="page"
                                                                                            value="${currentPage - 1}" />
                                                                                        <c:param name="pageSize"
                                                                                            value="${pageSize}" />
                                                                                    </c:url>
                                                                                    <a href="${prevPageUrl}"
                                                                                        uk-pagination-previous></a>
                                                                                </li>
                                                                                <li
                                                                                    class="${upcomingEvents.size() lt pageSize ? 'uk-disabled' : ''}">
                                                                                    <c:url var="nextPageUrl"
                                                                                        value="/session/${sessionId}/events/">
                                                                                        <c:param name="page"
                                                                                            value="${currentPage + 1}" />
                                                                                        <c:param name="pageSize"
                                                                                            value="${pageSize}" />
                                                                                    </c:url>
                                                                                    <a href="${nextPageUrl}"
                                                                                        uk-pagination-next></a>
                                                                                </li>
                                                                            </ul>
                                                                        </div>
                                                                    </c:if>
                                                                </li>
                                                                <!-- Pasados -->
                                                                <li class="${param.tab eq 'past' ? 'uk-active' : ''}">
                                                                    <div class="events-grid">
                                                                        <c:if test="${empty pastEvents}">
                                                                            <div class="uk-alert-primary uk-width-1-1 uk-margin-medium-top uk-margin-medium-bottom"
                                                                                uk-alert>
                                                                                <p class="uk-text-center">
                                                                                    <span uk-icon="icon: info"></span>
                                                                                    <spring:message
                                                                                        code="events.noPast" />
                                                                                </p>
                                                                            </div>
                                                                        </c:if>
                                                                        <c:forEach var="event" items="${pastEvents}">
                                                                            <t:eventCard event="${event}"
                                                                                sessionId="${sessionId}" canJoin="false"
                                                                                isAlreadyJoined="false"
                                                                                isCreator="${isCreator}"
                                                                                sport="${s_sport}"
                                                                                duplicateEventForm="${duplicateEventForm}" />
                                                                        </c:forEach>
                                                                    </div>

                                                                    <!-- Paginación pasados -->
                                                                    <c:if test="${not empty pastEvents}">
                                                                        <div
                                                                            class="uk-flex uk-flex-center uk-margin-large-top">
                                                                            <ul class="uk-pagination">
                                                                                <li
                                                                                    class="${currentPage <= 1 ? 'uk-disabled' : ''}">
                                                                                    <c:url var="prevPastUrl"
                                                                                        value="/session/${sessionId}/events/">
                                                                                        <c:param name="pageSize"
                                                                                            value="${pageSize}" />
                                                                                        <c:param name="tab"
                                                                                            value="past" />
                                                                                        <c:param name="page"
                                                                                            value="${currentPage - 1}" />
                                                                                    </c:url>
                                                                                    <a href="${prevPastUrl}"
                                                                                        uk-pagination-previous></a>
                                                                                </li>

                                                                                <li
                                                                                    class="${pastEvents.size() lt pageSize ? 'uk-disabled' : ''}">
                                                                                    <c:url var="nextPastUrl"
                                                                                        value="/session/${sessionId}/events/">
                                                                                        <c:param name="pageSize"
                                                                                            value="${pageSize}" />
                                                                                        <c:param name="tab"
                                                                                            value="past" />
                                                                                        <c:param name="page"
                                                                                            value="${currentPage + 1}" />
                                                                                    </c:url>
                                                                                    <a href="${nextPastUrl}"
                                                                                        uk-pagination-next></a>
                                                                                </li>
                                                                            </ul>
                                                                        </div>
                                                                    </c:if>

                                                                </li>
                                                            </ul>
                                                        </div>
                                                    </div>
                                                    <div class="group-component-container">
                                                        <t:groupComponent creatorEmail="${creatorEmail}"
                                                            sessionId="${sessionId}"
                                                            isUserInSession="${isUserInSession}"
                                                            isSessionFull="${isSessionFull}" sport="${s_sport}"
                                                            isCreator="${isCreator}" />
                                                    </div>
                                                </div>
                                            </li>


        <!-- Tab Details Content  -->
        <li>
            <div class="uk-flex uk-flex-row uk-flex-between">
                <div class="uk-width-2-3 uk-margin-right">
                    <!-- Tarjeta de información del grupo -->
                    <div class="uk-card uk-card-default uk-border-rounded uk-box-shadow-small">
                        <!-- Cabecera de la tarjeta -->
                        <div class="uk-card-header uk-background-muted">
                            <c:if test="${isCreator}">
                                <a href="${pageContext.request.contextPath}/session/${sessionId}/edit" class="uk-button uk-button-default uk-button-small uk-float-right">
                                    <span uk-icon="icon: pencil"></span></a>
                            </c:if>
                            <h2 class="uk-card-title uk-margin-remove text-primary-color">
                                <span uk-icon="icon: info; ratio: 1.2" class="uk-margin-small-right"></span>
                                <spring:message code="session.details.title"/>
                            </h2>
                        </div>

                                                            <!-- Contenido principal -->
                                                            <div class="uk-card-body">
                                                                <!-- Descripción del grupo -->
                                                                <div class="uk-panel uk-margin-medium-bottom">
                                                                    <h4 class="uk-heading-line uk-text-bold"><span>
                                                                            <spring:message
                                                                                code="session.details.description" />
                                                                        </span></h4>
                                                                    <p class="uk-text-justify uk-margin-medium-left">
                                                                        <c:out value="${s_description}" />
                                                                    </p>
                                                                </div>

                                                                <!-- Información del grupo -->
                                                                <div class="uk-panel">
                                                                    <div class="uk-grid-medium uk-child-width-1-2@s"
                                                                        uk-grid>
                                                                        <div>
                                                                            <div
                                                                                class="uk-card uk-card-body uk-card-small uk-box-shadow-small uk-border-rounded uk-background-muted">
                                                                                <div class="uk-flex uk-flex-middle">
                                                                                    <span
                                                                                        uk-icon="icon: location; ratio: 1.2"
                                                                                        class="text-primary-color uk-margin-small-right"></span>
                                                                                    <div>
                                                                                        <h5
                                                                                            class="uk-text-bold uk-margin-remove-bottom">
                                                                                            <spring:message
                                                                                                code="event.location" />
                                                                                        </h5>
                                                                                        <p
                                                                                            class="uk-text-emphasis uk-margin-remove">
                                                                                            <c:out
                                                                                                value="${s_location}" />
                                                                                        </p>
                                                                                    </div>
                                                                                </div>
                                                                            </div>
                                                                        </div>

                                                                        <div>
                                                                            <div
                                                                                class="uk-card uk-card-body uk-card-small uk-box-shadow-small uk-border-rounded uk-background-muted">
                                                                                <div class="uk-flex uk-flex-middle">
                                                                                    <span
                                                                                        uk-icon="icon: calendar; ratio: 1.2"
                                                                                        class="text-primary-color uk-margin-small-right"></span>
                                                                                    <div>
                                                                                        <h5
                                                                                            class="uk-text-bold uk-margin-remove-bottom">
                                                                                            <spring:message
                                                                                                code="session.all.createdat" />
                                                                                        </h5>
                                                                                        <p
                                                                                            class="uk-text-emphasis uk-margin-remove">
                                                                                            <c:out
                                                                                                value="${s_date_created}" />
                                                                                        </p>
                                                                                    </div>
                                                                                </div>
                                                                            </div>
                                                                        </div>

                                                                        <div>
                                                                            <div
                                                                                class="uk-card uk-card-body uk-card-small uk-box-shadow-small uk-border-rounded uk-background-muted">
                                                                                <div class="uk-flex uk-flex-middle">
                                                                                    <span
                                                                                        uk-icon="icon: users; ratio: 1.2"
                                                                                        class="text-primary-color uk-margin-small-right"></span>
                                                                                    <div>
                                                                                        <h5
                                                                                            class="uk-text-bold uk-margin-remove-bottom">
                                                                                            <spring:message
                                                                                                code="session.details.players_joined"
                                                                                                arguments="" />
                                                                                        </h5>
                                                                                        <div
                                                                                            class="uk-text-emphasis accent-bg-color uk-border-pill uk-padding-small uk-padding-remove-vertical uk-text-center uk-margin-small-top uk-light">
                                                                                            <span
                                                                                                class="uk-text-bold on-primary-color">
                                                                                                <c:out
                                                                                                    value="${s_players}/${s_maxPlayers}" />
                                                                                            </span>
                                                                                        </div>
                                                                                    </div>
                                                                                </div>
                                                                            </div>
                                                                        </div>

                                                                        <div>
                                                                            <div
                                                                                class="uk-card uk-card-body uk-card-small uk-box-shadow-small uk-border-rounded uk-background-muted">
                                                                                <div class="uk-flex uk-flex-middle">
                                                                                    <span
                                                                                        uk-icon="icon: user; ratio: 1.2"
                                                                                        class="text-primary-color uk-margin-small-right"></span>
                                                                                    <div class="uk-width-expand">
                                                                                        <h5
                                                                                            class="uk-text-bold uk-margin-remove-bottom">
                                                                                            <spring:message
                                                                                                code="group.creator" />
                                                                                        </h5>
                                                                                        <p class="uk-text-emphasis uk-margin-remove uk-text-truncate"
                                                                                            title="${creatorEmail}">
                                                                                            <c:out
                                                                                                value="${creatorEmail}" />
                                                                                        </p>
                                                                                    </div>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </div>
                                                                </div>
                                                            </div>
                                                        </div>

                                                        <!-- Sección de miembros -->
                                                        <div
                                                            class="uk-card uk-card-default uk-margin-medium-top uk-border-rounded uk-box-shadow-small">
                                                            <div class="uk-card-header uk-background-muted">
                                                                <div class="uk-flex uk-flex-middle uk-flex-between">
                                                                    <h3
                                                                        class="uk-card-title uk-margin-remove text-primary-color">
                                                                        <span uk-icon="users"
                                                                            class="uk-margin-small-right"></span>
                                                                        <spring:message
                                                                            code="session.details.members" />
                                                                    </h3>
                                                                    <div class="uk-flex uk-flex-middle">
                                                                        <c:if test="${isCreator}">
                                                                            <button id="editUsersBtn"
                                                                                class="uk-button uk-button-default uk-button-small"
                                                                                title="Editar usuarios">
                                                                                <span uk-icon="icon: pencil"></span>
                                                                            </button>
                                                                        </c:if>
                                                                    </div>
                                                                </div>
                                                            </div>

                                                            <div class="uk-grid-small uk-child-width-1-2@s uk-child-width-1-3@m"
                                                                uk-grid>
                                                                <c:forEach var="user" items="${playersList}">
                                                                    <div>
                                                                        <div
                                                                            class="uk-card uk-card-default uk-card-small uk-card-body uk-flex uk-flex-middle uk-flex-between">

                                                                            <div
                                                                                class="uk-flex uk-flex-middle uk-width-expand">
                                                                                <img src="<c:url value='/images/users/${user.uId}'/>"
                                                                                    alt="Usuario"
                                                                                    class="uk-border-circle uk-margin-small-right"
                                                                                    width="40" height="40"
                                                                                    onerror="this.src='${pageContext.request.contextPath}/images/logo.png'" />
                                                                                <div class="uk-width-expand">
                                                                                    <h5 class="uk-margin-remove uk-text-truncate"
                                                                                        title="${user.mail}">
                                                                                        <c:out value="${user.mail}" />
                                                                                    </h5>
                                                                                    <c:if
                                                                                        test="${user.mail == creatorEmail}">
                                                                                        <span
                                                                                            class="uk-label uk-label-success uk-text-small">
                                                                                            <spring:message
                                                                                                code="group.creator" />
                                                                                        </span>
                                                                                    </c:if>
                                                                                </div>
                                                                            </div>

                                                                            <!-- Menu desplegable de acciones -->
                                                                            <div class="uk-card-footer" style="border-top: none; padding: 0;">
                                                                                <div style="display: flex; justify-content: flex-end;">
                                                                                    <div class="uk-inline" style="margin-right: 4px; margin-top: 4px;">
                                                                                        <button class="uk-icon-button uk-button-small" type="button"
                                                                                                uk-icon="icon: more-vertical"
                                                                                                style="border: none; padding: 4px;"></button>
                                                                                        <div uk-dropdown="mode: click; pos: bottom-right">
                                                                                            <ul class="uk-nav uk-dropdown-nav">
                                                                                                <li>
                                                                                                    <a href="${pageContext.request.contextPath}/profile/${friend.uId}">
                                                                                                        <span uk-icon="icon: user" class="uk-margin-small-right"></span>
                                                                                                        <spring:message code="friends.viewProfile" />
                                                                                                    </a>
                                                                                                </li>
                                                                                                <li class="uk-nav-divider"></li>
                                                                                                <li>
                                                                                                    <a href="#confirm-remove-${friend.uId}" uk-toggle class="uk-text-danger">
                                                                                                        <span uk-icon="icon: trash" class="uk-margin-small-right"></span>
                                                                                                        <spring:message code="friends.remove" />
                                                                                                    </a>
                                                                                                </li>
                                                                                            </ul>
                                                                                        </div>
                                                                                    </div>
                                                                                </div>
                                                                            </div>




                                                                            <c:if
                                                                                test="${isCreator && user.mail != creatorEmail}">
                                                                                <span class="delete-user-form"
                                                                                    style="display:none;">
                                                                                    <button
                                                                                        class="uk-button uk-button-danger uk-button-small remove-user-btn"
                                                                                        data-email="${user.mail}"
                                                                                        data-userid="${user.uId}"
                                                                                        data-sessionid="${sessionId}"
                                                                                        data-eventid="${eventId}"
                                                                                        title="Eliminar">
                                                                                        <span
                                                                                            uk-icon="icon: trash"></span>
                                                                                    </button>
                                                                                </span>
                                                                            </c:if>
                                                                        </div>
                                                                    </div>
                                                                </c:forEach>
                                                            </div>

                                                        </div>
                                                        <div id="removeUserModal" class="uk-modal" uk-modal>
                                                            <div class="uk-modal-dialog uk-modal-body">
                                                                <button class="uk-modal-close-default" type="button"
                                                                    uk-close></button>
                                                                <h2 class="uk-modal-title">
                                                                    <spring:message code="event.removal" />
                                                                </h2>
                                                                <p>
                                                                    <spring:message code="event.question" /> <span
                                                                        id="userEmailToRemove"></span>
                                                                    <spring:message code="event.question2" />
                                                                </p>

                                                                <div class="uk-text-right">
                                                                    <button
                                                                        class="uk-button uk-button-default uk-modal-close"
                                                                        type="button">
                                                                        <spring:message code="event.cancel" />
                                                                    </button>
                                                                    <form id="removeUserForm" method="post" action=""
                                                                        style="display:inline;">
                                                                        <input type="hidden" name="userId"
                                                                            id="userIdToRemove">
                                                                        <button class="uk-button uk-button-danger"
                                                                            type="submit">
                                                                            <spring:message code="event.remove" />
                                                                        </button>
                                                                    </form>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>
                                                    <!-- Nuevo componente para el espacio lateral -->
                                                    <div class="uk-width-1-3">
                                                        <div
                                                            class="uk-card uk-card-default uk-border-rounded uk-box-shadow-small">
                                                            <div class="uk-card-header uk-background-muted">
                                                                <h3
                                                                    class="uk-card-title uk-margin-remove text-primary-color">
                                                                    <span uk-icon="star"
                                                                        class="uk-margin-small-right"></span>
                                                                    <spring:message code="session.details.summary" />
                                                                </h3>
                                                            </div>
                                                            <div class="uk-card-body">
                                                                <!-- Imagen del grupo -->
                                                                <div class="group-image-container uk-margin-bottom">
                                                                    <img src="${pageContext.request.contextPath}/images/session/${sessionId}"
                                                                        alt="Group Image"
                                                                        class="group-image uk-width-1-1"
                                                                        onerror="this.src='${pageContext.request.contextPath}/images/logo.png'">

                                                                    <c:if test="${isCreator}">
                                                                        <div class="image-upload-overlay o"
                                                                            onclick="document.getElementById('imageUpload').click();">
                                                                            <span class="on-primary-color"
                                                                                uk-icon="icon: pencil"></span>
                                                                        </div>
                                                                        <form method="POST"
                                                                            action="${pageContext.request.contextPath}/images/session/${sessionId}"
                                                                            enctype="multipart/form-data"
                                                                            class="image-upload-form">
                                                                            <input type="file" name="image"
                                                                                id="imageUpload"
                                                                                onchange="this.form.submit();"
                                                                                accept="image/*" />
                                                                        </form>
                                                                    </c:if>
                                                                </div>

                                                                <!-- Información principal -->
                                                                <div class="uk-child-width-1-1 uk-text-center" uk-grid>
                                                                    <div>
                                                                        <h4
                                                                            class="uk-text-bold uk-margin-remove-bottom">
                                                                            ${s_name}</h4>
                                                                        <p class="uk-text-meta uk-margin-remove-top uk-text-truncate"
                                                                            title="${creatorEmail}">
                                                                            <span
                                                                                uk-icon="icon: user; ratio: 0.8"></span>
                                                                            <c:out value="${creatorEmail}" />
                                                                        </p>
                                                                        <div
                                                                            class="uk-label accent-bg-color on-primary-color">
                                                                            <c:out value="${s_sport}" />
                                                                        </div>
                                                                    </div>

                                                                    <!-- Estadísticas resumidas -->
                                                                    <div class="uk-margin-medium-top">
                                                                        <div class="uk-child-width-1-2 uk-grid-small"
                                                                            uk-grid>
                                                                            <div>
                                                                                <div
                                                                                    class="uk-card uk-card-small uk-box-shadow-small uk-border-rounded accent-bg-color uk-light uk-padding-small">
                                                                                    <span
                                                                                        uk-icon="icon: calendar; ratio: 1"></span>
                                                                                    <h5
                                                                                        class="uk-margin-remove uk-text-bold">
                                                                                        <spring:message
                                                                                            code="session.stats.events" />
                                                                                    </h5>
                                                                                    <p
                                                                                        class="uk-margin-remove uk-text-large">
                                                                                        ${fn:length(upcomingEvents) +
                                                                                        fn:length(pastEvents)}</p>
                                                                                </div>
                                                                            </div>
                                                                            <div>
                                                                                <div
                                                                                    class="uk-card uk-card-small uk-box-shadow-small uk-border-rounded accent-bg-color uk-light uk-padding-small">
                                                                                    <span
                                                                                        uk-icon="icon: users; ratio: 1"></span>
                                                                                    <h5
                                                                                        class="uk-margin-remove uk-text-bold">
                                                                                        <spring:message
                                                                                            code="session.stats.players" />
                                                                                    </h5>
                                                                                    <p
                                                                                        class="uk-margin-remove uk-text-large">
                                                                                        <c:out value="${s_players}" />
                                                                                    </p>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </div>

                                                                    <!-- Estado de ocupación -->
                                                                    <div class="uk-margin-medium-top">
                                                                        <h5 class="uk-text-bold uk-margin-small-bottom">
                                                                            <spring:message
                                                                                code="session.details.occupation" />
                                                                        </h5>
                                                                        <div class="uk-progress">
                                                                            <div class="uk-progress-bar"
                                                                                style="width: ${(s_players / s_maxPlayers) * 100}%">
                                                                            </div>
                                                                        </div>
                                                                        <p
                                                                            class="uk-text-small uk-margin-small-top uk-margin-remove-bottom uk-text-bold">
                                                                            ${s_players}/${s_maxPlayers}
                                                                            <spring:message code="label.players" />
                                                                        </p>
                                                                    </div>

                                                                    <!-- Acciones rápidas -->
                                                                    <c:if test="${isUserInSession || isCreator}">
                                                                        <div class="uk-margin-medium-top uk-flex uk-flex-center">
                                                                            <c:choose>
                                                                                <c:when test="${isCreator}">
                                                                                    <a href="${pageContext.request.contextPath}/session/${sessionId}/events/create"
                                                                                        class="uk-button uk-button-primary primary-color primary-color-hover on-primary-color uk-margin-small-right">
                                                                                        <span uk-icon="plus"></span>
                                                                                        <spring:message
                                                                                            code="event.create" />
                                                                                    </a>

                                                                                </c:when>
                                                                                <c:otherwise>
                                                                                    <!-- Acciones para miembros no creadores -->
                                                                                    <a href="#"
                                                                                        onclick="UIkit.tab(document.querySelector('ul[uk-tab]')).show(0);"
                                                                                        class="uk-button uk-button-primary uk-margin-small-right on-primary-color primary-color primary-color-hover">
                                                                                        <span uk-icon="calendar"></span>
                                                                                        <spring:message
                                                                                            code="events.upcoming" />
                                                                                    </a>
                                                                                </c:otherwise>
                                                                            </c:choose>

                                                                            <!-- Botón para ver estadísticas personales -->
                                                                            <a href="#"
                                                                                onclick="UIkit.tab(document.querySelector('ul[uk-tab]')).show(2);"
                                                                                class="uk-button uk-button-default">
                                                                                <span uk-icon="history"></span>
                                                                                <spring:message
                                                                                    code="session.all.stats" />
                                                                            </a>
                                                                        </div>
                                                                    </c:if>

                                                                    <c:if test="${isCreator}">
                                                                    <div class="uk-margin-medium-top uk-flex uk-flex-center">
                                                                        <!-- Delete Group Button -->
                                                                        <button class="group-btn delete-btn" uk-toggle="target: #delete-group-modal-${sessionId}">
                                                                            <spring:message code="group.delete"/>
                                                                        </button>
                                                                    </div>
                                                                    </c:if>
                                                                </div>
                                                            </div>
                                                        </div>
                                                    </div>
                                                </div>
                                            </li>
                                            <!-- Tab Stats  -->
                                            <li>
                                                <div class="uk-overflow-auto">
                                                    <h2 class="stats-title">
                                                        <spring:message code="session.stats.title" />
                                                    </h2>
                                                    <c:choose>
                                                        <c:when test="${s_sport == 'FOOTBALL'}">
                                                            <s:futbolStatsTable statsList="${s_userWithStats}" />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <s:tennisStatsTable statsList="${s_userWithStats}" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </li>

                                            <!-- Nueva pestaña de invitaciones -->
                                            <li>
                                                <div class="uk-margin-medium-top">
                                                    <h2 class="uk-heading-line"><span>
                                                            <spring:message code="invitations.title" />
                                                        </span></h2>
                                                    <c:choose>
                                                        <c:when test="${not empty invitations}">
                                                            <div class="invitations-container">
                                                                <c:forEach items="${invitations}" var="invitation">
                                                                    <div
                                                                        class="uk-card uk-card-default uk-card-small uk-margin-small-bottom uk-border-rounded invitation-card">
                                                                        <div class="uk-card-body">
                                                                            <div class="uk-grid-small uk-flex-middle"
                                                                                uk-grid>
                                                                                <div class="uk-width-auto">
                                                                                    <img class="uk-border-circle"
                                                                                        width="50" height="50"
                                                                                        src="${pageContext.request.contextPath}/images/users/${invitation.uId}"
                                                                                        alt="Avatar"
                                                                                        onerror="this.src='${pageContext.request.contextPath}/images/logo.png'">
                                                                                </div>
                                                                                <div class="uk-width-expand">
                                                                                    <h5 class="uk-margin-remove-bottom">
                                                                                        <c:out
                                                                                            value="${invitation.mail}" />
                                                                                    </h5>
                                                                                    <%-- <p
                                                                                        class="uk-text-meta uk-margin-remove-top">--%>
                                                                                        <%-- <spring:message
                                                                                            code="invitations.sent.on" />
                                                                                        <fmt:formatDate
                                                                                            value="${invitation.dateCreated}"
                                                                                            pattern="dd/MM/yyyy HH:mm" />
                                                                                        --%>
                                                                                        <%-- </p>--%>
                                                                                </div>
                                                                                <div class="uk-width-auto">
                                                                                    <form method="post"
                                                                                        action="${pageContext.request.contextPath}/session/${sessionId}/request/accept"
                                                                                        class="uk-display-inline">
                                                                                        <input type="hidden"
                                                                                            name="userId"
                                                                                            value="${invitation.uId}">
                                                                                        <button type="submit"
                                                                                            class="uk-button uk-button-small uk-button-primary primary-color primary-color-hover on-primary-color">
                                                                                            <span
                                                                                                uk-icon="icon: check"></span>
                                                                                            <spring:message
                                                                                                code="invitations.accept" />
                                                                                        </button>
                                                                                    </form>
                                                                                    <form method="post"
                                                                                        action="${pageContext.request.contextPath}/session/${sessionId}/request/reject"
                                                                                        class="uk-display-inline">
                                                                                        <input type="hidden"
                                                                                            name="userId"
                                                                                            value="${invitation.uId}">
                                                                                        <button type="submit"
                                                                                            class="uk-button uk-button-small uk-button-danger">
                                                                                            <span
                                                                                                uk-icon="icon: close"></span>
                                                                                            <spring:message
                                                                                                code="invitations.reject" />
                                                                                        </button>
                                                                                    </form>
                                                                                </div>
                                                                            </div>
                                                                        </div>
                                                                    </div>
                                                                </c:forEach>
                                                            </div>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <div class="uk-alert-primary" uk-alert>
                                                                <p>
                                                                    <spring:message code="invitations.no.pending" />
                                                                </p>
                                                            </div>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </div>
                                            </li>
                                        </ul>
                                    </div>

                                    <script>const sessionId = ${ sessionId }; const contextPath = "${pageContext.request.contextPath}";</script>
                                    <script src="${pageContext.request.contextPath}/js/allEventHandler.js"></script>
                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                                    <script
                                        src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                                    <script src="<c:url value='/js/events/eventActions.js'/>"></script>
                                </body>

                                </html>