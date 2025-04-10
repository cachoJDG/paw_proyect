<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>

<!-- Head común -->
<link rel="icon" type="image/x-icon" href="<c:url value='/images/logo.png' />" />
<link rel="stylesheet" href="<c:url value='/css/header.css' />" />

<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">

<div class="site-header">
    <c:url value="/" var="homeUrl"/>
    <a href="${homeUrl}" class="logo-link">
        <!-- Asegurate de que la imagen del logo esté en la ruta correcta -->
        <img src="${pageContext.request.contextPath}/images/logo.png" alt="Logo de la compañía" class="site-logo"/>
    </a>
</div>
