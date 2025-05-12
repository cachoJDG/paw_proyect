<%@ tag description="Modal genérico reutilizable en cualquier página con estilos y funcionalidad interna (vanilla JS)" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="modalId" required="true" type="java.lang.String" %>
<%@ attribute name="title" required="false" type="java.lang.String" %>
<%@ attribute name="modalClass" required="false" type="java.lang.String" %>

<!-- Estilos internos para el modal -->
<link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/tags.css">


<!-- Estructura del modal -->
<div id="${modalId}" class="modal-overlay">
    <div class="default-modal-style ${modalClass}">
        <span class="modal-close" title="Cerrar">&times;</span>
        <c:if test="${not empty title}">
            <h2 class="default-modal-title">${title}</h2>
        </c:if>
        <!-- Aquí se inyecta el contenido que se defina en el cuerpo del tag -->
        <jsp:doBody />
    </div>
</div>


