<%@ attribute name="creatorEmail" required="true" type="java.lang.String" %>
<%@ attribute name="sessionId" required="true" type="java.lang.Long" %>
<%@ attribute name="isUserInSession" required="true" type="java.lang.Boolean" %>
<%@ attribute name="isSessionFull" required="true" type="java.lang.Boolean" %>
<%@ attribute name="sport" required="true" type="java.lang.String" %>
<%@ attribute name="isCreator" required="true" type="java.lang.Boolean" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>


<!-- Font Awesome -->
<link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css">

<div class="group-component">
    <div>
        <c:if test="${isCreator}">
            <a href="">
                <span uk-icon="icon: more-vertical; ratio: 0.8"></span>
            </a>
            <div uk-dropdown="mode: click;
                        offset: 0;
                        boundary: !.group-component;
                        pos: top-right;
                        animation: uk-animation-slide-bottom-small">
                <ul class="uk-nav uk-dropdown-nav">
                    <li>
                        <a href="#delete-group-modal-${sessionId}" uk-toggle>
                            <span uk-icon="icon: trash; ratio: 0.8"></span>
                            <spring:message code="group.delete"/>
                        </a>
                    </li>
                </ul>
            </div>

            <!-- Delete Group Modal -->
            <div id="delete-group-modal-${sessionId}" uk-modal>
                <div class="uk-modal-dialog uk-modal-body">
                    <h2 class="uk-modal-title"><spring:message code="group.delete.confirm"/></h2>
                    <p><spring:message code="group.delete.warning"/></p>
                    <p class="uk-text-right">
                        <button class="uk-button uk-button-default uk-modal-close" type="button"><spring:message code="group.delete.cancel"/></button>
                        <c:url value='/session/${sessionId}/cancel' var="deleteGroupPath"/>
                        <form:form action="${deleteGroupPath}" method="delete" class="uk-inline">
                            <button class="uk-button uk-button-danger" type="submit"><spring:message code="group.delete"/></button>
                        </form:form>
                    </p>
                </div>
            </div>
        </c:if>
    </div>

    <c:if test="${sport eq 'FOOTBALL'}">
        <div class="group-emoji">⚽</div>
    </c:if>
    <c:if test="${sport eq 'TENNIS'}">
        <div class="group-emoji">🎾</div>
    </c:if>

    <div class="group-image-container">
        <img src="${pageContext.request.contextPath}/images/session/${sessionId}"
             alt="Group Image"
             class="group-image"
             onerror="this.src='${pageContext.request.contextPath}/images/logo.png'">


        <c:if test="${isCreator}">
        <div class="image-upload-overlay" onclick="document.getElementById('imageUpload').click();">
            <i class="fas fa-pencil-alt"></i>
        </div>
        <form method="POST" action="${pageContext.request.contextPath}/images/session/${sessionId}" 
              enctype="multipart/form-data" class="image-upload-form">
            <input type="file" name="image" id="imageUpload" onchange="this.form.submit();" accept="image/*"/>
            <input type="submit" value="Submit"/>
        </form>
        </c:if>
    </div>

    <div class="group-creator">
        <p class="creator-label"><spring:message code="group.creator" /></p>
        <p class="creator-email"><c:out value="${creatorEmail}"/></p>
    </div>

    <c:choose>
        <c:when test="${isCreator}">
            <c:url value='/session/${sessionId}/add-people' var="addPeoplePath"/>
            <form:form action="${addPeoplePath}" method="get" class="group-form">
                <button type="submit" class="group-btn">
                    <spring:message code="event.add.people" />
                </button>
            </form:form>
        </c:when>
        <c:when test="${isUserInSession}">
            <!-- No mostrar nada o podrías mostrar "Estás en el grupo" -->
        </c:when>
        <c:when test="${isSessionFull}">
            <button class="group-btn" disabled>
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



<%-- esto lo dejo por si se necesitan los botones --%>
            <%--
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
            --%>
</div> 