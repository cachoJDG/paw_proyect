<%@ tag description="Modal genérico reutilizable en cualquier página" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="modalId" required="true" type="java.lang.String" %>
<%@ attribute name="title" required="false" type="java.lang.String" %>
<%@ attribute name="modalClass" required="false" type="java.lang.String" %>


<div id="${modalId}" uk-modal>
    <div class="uk-modal-dialog uk-modal-body ${modalClass}">
        <button class="uk-modal-close-default" type="button" uk-close></button>
        <c:if test="${not empty title}">
            <h2 class="uk-modal-title">${title}</h2>
        </c:if>
        <!-- Aquí se inyecta el contenido que coloques en el cuerpo del tag -->
        <jsp:doBody />
    </div>
</div>
