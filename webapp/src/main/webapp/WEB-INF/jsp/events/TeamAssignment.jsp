<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
    <%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
        <%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
            <%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
                <%@ page contentType="text/html;charset=UTF-8" language="java" %>
                    <%@ taglib prefix="l" tagdir="/WEB-INF/tags/layout" %>

                        <html>

                        <head>
                            <title>
                                <spring:message code="event.assign.title" />
                            </title>
                            <link rel="stylesheet" href="${pageContext.request.contextPath}/css/teams.css?v=2" />
                            <jsp:include page="/WEB-INF/fragments/head.jsp" />

                            <link rel="stylesheet" href="<c:url value='/css/Utils/global.css'/>" />
                            <link rel="stylesheet" href="<c:url value='/css/Layout/header.css'/>" />
                            <link rel="stylesheet" href="<c:url value='/css/Utils/Components/buttons.css'/>" />
                            <link rel="stylesheet" href="<c:url value='/css/teamAssignment.css'/>" />


                            <!-- UIkit CSS -->
                            <link rel="stylesheet"
                                href="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/css/uikit.min.css" />
                            <!-- UIkit JS -->
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit.min.js"></script>
                            <script src="https://cdn.jsdelivr.net/npm/uikit@3.23.4/dist/js/uikit-icons.min.js"></script>
                        </head>

                        <body>

                            <l:header user="${loggedUser}" />
                            <div style="height: 50px;"></div>

                            <div class="container">

                                <c:if test="${param.error == 'participant.limit'}">
                                    <div id="js-limit-alert" class="uk-alert-danger" uk-alert>
                                        <a class="uk-alert-close" uk-close></a>
                                        <p>
                                            <spring:message code="event.assign.participants.limit.exceeded"
                                                arguments="${maxParticipants}" />
                                        </p>
                                    </div>
                                </c:if>

                                <c:url var="sessionsUrl" value="/session/${sessionId}/events/" />

                                <div class="back-button-container">
                                    <a href="${sessionsUrl}" class="back-button">
                                        <span uk-icon="icon: arrow-left"></span>
                                    </a>
                                    <h1 class="session-title uk-margin-auto">
                                        <c:out value="${s_name}" />
                                    </h1>
                                </div>



                                <c:url value="/session/${sessionId}/events/${eventId}/addPlayersToMatch"
                                    var="addParticipantsUrl" />

                                <div id="addParticipantsModal" uk-modal>
                                    <div class="uk-modal-dialog uk-modal-body">
                                        <h2 class="uk-modal-title">
                                            <spring:message code="event.assign.participants.add.title" />
                                        </h2>

                                        <form:form id="addParticipantsForm" method="post"
                                            action="${addParticipantsUrl}">
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" />

                                            <div class="uk-height-medium uk-overflow-auto">
                                                <div class="uk-margin-small-bottom uk-text-right">
                                                    <button type="button" id="selectAllParticipantsBtn" class="uk-button uk-button-small uk-button-default"
                                                            data-select-text="<spring:message code="invite.friends.selectAll" />"
                                                            data-deselect-text="<spring:message code="invite.friends.deselectAll" />">
                                                        <span uk-icon="icon: check"></span> <spring:message code="invite.friends.selectAll" />
                                                    </button>
                                                </div>
                                                <ul class="uk-list uk-list-divider">
                                                    <c:forEach var="user" items="${notAssignedParticipants}">
                                                        <li class="participant-item">
                                                            <label class="uk-flex uk-flex-middle">
                                                                <input type="checkbox" name="newParticipants"
                                                                    value="${user.uId}"
                                                                    class="uk-checkbox uk-margin-small-right" />
                                                                <span>
                                                                    <c:out value="${user.mail}" />
                                                                </span>
                                                            </label>
                                                        </li>
                                                    </c:forEach>
                                                    <c:if test="${empty notAssignedParticipants}">
                                                        <li class="no-participants">
                                                            <em>
                                                                <spring:message code="event.assign.participants.none" />
                                                            </em>
                                                        </li>
                                                    </c:if>
                                                </ul>
                                            </div>

                                            <div class="uk-margin-top uk-flex uk-flex-between">
                                                <button type="button"
                                                    class="uk-modal-close uk-button uk-button-default">
                                                    <spring:message code="close" />
                                                </button>
                                                <button type="button" class="uk-button uk-button-primary"
                                                    onclick="addSelectedParticipants()">
                                                    <spring:message code="event.assign.participants.add.button" />
                                                </button>
                                            </div>
                                        </form:form>
                                    </div>
                                </div>
                                <div class="button-container">
                                    <button id="manualBtn" class="details-btn toggle-btn active"
                                        onclick="toggleView('manual')">
                                        <spring:message code="event.assign.teams.manual" />
                                    </button>
                                    <button id="autoBtn" class="details-btn toggle-btn" onclick="toggleView('auto')">
                                        <spring:message code="event.assign.teams.auto" />
                                    </button>
                                </div>

                                <!-- Manual Assignment View -->
                                <div id="manualView" class="team-view">
                                    <div class="team-columns">
                                        <!-- Team 1 -->
                                        <div class="team team-a">
                                            <h2>
                                                <spring:message code="event.form.stats.team.option.1" />
                                            </h2>
                                            <div id="team1" class="team-box">
                                                <c:if test="${not empty team1}">
                                                    <c:forEach var="user" items="${team1}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                            <div class="actions">
                                                                <button onclick="moveTo('team2', this)">2</button>
                                                                <button onclick="moveTo('unassigned', this)">↩</button>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                            </div>
                                        </div>

                                        <!-- Unassigned -->
                                        <div class="team unassigned">
                                            <h2>
                                                <spring:message code="event.unassigned" />
                                            </h2>
                                            <div id="unassigned" class="team-box">
                                                <c:if test="${not empty unasigned}">
                                                    <c:forEach var="user" items="${unasigned}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                            <div class="actions">
                                                                <button onclick="moveTo('team1', this)">1</button>
                                                                <button onclick="moveTo('team2', this)">2</button>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                                <button type="button" id="addPlayers"
                                                        class="uk-icon-button uk-button-primary uk-margin-medium-bottom uk-box-shadow-large"
                                                        style="width: 90%; height: 30px; margin-left: auto; margin-right: auto; display: block; border-radius: 28px; background-color: #274690; text-align: center; transition: transform 0.2s ease, background-color 0.2s ease; padding: 0 20px;"
                                                        onmouseover="this.style.transform='scale(1.1)'; this.style.backgroundColor='#0f7ae5';"
                                                        onmouseout="this.style.transform='scale(1)'; this.style.backgroundColor='#1e87f0';"
                                                        uk-toggle="target: #addParticipantsModal" aria-label="<spring:message code="event.assign.teams.add.players" />">
                                                    <spring:message code="event.assign.teams.add.players" />
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Team 2 -->
                                        <div class="team team-b">
                                            <h2>
                                                <spring:message code="event.form.stats.team.option.2" />
                                            </h2>
                                            <div id="team2" class="team-box">
                                                <c:if test="${not empty team2}">
                                                    <c:forEach var="user" items="${team2}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                            <div class="actions">
                                                                <button onclick="moveTo('team1', this)">1</button>
                                                                <button onclick="moveTo('unassigned', this)">↩</button>
                                                            </div>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>
                                </div>

                                <!-- Auto Assignment View -->
                                <div id="autoView" class="team-view hidden">
                                    <div class="team-columns">
                                        <!-- Team 1 With Stats -->
                                        <div class="team team-a">
                                            <h2>
                                                <spring:message code="event.form.stats.team.option.1" />
                                            </h2>
                                            <div id="team1WithStats" class="team-box">
                                                <c:if test="${not empty team1WithStats}">
                                                    <c:forEach var="user" items="${team1WithStats}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                            </div>
                                        </div>

                                        <!-- Unassigned With Stats -->
                                        <div class="team unassigned">
                                            <h2>
                                                <spring:message code="event.unassigned" />
                                            </h2>
                                            <div id="unassignedWithStats" class="team-box">
                                                <c:if test="${not empty unasignedWithStats}">
                                                    <c:forEach var="user" items="${unasignedWithStats}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                                <button type="button"
                                                        class="uk-icon-button uk-button-primary uk-margin-medium-bottom uk-box-shadow-large"
                                                        style="width: 90%; height: 30px; margin-left: auto; margin-right: auto; display: block; border-radius: 28px; background-color: #274690; text-align: center; transition: transform 0.2s ease, background-color 0.2s ease; padding: 0 20px;"
                                                        onmouseover="this.style.transform='scale(1.1)'; this.style.backgroundColor='#0f7ae5';"
                                                        onmouseout="this.style.transform='scale(1)'; this.style.backgroundColor='#1e87f0';"
                                                        uk-toggle="target: #addParticipantsModal" aria-label="<spring:message code="event.assign.teams.add.players" />">
                                                    <spring:message code="event.assign.teams.add.players" />
                                                </button>
                                            </div>
                                        </div>

                                        <!-- Team 2 With Stats -->
                                        <div class="team team-b">
                                            <h2>
                                                <spring:message code="event.form.stats.team.option.2" />
                                            </h2>
                                            <div id="team2WithStats" class="team-box">
                                                <c:if test="${not empty team2WithStats}">
                                                    <c:forEach var="user" items="${team2WithStats}">
                                                        <div class="participant" data-id="${user.uId}">
                                                            <span>
                                                                <c:out value="${user.mail}" />
                                                            </span>
                                                        </div>
                                                    </c:forEach>
                                                </c:if>
                                            </div>
                                        </div>
                                    </div>

                                    <div class="button-container">
                                        <button id="applyAutoBtn" class="details-btn apply-btn"
                                            onclick="applyAutoAssignment()">
                                            <spring:message code="event.assign.teams.apply" />
                                        </button>
                                    </div>
                                </div>

                                <!-- Save Form -->
                                <div id="saveContainer" class="button-container">
                                    <c:url value="/session/${sessionId}/events/${eventId}/saveTeams" var="savePath" />
                                    <form:form id="saveForm" modelAttribute="assignments" method="post"
                                        action="${savePath}">
                                        <c:if test="${success}">
                                            <div class="uk-alert-success uk-margin-bottom" uk-alert>
                                                <a class="uk-alert-close" uk-close></a>
                                                <p>
                                                    <spring:message code="event.assign.teams.success" />
                                                </p>
                                            </div>
                                        </c:if>
                                        <form:errors path="team1" cssClass="global-error form-error" element="div" />
                                        <form:errors path="team2" cssClass="global-error form-error" element="div" />
                                        <button type="button" onclick="saveTeams()" class="details-btn save-btn">
                                            ✅
                                            <spring:message code="event.assign.teams.saveChanges" />
                                        </button>
                                    </form:form>
                                </div>
                            </div>

                            <div id="loadingOverlay" class="loading-overlay">
                                <div class="loading-spinner"></div>
                            </div>

                            <div id="notification" class="notification">
                                <spring:message code="event.assign.teams.applied" />
                            </div>
                            <div id="maxPlayers" class="maxPlayers">
                                <spring:message code='event.assign.teams.max.players.exceeded'/>
                            </div>

                            <input type="hidden" id="emptyTeamsError"
                                value="<spring:message code='event.assign.teams.empty'/>" />
                            <script> const maxPlayers="${event.maxParticipants}"</script>
                            <script src="${pageContext.request.contextPath}/js/events/TeamAssignment.js"></script>
                        </body>

                        </html>