<%@ attribute name="creatorEmail" required="true" type="java.lang.String" %>
<%@ attribute name="sessionId" required="true" type="java.lang.Long" %>
<%@ attribute name="isUserInSession" required="true" type="java.lang.Boolean" %>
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
        <button class="group-btn" id="seeDetails">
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
                <!-- Botón para unirse al grupo -->
                <c:url value='/session/join/${sessionId}' var="joinSessionPath"/>
                <form:form action="${joinSessionPath}" method="post" class="group-form">
                    <button type="submit" class="group-btn">
                        <spring:message code="event.join.group" />
                    </button>
                </form:form>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<div id="infoModal-${sessionId}" class="modal">
    <div class="modal-content">
        <span class="close-btn close-btn-${sessionId}">&times;</span>
        <h2>Group Details</h2>
        <p>Here is some information about the group...</p>
    </div>
</div>