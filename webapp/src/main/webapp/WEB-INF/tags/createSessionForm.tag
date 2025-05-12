<%@ tag description="Formulario de creación de sesión con estilos internos" pageEncoding="UTF-8" %>
<%@ attribute name="modelAttribute" required="true" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spting" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!-- Estilos internos que usan la paleta global -->
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/tags.css">


<c:url value="/session/create" var="postPath"/>
<!-- Contenedor interno para el formulario -->
<div class="form-container-inner">
    <form:form modelAttribute="${modelAttribute}" action="${postPath}" method="post" onsubmit="disableSubmitButton(this);" accept-charset="UTF-8">
        <form:errors cssClass="form-error global-error" element="div"/>

        <div class="form-group">
            <form:label path="sport" cssClass="form-label">
                <spring:message code="session.filters.sport"/>
            </form:label>
            <form:select path="sport" cssClass="form-select">
                <spring:message var="Football" code="session.all.football"/>
                <spring:message var="Tennis" code="session.all.tennis"/>
                <spring:message var="SportPlaceHolder" code="session.create.form.sport"/>

                <form:option value="" label="${SportPlaceHolder}"/>
                <form:option value="FOOTBALL" label="${Football}"/>
                <form:option value="TENNIS" label="${Tennis}"/>
            </form:select>
            <form:errors path="sport" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <spring:message var="groupHint" code="session.create.form.hint.groupname"/>
            <form:label path="groupName" cssClass="form-label">
                <spring:message code="session.create.form.groupname"/>
            </form:label>
            <form:input path="groupName" cssClass="form-input" placeholder="${groupHint}"/>
            <form:errors path="groupName" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <spring:message var="descHint" code="session.create.form.hint.description"/>
            <form:label path="description" cssClass="form-label">
                <spring:message code="session.create.form.description"/>
            </form:label>
            <form:input path="description" cssClass="form-input" placeholder="${descHint}"/>
            <form:errors path="description" cssClass="form-error" element="div"/>
        </div>

        <div class="form-group">
            <form:label path="location" cssClass="form-label">
                <spring:message code="session.filters.location"/>
            </form:label>
            <form:select path="location" cssClass="form-select">
                <spring:message var="locationHint" code="session.create.form.location"/>
                <form:option value="" label="${locationHint}"/>
                <c:forEach items="${locations}" var="loc">
                    <form:option value="${loc.displayName}" label="${loc.displayName}"/>
                </c:forEach>
            </form:select>
            <form:errors path="location" cssClass="form-error" element="div"/>
        </div>
        <div class="form-group">
            <form:label path="maxPlayers" cssClass="form-label">
                <spring:message code="session.create.form.maxplayers"/>
            </form:label>
            <form:input path="maxPlayers" cssClass="form-input" type="number" min="0"/>
            <form:errors path="maxPlayers" cssClass="form-error" element="div"/>
        </div>
        <div class="form-group">
            <form:label path="isPrivate" cssClass="form-label">
                <spring:message code="session.create.form.is.private"/>
            </form:label>
            <form:checkbox path="isPrivate" cssClass="form-input"/>
            <form:errors path="isPrivate" cssClass="form-error" element="div"/>
        </div>


        <div class="form-submit-highlight">
            <input type="submit" value="<spring:message code='session.create.form.submit'/>" class="btn-submit"/>
        </div>
    </form:form>
</div>
