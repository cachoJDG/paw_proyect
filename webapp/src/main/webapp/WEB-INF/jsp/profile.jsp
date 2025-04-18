<%@ taglib prefix="c" uri="http://java.sun.com/jstl/core_rt" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<html>
<head>
    <title><spring:message code="profile.title" /></title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/profile.css" />
    <link href="https://fonts.googleapis.com/css2?family=Russo+One&family=Orbitron:wght@500&display=swap" rel="stylesheet">
</head>
<body>
<header> … <!-- sin cambios --> </header>

<div class="profile-container">
    … <!-- cabecera de perfil sin cambios -->

    <!-- Rutas para cada acción -->
    <c:url value='/profile/${user.u_id}/password' var='passwordPath'/>
    <c:url value='/profile/${user.u_id}/details'  var='detailsPath'/>

    <!-- Contenedor flex para alinear los dos formularios -->
    <div class="profile-edit-container">
        <!-- ---------- Formulario 1: Cambiar contraseña ---------- -->
        <form:form action="${passwordPath}"
                   modelAttribute="userForm"
                   method="post"
                   cssClass="edit-column edit-column-left">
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

            <div class="profile-actions">
                <input type="submit" value="Save Password" class="btn-submit" />
            </div>
        </form:form>

        <!-- ---------- Formulario 2: Editar datos ---------- -->
        <form:form action="${detailsPath}"
                   modelAttribute="UserDetailsForm"
                   method="post"
                   cssClass="edit-column edit-column-right">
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
                    <input type="text"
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

            <div class="profile-actions">
                <input type="submit" value="Save Changes" class="btn-submit" />
            </div>
        </form:form>
    </div> <!-- /profile-edit-container -->
</div>
</body>
</html>
