<%@ tag pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://www.springframework.org/tags" prefix="spring" %>

<%-- Atributos necesarios para personalizar el modal --%>
<%@ attribute name="id" required="true" type="java.lang.String" description="ID único del modal" %>
<%@ attribute name="titleKey" required="true" type="java.lang.String" description="Clave de internacionalización para el título" %>
<%@ attribute name="messageKey" required="true" type="java.lang.String" description="Clave de internacionalización para el mensaje" %>
<%@ attribute name="cancelKey" required="false" type="java.lang.String" description="Clave de internacionalización para el botón cancelar" %>
<%@ attribute name="confirmKey" required="false" type="java.lang.String" description="Clave de internacionalización para el botón confirmar" %>
<%@ attribute name="confirmUrl" required="true" type="java.lang.String" description="URL a la que redirigir al confirmar" %>

<%-- Valores por defecto para botones --%>
<c:if test="${empty cancelKey}">
    <c:set var="cancelKey" value="user.logout.confirm.cancel" />
</c:if>

<c:if test="${empty confirmKey}">
    <c:set var="confirmKey" value="user.logout.confirm.accept" />
</c:if>

<%-- Estructura del modal --%>
<div id="${id}" uk-modal>
    <div class="uk-modal-dialog uk-modal-body uk-border-rounded">
        <h2 class="uk-modal-title text-primary-color"><spring:message code="${titleKey}"/></h2>
        <p><spring:message code="${messageKey}"/></p>
        <div class="uk-text-right">
            <button class="uk-button uk-button-default uk-modal-close" type="button">
                <spring:message code="${cancelKey}"/>
            </button>
            <a href="<c:url value='${confirmUrl}'/>" class="uk-button primary-color on-primary-color primary-color-hover">
                <spring:message code="${confirmKey}"/>
            </a>
        </div>
    </div>
</div>