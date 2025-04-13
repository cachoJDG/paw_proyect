<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
    <%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
                    <%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
                        <html>

                        <head>
                            <title>
                                <spring:message code="session.all.wTitle" />
                            </title>
                            <jsp:include page="/WEB-INF/fragments/head.jsp" />
                            <link rel="stylesheet"
                                href="${pageContext.request.contextPath}/css/Sessions/allSessions.css" />
                            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css" />

                            <!-- Font Awesome -->
                            <link rel="stylesheet"
                                href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

                            <!-- UIkit CSS -->
                            <link rel="stylesheet"
                                href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />

                            <!-- UIkit JS -->
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                        </head>

                        <body>
                        <!-- Add this at the beginning of your allSessions.jsp body -->
                        <div style="display:block">Loading...</div>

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

                            <header>
                                <h1>🏆
                                    <spring:message code="session.all.title" /> 🏆
                                </h1>
                                <div class="user-info">
                                    <span class="user-email">
                                        <spring:message code="user.greeting" arguments="${loggedUser.mail}" />
                                    </span>
                                    <a href="<c:url value='/${loggedUser.u_id}'/>" class="profile-button"
                                        title="<spring:message code='profile.title' />">
                                        <i class="fas fa-user"></i>
                                    </a>
                                </div>
                            </header>

                            <div class="container">
                                <!-- Botón Create modificado para abrir el modal -->
                                <button class="uk-button uk-button-default" uk-toggle="target: #create-session-modal">
                                    <spring:message code="session.all.createSession" />
                                </button>

                                <c:if test="${empty sessions}">
                                    <spring:message code="session.all.noSessions" var="noSessionsMessage" />
                                    <p class="no-sessions-message">
                                        <c:out value="${noSessionsMessage}" />
                                    </p>
                                </c:if>

                                <c:if test="${not empty sessions}">
                                    <div class="sessions-grid">
                                        <c:forEach var="session" items="${sessions}">
                                            <div class="session-card">
                                                <h2 class="uk-heading-bullet uk-text-bold uk-text-primary">
                                                    <spring:message
                                                        code="session.create.form.sport.${fn:toLowerCase(session.session.sport)}" />
                                                </h2>
                                                <c:choose>
                                                    <c:when test="${fn:length(session.session.description) > 40}">
                                                        <c:out
                                                            value="${fn:substring(session.session.description, 0, 40)}..." />
                                                    </c:when>
                                                    <c:otherwise>
                                                        <c:out value="${session.session.description}" />
                                                    </c:otherwise>
                                                </c:choose>
                                                <div class="session-details">
                                                    <c:choose>
                                                        <c:when test="${fn:length(session.session.location) > 40}">
                                                            <c:out
                                                                value="📍 ${fn:substring(session.session.location, 0, 40)}..." />
                                                        </c:when>
                                                        <c:otherwise>
                                                            <c:out value="📍 ${session.session.location}" />
                                                        </c:otherwise>
                                                    </c:choose>
                                                    <p><strong> 👥 </strong>
                                                        <c:out value="${session.session.max_players}" />
                                                    </p>
                                                    <p><strong> 🕒 </strong>
                                                        <c:out value="${session.session.date_created}" />
                                                    </p>
                                                </div>
                                                <p class="creator">
                                                    <spring:message code="session.all.createdBy" />
                                                    <span>
                                                        <c:out value="${session.creator.mail}" />
                                                    </span>
                                                </p>
                                                <c:choose>
                                                    <c:when test="${userSessions.contains(session.session.s_id)}">
                                                        <div class="already-joined">
                                                            <span>✔
                                                                <spring:message code="session.all.alreadyjoined" />
                                                            </span>
                                                            <a href="<c:url value='/session/${session.session.s_id}/events/' />"
                                                                class="details-link">➔</a>
                                                        </div>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <form
                                                            action="<c:url value='/session/join/${session.session.s_id}' />"
                                                            method="post">
                                                            <button type="submit" class="join-btn">
                                                                <spring:message code="session.all.join" />
                                                            </button>
                                                        </form>
                                                    </c:otherwise>
                                                </c:choose>
                                                <form action="<c:url value='${session.session.s_id}'/>" method="post">
                                                    <button type="submit" class="details-btn">
                                                        <spring:message code="session.all.details" />
                                                    </button>
                                                </form>
                                                <form action="<c:url value='/session/${session.session.s_id}/stats/' />"
                                                    method="post">
                                                    <button type="submit" class="details-stats">
                                                        <spring:message code="session.all.stats" />
                                                    </button>
                                                </form>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:if>
                            </div>

                            <!-- Modal UIkit para el formulario de creación de sesión -->
                            <div id="create-session-modal" uk-modal>
                                <div class="uk-modal-dialog uk-modal-body">
                                    <button class="uk-modal-close-default" type="button" uk-close></button>
                                    <h2 class="uk-modal-title">
                                        <spring:message code="session.create.title" />
                                    </h2>

                                    <!-- Aquí tu formulario (tag file) -->
                                    <t:createSessionForm modelAttribute="sessionCreateForm" />
                                </div>
                            </div>

                            <footer>
                                <p>&copy; 2025 SportsTrack&Meet</p>
                            </footer>


                        </body>

                        </html>