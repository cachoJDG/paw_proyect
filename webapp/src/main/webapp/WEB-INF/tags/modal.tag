<%@ tag description="Modal genérico reutilizable en cualquier página con estilos y funcionalidad interna (vanilla JS)" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ attribute name="modalId" required="true" type="java.lang.String" %>
<%@ attribute name="title" required="false" type="java.lang.String" %>
<%@ attribute name="modalClass" required="false" type="java.lang.String" %>

<!-- Estilos internos para el modal -->
<style>
    /* Fondo semitransparente para la superposición */
    .modal-overlay {
        display: none; /* Se muestra al abrir */
        position: fixed;
        top: 0;
        left: 0;
        width: 100%;
        height: 100%;
        background: rgba(0,0,0,0.5);
        z-index: 1000;
    }
    /* Estilo por defecto del contenido del modal */
    .default-modal-style {
        position: relative;
        background: #1b264f !important; /* primary-color */
        color: #f5f3f5 !important;      /* on-primary-color */
        margin: 10% auto;
        padding: 20px;
        width: 35%;
        border-radius: 20px;
        box-shadow: 0 0 10px rgba(0,0,0,0.3);
    }
    /* Título del modal */
    .default-modal-title {
        color: #f5f3f5 !important; /* on-primary-color */
        display: flex;
        flex-direction: column;
        justify-content: center; /* Centrado vertical */
        align-items: center;
    }
    /* Botón de cerrar */
    .modal-close {
        position: absolute;
        top: 10px;
        right: 15px;
        font-size: 28px;
        font-weight: bold;
        color: #f5f3f5;
        cursor: pointer;
    }
</style>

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


