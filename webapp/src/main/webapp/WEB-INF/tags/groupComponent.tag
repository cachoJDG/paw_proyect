<%@ attribute name="creatorEmail" required="true" type="java.lang.String" %>
<%@ attribute name="sessionId" required="true" type="java.lang.Long" %>
<%@ attribute name="isUserInSession" required="true" type="java.lang.Boolean" %>
<%@ tag language="java" pageEncoding="UTF-8" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>

<div class="group-component">
    <div class="group-emoji">⚽</div>

    <%-- aca mostramos la imagen del grupo. mostramos el logo como imagen default --%>
    <div class="uk-card-media-top">
        <img src="${pageContext.request.contextPath}/images/logo.png"
             alt="Group Logo"
             width="600" height="300">
    </div>

    <div class="group-creator">
        <p class="creator-label"><spring:message code="group.creator" /></p>
        <p class="creator-email">${creatorEmail}</p>
    </div>

    <c:choose>
                <c:when test="${isUserInSession}">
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