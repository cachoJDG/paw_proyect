<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<!DOCTYPE html>
<html>
<head>
    <title>
        <spring:message code="events.title" />
    </title>
    <jsp:include page="/WEB-INF/fragments/head.jsp" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/global.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/allEvents.css" />
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/events.css" />
</head>
                    <body>
                        <header>
                            <h1>
                                <spring:message code="events.subtitle" />
                            </h1>
                        </header>

                        <div class="container events-page">
                            <a href="<c:url value='/session/' />" class="back-btn"
                                title="<spring:message code='session.details.back' />"></a>

                            <div class="events-content">
                                <div class="events-grid">
                                    <c:forEach var="event" items="${events}">
                                        <t:eventCard event="${event}" sessionId="${sessionId}" />
                                    </c:forEach>
                                </div>

                                <div class="group-sidebar">
                                    <t:groupComponent creatorEmail="${creatorEmail}" sessionId="${sessionId}"
                                        isUserInSession="${isUserInSession}" s_location="${s_location}"
                                                      s_maxPlayers="${s_maxPlayers}" s_dateCreated="${s_date_created}" maxInSession="${maxPlayersInSession}"/>
                                </div>
                            </div>
                        </div>

                        <!-- Botón circular para crear evento (solo visible para el creador de la sesión) -->
                        <c:if test="${isCreator}">
                            <a href="<c:url value='/session/${sessionId}/events/create'/>"
                                class="floating-action-button"
                                style="position: fixed; bottom: 30px; right: 30px; width: 60px; height: 60px; border-radius: 50%; background: #1b264f; color: white; border: none; font-size: 24px; display: flex; align-items: center; justify-content: center; cursor: pointer; box-shadow: 0 4px 12px rgba(0,0,0,0.3); transition: all 0.3s ease; z-index: 9999; text-decoration: none; padding: 0; line-height: 1;">
                                +
                            </a>
                        </c:if>
                        <script>
                            const sessionId = "${sessionId}";
                        </script>
                        <script src="${pageContext.request.contextPath}/js/allEventHandler.js?v=1.0"></script>
                    </body>

                    </html>