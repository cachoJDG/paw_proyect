<%@ attribute name="creatorEmail" required="true" type="java.lang.String" %>
<%@ attribute name="sessionId" required="true" type="java.lang.Long" %>
<%@ attribute name="isUserInSession" required="true" type="java.lang.Boolean" %>
<%@ attribute name="s_location" required="true" type="java.lang.String" %>
<%@ attribute name="s_maxPlayers" required="true" type="java.lang.Integer" %>
<%@ attribute name="s_dateCreated" required="true" type="java.time.LocalDate" %>
<%@ attribute name="maxInSession" required="true" type="java.lang.Boolean" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<div class="group-component">
    <div class="group-emoji">⚽</div>
    <div class="group-creator">
        <p class="creator-label"><spring:message code="group.creator" /></p>
        <p class="creator-email">${creatorEmail}</p>
    </div>
    <div class="group-buttons">
        <button class="group-btn" id="seeDetails-${sessionId}">
            <spring:message code="group.see.details" />
        </button>
        <button class="group-btn" id="seeMembers-${sessionId}">
            <spring:message code="group.see.members" />
        </button>
        <c:choose>
            <c:when test="${isUserInSession}">
                <!-- Botón dummy de Ver estadísticas (sin funcionalidad) -->
                <button class="group-btn" disabled>
                    <spring:message code="group.see.stats" />
                </button>
            </c:when>
            <c:otherwise>
                <c:choose>
                    <c:when test="${maxInSession}">
                        <button type="submit" class="group-btn" disabled>
                            <spring:message code="event.join.maxPlayers" />
                        </button>
                    </c:when>
                    <c:otherwise>
                        <c:url value='/session/join/${sessionId}' var="joinSessionPath"/>
                        <form:form action="${joinSessionPath}" method="post" class="group-form">
                            <button type="submit" class="group-btn">
                                <spring:message code="event.join.group" />
                            </button>
                        </form:form>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div id="infoModal-${sessionId}" class="modal">
    <div class="modal-content">
        <!-- Close Button -->
        <span class="close-btn close-btn-${sessionId}">&times;</span>

        <div class="modal-photo">
            <img src="<spring:url value='${pageContext.request.contextPath}/images/session/${sessionId}'/>" alt="Session Image" class="session-image"/>
        </div>
        <div class="session-header">
            <form method="POST" action="${pageContext.request.contextPath}/images/session/${sessionId}" enctype="multipart/form-data">
                <p>Select a file to upload</p>
                <input type="file" name="image" />
                <input type="submit" value="Submit" />
            </form>
        </div>

        <div class="modal-details">
            <p><strong>Location:</strong><c:out value="${s_location}"/> </p>
            <p><strong>Max Participants:</strong><c:out value="${s_maxPlayers}"/> </p>
            <p><strong>Created At:</strong> <c:out value="${s_dateCreated}"/></p>
        </div>

    </div>
</div>