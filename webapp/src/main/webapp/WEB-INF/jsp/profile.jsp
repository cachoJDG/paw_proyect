<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title>
        <spring:message code="profile.title" />
    </title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/Profile/profile.css" />
    <link href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap" rel="stylesheet">
</head>
<body>
<header>
    <div class="user-info">
        <a href="<c:url value='/session/'/>" class="back-to-sessions-button">
            <spring:message code="profile.backToSessions" />
        </a>
    </div>
    <h1>
        <spring:message code="profile.title" />
    </h1>
</header>

<div class="profile-container">
    <!-- Perfil: Avatar y datos básicos -->
    <div class="profile-header">
        <div class="profile-avatar">
            <c:choose>
                <c:when test="${empty user.firstName && empty user.lastName}">
                    <c:out value="${fn:substring(user.mail, 0, 1)}" />
                </c:when>
                <c:when test="${empty user.firstName}">
                    <c:out value="${fn:substring(user.lastName, 0, 1)}" />
                </c:when>
                <c:when test="${empty user.lastName}">
                    <c:out value="${fn:substring(user.firstName, 0, 1)}" />
                </c:when>
                <c:otherwise>
                    <c:out value="${fn:substring(user.firstName, 0, 1)}${fn:substring(user.lastName, 0, 1)}" />
                </c:otherwise>
            </c:choose>
        </div>
        <div>
            <h1 class="profile-title">
                <spring:message code="profile.title" />
            </h1>
            <p>
                <c:out value="${user.mail}" />
            </p>
        </div>
    </div>

    <!-- Edición: Un único formulario con dos columnas -->
    <c:url value="/${user.u_id}/details" var="postPath" />
    <form:form action="${postPath}" modelAttribute="UserDetailsForm" method="post">
        <div class="profile-edit-container">
            <!-- Columna Izquierda: Cambiar contraseña -->
            <div class="edit-column edit-column-left">
                <h2>Change Password</h2>
                <div class="profile-field">
                    <div class="profile-label">New Password</div>
                    <div class="profile-value">
                        <input type="password" name="password" placeholder="New password" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Repeat Password</div>
                    <div class="profile-value">
                        <input type="password" name="repeatPassword" placeholder="Repeat password" />
                    </div>
                </div>
            </div>

            <!-- Columna Derecha: Editar datos del perfil -->
            <div class="edit-column edit-column-right">
                <h2>Edit Profile</h2>
                <div class="profile-field">
                    <div class="profile-label">First Name</div>
                    <div class="profile-value">
                        <input type="text" name="firstName" value="${user.firstName}" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Last Name</div>
                    <div class="profile-value">
                        <input type="text" name="lastName" value="${user.lastName}" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Email</div>
                    <div class="profile-value">
                        <input type="text" name="mail" value="${user.mail}" readonly="readonly" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Birth Date</div>
                    <div class="profile-value">
                        <input
                                type="text"
                                name="birthDate"
                                placeholder="dd/MM/yyyy"
                                value="<fmt:formatDate value='${user.birthDate}' pattern='dd/MM/yyyy' />" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Gender</div>
                    <div class="profile-value">
                        <input type="text" name="gender" value="${user.gender}" />
                    </div>
                </div>
                <div class="profile-field">
                    <div class="profile-label">Language</div>
                    <div class="profile-value">
                        <input type="text" name="u_language" value="${user.u_language}" />
                    </div>
                </div>
            </div>
        </div>

        <div class="profile-actions">
            <input type="submit" value="Save Changes" class="btn-submit" />
        </div>
    </form:form>
</div>
</body>
</html>
