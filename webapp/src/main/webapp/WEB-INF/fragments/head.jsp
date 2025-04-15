<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

    <!-- Head común -->
    <link rel="icon" type="image/x-icon" href="<c:url value='/images/logo.png' />" />

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">


    <style>
        /* Estilos para el header fijo */
        .site-header {
            position: fixed;
            top: 0;
            left: 0;
            width: 100%;
            padding: 10px 20px;
            z-index: 1000;
        }

        .logo-link {
            display: inline-block;
        }

        .site-logo {
            height: 30px;
            /* Ajustá este valor para el tamaño deseado */
            width: auto;
        }
    </style>

    <div class="site-header">
        <c:url value="/" var="homeUrl" />
        <a href="${homeUrl}" class="logo-link">
            <!-- Asegúrate de que la imagen del logo esté en la ruta correcta -->
            <img src="${pageContext.request.contextPath}/images/logo.png" alt="Logo de la compañía" class="site-logo" />
        </a>
    </div>